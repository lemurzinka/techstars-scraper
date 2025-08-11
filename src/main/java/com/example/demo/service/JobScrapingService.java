package com.example.demo.service;

import com.example.demo.scraper.JobDetails;
import com.example.demo.scraper.JobScraper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobScrapingService {

    private final JobScraper jobScraper;

    public JobScrapingService(JobScraper jobScraper) {
        this.jobScraper = jobScraper;
    }

    public List<JobDetails> scrapeWithSelenium(String function, int maxPages) {
        try {
            return jobScraper.fetchByFunctionSelenium(function, maxPages);
        } catch (Exception e) {
            System.err.println("Scraping failed: " + e.getMessage());
            return List.of();
        }
    }
}
