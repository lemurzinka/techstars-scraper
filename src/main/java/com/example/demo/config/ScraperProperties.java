package com.example.demo.config;



import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "scraper")
public class ScraperProperties {
    private int threads = 6;
    private int batchSize = 20;
    private long batchSleepMs = 1500;

    public int getThreads() { return threads; }
    public void setThreads(int threads) { this.threads = threads; }
    public int getBatchSize() { return batchSize; }
    public void setBatchSize(int batchSize) { this.batchSize = batchSize; }
    public long getBatchSleepMs() { return batchSleepMs; }
    public void setBatchSleepMs(long batchSleepMs) { this.batchSleepMs = batchSleepMs; }
}
