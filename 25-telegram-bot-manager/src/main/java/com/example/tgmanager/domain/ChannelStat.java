package com.example.tgmanager.domain;

import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "channel_stats")
public class ChannelStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long channelId;

    public long subscribers;
    public Instant collectedAt = Instant.now();
}
