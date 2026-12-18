package com.example.tgmanager.domain;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "news")
public class News {

    public enum Status { SCHEDULED, DONE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String title;

    @Column(nullable = false, length = 4000)
    public String body;

    @Enumerated(EnumType.STRING)
    public Status status = Status.DONE;

    public Instant publishAt;
    public Instant createdAt = Instant.now();
}
