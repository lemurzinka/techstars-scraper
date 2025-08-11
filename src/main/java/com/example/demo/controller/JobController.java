package com.example.demo.controller;
import com.example.demo.domain.entity.Job;
import com.example.demo.domain.repository.JobRepository;
import com.example.demo.domain.repository.TagRepository;
import com.example.demo.dto.JobDTO;
import com.example.demo.scraper.JobDetails;
import com.example.demo.service.JobEnrichmentService;
import com.example.demo.service.JobScrapingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/scrape")
@RequiredArgsConstructor
public class JobController {

    private final JobScrapingService scrapingService;
    private final JobRepository jobRepository;
    private final TagRepository tagRepository;
    private final JobEnrichmentService enrichmentService;


    @PostMapping
    public List<Job> scrape(@RequestParam String function,
                            @RequestParam(defaultValue = "3") int maxPages) throws InterruptedException {

        List<JobDetails> scraped = scrapingService.scrapeWithSelenium(function, maxPages);

        enrichmentService.enrichDescriptions(scraped);

        List<Job> jobs = scraped.stream()
                .map(JobDTO::fromDetails)
                .map(dto -> dto.toEntity(tagRepository))
                .filter(Objects::nonNull)
                .filter(job -> !jobRepository.existsByJobPageUrl(job.getJobPageUrl()))
                .toList();

        System.out.println("✅ Saving " + jobs.size() + " new jobs");
        jobRepository.saveAll(jobs);
        return jobs;
    }


    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping("/export/software")
    public ResponseEntity<List<JobDTO>> exportSoftwareJobs() {
        jdbc.execute("DROP TABLE IF EXISTS software_jobs");
        jdbc.execute("""
        CREATE TABLE software_jobs AS
        SELECT *
        FROM jobs
        WHERE labor_function ILIKE '%Software Engineering%'
    """);

        List<JobDTO> jobs = jobRepository
                .findByLaborFunctionContainingIgnoreCase("Software Engineering")
                .stream()
                .map(JobDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(jobs);
    }


}
