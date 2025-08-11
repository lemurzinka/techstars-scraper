package com.example.demo.scraper.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class SeleniumJobBrowser implements AutoCloseable {

    private final String baseUrl;
    private WebDriver driver;
    private WebDriverWait wait;

    public SeleniumJobBrowser(String baseUrl, boolean headless) {
        this.baseUrl = baseUrl;

        ChromeOptions opts = new ChromeOptions();


        if (headless) {

            opts.addArguments("--headless=new");

            opts.addArguments("--window-size=1200,900");
        } else {

            opts.addArguments("--start-maximized");
        }


        opts.addArguments(
                "--no-sandbox",
                "--disable-gpu",
                "--disable-dev-shm-usage"
        );

        try {
            WebDriverManager.chromedriver().setup();
        } catch (Throwable ignore) {}

        this.driver = new ChromeDriver(opts);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }


    public void openJobs() {
        driver.get(baseUrl + "/jobs");
        waitUntilReady();

        try {
            By cookieBtn = By.xpath(
                    "//button[not(@disabled) and (" +
                            "contains(translate(normalize-space(.),'ACCEPT','accept'),'accept') or " +
                            "contains(translate(normalize-space(.),'AGREE','agree'),'agree') or " +
                            "contains(normalize-space(.),'Прийняти') or " +
                            "@aria-label='Accept' or @data-testid='accept-cookies'" +
                            ")]"
            );
            WebElement accept = wait.withTimeout(Duration.ofSeconds(3))
                    .until(ExpectedConditions.presenceOfElementLocated(cookieBtn));
            if (accept.isDisplayed()) {
                safeClick(driver, accept);
                waitUntilReady();
            }
        } catch (TimeoutException ignore) {
        } catch (Exception ignore) {}


        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);


            Path path = Path.of("C:/temp/after-openJobs.png");
            Files.createDirectories(path.getParent());
            Files.copy(screenshot.toPath(), path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            System.out.println("✅ Screenshot saved to: " + path);
        } catch (IOException e) {
            System.out.println("❌ Screenshot failed: " + e.getMessage());
        }

    }


    public boolean applyJobFunction(String functionName) {
        try {
            if (functionName == null || functionName.trim().isEmpty()) {
                throw new IllegalArgumentException("functionName is empty");
            }

            Thread.sleep(1000);
            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 400);");

            By jobFuncBtn = By.xpath("//div[@role='button' and .//div[normalize-space()='Job function']]");
            WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement dropdown = longWait.until(ExpectedConditions.presenceOfElementLocated(jobFuncBtn));

            ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", dropdown);
            Thread.sleep(200);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dropdown);

            longWait.until(d -> {
                try {
                    WebElement btn = d.findElement(jobFuncBtn);
                    return "true".equalsIgnoreCase(btn.getAttribute("aria-expanded"));
                } catch (Exception e) {
                    return false;
                }
            });


            By inputField = By.xpath("//input[@placeholder='Type to search' and @type='text']");
            WebElement input = longWait.until(ExpectedConditions.visibilityOfElementLocated(inputField));
            input.sendKeys(functionName.trim());
            Thread.sleep(500);


            String encoded = URLEncoder.encode(functionName.trim(), StandardCharsets.UTF_8).replace("+", "%20");
            By option = By.xpath("//div[@data-testid='job_functions-" + encoded + "']");
            WebElement opt = longWait.until(ExpectedConditions.presenceOfElementLocated(option));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", opt);
            longWait.until(ExpectedConditions.elementToBeClickable(opt)).click();


            waitUntilReady();
            return true;

        } catch (Exception e) {
            System.err.println("Could not apply function '" + functionName + "': " + e.getMessage());
            return false;
        }
    }





    public List<String> collectPageSources(int maxPages) {
        List<String> pages = new ArrayList<>();
        int page = 1;
        while (page <= maxPages) {
            waitUntilReady();
            pages.add(driver.getPageSource());

            List<WebElement> next = driver.findElements(By.cssSelector("[data-testid='pagination-next']:not([disabled]), a[rel='next']"));
            if (next.isEmpty()) break;
            scrollAndClick(next.get(0));
            page++;
        }
        return pages;
    }

    private void waitUntilReady() {
        try {
            wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
            Thread.sleep(250);
        } catch (Exception ignore) {}
    }

    private void scrollAndClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
        try {
            wait.until(driver -> el.isDisplayed() && el.isEnabled());
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void safeClick(WebDriver driver, WebElement el) {
        try {
            el.click();
        } catch (Exception ignore) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private By panelLocator() {
        return By.xpath(
                "//div[" +
                        "@role='listbox' or @role='dialog' or @role='menu' or @aria-modal='true' or " +
                        "contains(@class,'menu') or contains(@class,'popover') or contains(@class,'dropdown') or " +
                        "contains(@data-testid,'menu')" +
                        "][not(contains(@style,'display: none')) and not(@hidden)]"
        );
    }



    @Override
    public void close() {
        if (driver != null) driver.quit();
    }
}
