package com.example.demo.service;

import com.example.demo.config.ScraperProperties;
import com.example.demo.scraper.JobDetails;
import com.example.demo.scraper.JobScraper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobEnrichmentService {

    private final ScraperProperties props;
    private final JobScraper scraper;

    public void enrichDescriptions(List<JobDetails> items) throws InterruptedException {
        if (items == null || items.isEmpty()) return;

        ExecutorService pool = Executors.newFixedThreadPool(props.getThreads());
        try {
            for (int i = 0; i < items.size(); i += props.getBatchSize()) {
                int start = i;
                int end = Math.min(i + props.getBatchSize(), items.size());
                List<JobDetails> batch = items.subList(start, end);

                List<Callable<JobDetails>> tasks = new ArrayList<>(batch.size());
                for (JobDetails jd : batch) {
                    tasks.add(() -> {
                        try {
                            return scraper.enrichWithFullDescription(jd);
                        }  catch (Exception e) {
                            log.warn("Enrich failed for {}: {}", jd.getUrl(), e.getMessage());
                            return jd;
                        }
                    });
                }

                List<Future<JobDetails>> futures = pool.invokeAll(tasks);

                for (int j = 0; j < futures.size(); j++) {
                    try {
                        JobDetails enriched = futures.get(j).get();
                        items.set(start + j, enriched);
                    } catch (ExecutionException ee) {
                        log.debug("Task error (already logged): {}", String.valueOf(ee.getCause()));

                    }
                }

                if (end < items.size() && props.getBatchSleepMs() > 0) {
                    log.info("Batch {}/{} done ({} items). Sleeping {} ms to respect rate-limit...",
                            end, items.size(), batch.size(), props.getBatchSleepMs());
                    Thread.sleep(props.getBatchSleepMs());
                }
            }
        } finally {
            pool.shutdown();
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        }
    }

}