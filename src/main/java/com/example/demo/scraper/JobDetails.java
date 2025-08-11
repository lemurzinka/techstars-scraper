package com.example.demo.scraper;

import java.util.List;

public record JobDetails(
        String jobPageUrl,
        String positionName,
        String orgTitle,
        String orgUrl,
        String logoUrl,
        String laborFunction,
        List<String> locations,
        Long postedAtEpochSec,
        String descriptionHtml,
        List<String> tags
) {
    public String getUrl() { return jobPageUrl; }
    public JobDetails withDescriptionHtml(String html) {
        return new JobDetails(
                jobPageUrl, positionName, orgTitle, orgUrl, logoUrl,
                laborFunction, locations, postedAtEpochSec, html, tags
        );
    }
}
