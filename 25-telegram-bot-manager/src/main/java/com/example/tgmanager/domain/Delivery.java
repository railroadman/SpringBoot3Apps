package com.example.tgmanager.domain;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "deliveries")
public class Delivery {

    public enum Status { PENDING, SENT, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long newsId;

    @Column(nullable = false)
    public Long channelId;

    @Enumerated(EnumType.STRING)
    public Status status = Status.PENDING;

    @Column(length = 1000)
    public String error;

    public Long telegramMessageId;
    public int attempts;
    public boolean retryable;
    public Instant lastAttemptAt;
    public Instant nextRetryAt;
    public Instant createdAt = Instant.now();
}
