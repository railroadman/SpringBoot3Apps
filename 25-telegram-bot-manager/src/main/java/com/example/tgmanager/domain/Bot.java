package com.example.tgmanager.domain;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "bots")
public class Bot {

    public enum Health { UNKNOWN, OK, FAIL }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String name;

    @Column(nullable = false, unique = true)
    public String token;

    public Long telegramId;
    public String username;

    @Enumerated(EnumType.STRING)
    public Health status = Health.UNKNOWN;

    public String lastError;
    public Instant lastCheckAt;
    public Instant createdAt = Instant.now();
}
