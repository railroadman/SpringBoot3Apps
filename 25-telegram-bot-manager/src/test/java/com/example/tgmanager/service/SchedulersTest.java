package com.example.tgmanager.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SchedulersTest {

    NewsService news;
    StatsService stats;
    Schedulers schedulers;

    @BeforeEach
    void setUp() {
        news = mock(NewsService.class);
        stats = mock(StatsService.class);
        schedulers = new Schedulers(news, stats);
    }

    @Test
    void delegates() {
        schedulers.publishDue();
        schedulers.retryFailed();
        schedulers.refreshStats();
        verify(news).processDue();
        verify(news).retryFailed();
        verify(stats).refreshAll();
    }

    @Test
    void swallowsErrors() {
        doThrow(new RuntimeException("x")).when(news).processDue();
        doThrow(new RuntimeException("y")).when(news).retryFailed();
        doThrow(new RuntimeException("z")).when(stats).refreshAll();
        assertThatCode(() -> {
            schedulers.publishDue();
            schedulers.retryFailed();
            schedulers.refreshStats();
        }).doesNotThrowAnyException();
    }
}
