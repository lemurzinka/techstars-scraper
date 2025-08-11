package com.example.demo.scraper;

import com.example.demo.scraper.selenium.SeleniumJobBrowser;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;


@Slf4j
@Component
public class JobScraper {

    @Value("${techstars.baseUrl:https://jobs.techstars.com}")
    private String baseUrl;

    private Document fetch(String url) throws Exception {
        return Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (compatible; TechstarsScraper/1.0)")
                .referrer(baseUrl)
                .timeout(15000)
                .get();
    }





    private JobDetails parseJobCard(Element card, String functionName) {

        String jobUrl = optAttr(card.selectFirst("a[data-testid=read-more]"), "href", baseUrl);
        if (jobUrl == null) return null;


        String position = Optional.ofNullable(optText(card.selectFirst("div[itemprop=title]")))
                .orElse(optText(card.selectFirst("[data-testid=job-title]")));


        String orgTitle = Optional.ofNullable(attr(card.selectFirst("meta[itemprop=name]"), "content"))
                .filter(s -> !s.isBlank())
                .orElse(optText(card.selectFirst("a[data-testid=link]")));


        String orgUrl = optAttr(card.selectFirst("a[data-testid=link]"), "href", baseUrl);


        String logoUrl = Optional.ofNullable(attr(card.selectFirst("meta[itemprop=logo]"), "content"))
                .filter(s -> !s.isBlank())
                .orElse(optAttr(card.selectFirst("img[data-testid=image]"), "src", baseUrl));


        String laborFunction = functionName;


        List<String> locations = new ArrayList<>();
        for (Element addr : card.select("meta[itemprop=address]")) {
            String a = attr(addr, "content");
            if (a != null && !a.isBlank()) locations.add(a);
        }
        if (locations.isEmpty()) {

            locations = card.select("[data-testid=job-location], .job-location").eachText();
        }


        Long postedAtEpoch = 0L;
        Element metaDate = card.selectFirst("meta[itemprop=datePosted]");
        if (metaDate != null) {
            postedAtEpoch = parseIsoDateToEpoch(attr(metaDate, "content"));
        } else {
            Element timeEl = card.selectFirst("time[datetime]");
            if (timeEl != null) {
                postedAtEpoch = parseIsoToEpochFlexible(attr(timeEl, "datetime"));
            } else {
                String postedText = optText(card.selectFirst("[data-testid=posted-date]"));
                postedAtEpoch = parsePostedToEpoch(postedText);
            }
        }


        String descriptionHtml = Optional.ofNullable(attr(card.selectFirst("meta[itemprop=description]"), "content"))
                .filter(s -> !s.isBlank())
                .map(s -> "<p>" + s + "</p>")
                .orElse(null);


        List<String> tags = new ArrayList<>();
        Elements tagEls = card.select("div[data-testid=tag], [data-testid=job-tag]");
        if (!tagEls.isEmpty()) {
            tags = tagEls.eachText();
        }

        return new JobDetails(
                jobUrl,
                position,
                orgTitle,
                orgUrl,
                logoUrl,
                laborFunction,
                locations,
                postedAtEpoch,
                descriptionHtml,
                tags
        );
    }

    // -------- helpers --------



    private static String optText(Element el) { return el == null ? null : el.text(); }

    private static String attr(Element el, String name) { return el == null ? null : el.attr(name); }

    private static String optAttr(Element el, String attr, String base) {
        if (el == null) return null;
        String val = el.hasAttr(attr) ? el.attr(attr) : null;
        if (val == null || val.isBlank()) return null;
        String abs = el.absUrl(attr);
        if (abs != null && !abs.isBlank()) return abs;
        if (base != null && !base.isBlank() && val.startsWith("/")) return base + val;
        return val;
    }

    private static long parseIsoDateToEpoch(String iso) {
        if (iso == null || iso.isBlank()) return 0L;
        try {
            LocalDate d = LocalDate.parse(iso.substring(0, Math.min(10, iso.length()))); // YYYY-MM-DD
            return d.atStartOfDay(ZoneId.of("UTC")).toEpochSecond();
        } catch (Exception e) {
            return 0L;
        }
    }

    private static long parseIsoToEpochFlexible(String s) {
        if (s == null || s.isBlank()) return 0L;
        try {

            Instant inst = Instant.parse(s);
            return inst.getEpochSecond();
        } catch (Exception ignore) {
            return parseIsoDateToEpoch(s);
        }
    }

    private static long parsePostedToEpoch(String text) {
        if (text == null) return 0L;
        String t = text.trim();
        if (t.equalsIgnoreCase("Today")) return Instant.now().getEpochSecond();
        if (t.equalsIgnoreCase("Yesterday")) return Instant.now().minus(1, java.time.temporal.ChronoUnit.DAYS).getEpochSecond();
        t = t.replace("Posted on", "").trim();
        try {
            DateTimeFormatter f = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);
            return LocalDate.parse(t, f).atStartOfDay(ZoneId.of("UTC")).toEpochSecond();
        } catch (Exception ignore) {
            return 0L;
        }
    }

    public List<JobDetails> fetchByFunctionSelenium(String functionName, int maxPages) throws Exception {
        List<JobDetails> out = new ArrayList<>();
        try (SeleniumJobBrowser browser = new SeleniumJobBrowser(baseUrl, false)) {
            browser.openJobs();
            browser.applyJobFunction(functionName);
            List<String> pages = browser.collectPageSources(maxPages);
            for (String html : pages) {
                Document doc = Jsoup.parse(html, baseUrl);
                Elements cards = doc.select("div.job-card[data-testid=job-list-item], div.job-card");
                for (Element card : cards) {
                    JobDetails d = parseJobCard(card, functionName);
                    if (d != null) out.add(d);
                }
            }
        }
        return out;
    }

    public JobDetails enrichWithFullDescription(JobDetails jd) {
        if (jd.descriptionHtml() != null && !jd.descriptionHtml().isBlank()) return jd;

        try {
            Document doc = fetch(jd.jobPageUrl());
            Element desc = doc.selectFirst(".job-description, [data-testid=job-description], [itemprop=description]");
            String html = (desc != null) ? desc.html() : jd.descriptionHtml();

            return jd.withDescriptionHtml(html);
        } catch (Exception e) {
            log.warn("Enrich failed for {}: {}", jd.getUrl(), e.toString());
            return jd;
        }
    }



}
