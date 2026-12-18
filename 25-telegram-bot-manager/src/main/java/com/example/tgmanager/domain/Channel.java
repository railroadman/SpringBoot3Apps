package com.example.tgmanager.domain;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "channels")
public class Channel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long botId;

    /** Numeric chat id as returned by getChat (e.g. -100123...). */
    @Column(nullable = false)
    public String chatId;

    public String username;
    public String title;
    public String type;
    public boolean verified;
    public Instant createdAt = Instant.now();
}
