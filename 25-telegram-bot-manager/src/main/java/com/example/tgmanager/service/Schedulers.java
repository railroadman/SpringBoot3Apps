package com.example.tgmanager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class Schedulers {

    private static final Logger log = LoggerFactory.getLogger(Schedulers.class);

    private final NewsService news;
    private final StatsService stats;

    public Schedulers(NewsService news, StatsService stats) {
        this.news = news;
        this.stats = stats;
    }

    @Scheduled(fixedDelayString = "${telegram.news-poll-ms:30000}", initialDelayString = "${telegram.news-poll-ms:30000}")
    public void publishDue() {
        try {
            news.processDue();
        } catch (RuntimeException e) {
            log.warn("Scheduled publish failed: {}", e.getMessage());
        }
    }

    @Scheduled(fixedDelayString = "${telegram.retry-poll-ms:60000}", initialDelayString = "${telegram.retry-poll-ms:60000}")
    public void retryFailed() {
        try {
            news.retryFailed();
        } catch (RuntimeException e) {
            log.warn("Retry job failed: {}", e.getMessage());
        }
    }

    @Scheduled(fixedDelayString = "${telegram.stats-refresh-ms:600000}", initialDelayString = "60000")
    public void refreshStats() {
        try {
            stats.refreshAll();
        } catch (RuntimeException e) {
            log.warn("Stats refresh failed: {}", e.getMessage());
        }
    }
}
