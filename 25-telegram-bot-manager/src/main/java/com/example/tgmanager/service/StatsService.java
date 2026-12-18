package com.example.tgmanager.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Channel;
import com.example.tgmanager.domain.ChannelStat;
import com.example.tgmanager.domain.Delivery;
import com.example.tgmanager.domain.Repositories.BotRepository;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.domain.Repositories.ChannelStatRepository;
import com.example.tgmanager.domain.Repositories.DeliveryRepository;
import com.example.tgmanager.domain.Repositories.NewsRepository;
import com.example.tgmanager.dto.Dto;
import com.example.tgmanager.dto.Dto.BotView;
import com.example.tgmanager.dto.Dto.ChannelStatView;
import com.example.tgmanager.dto.Dto.StatsView;
import com.example.tgmanager.dto.Dto.Totals;
import com.example.tgmanager.telegram.TelegramClient;

@Service
public class StatsService {

    private static final Logger log = LoggerFactory.getLogger(StatsService.class);

    private final BotRepository bots;
    private final ChannelRepository channels;
    private final NewsRepository news;
    private final DeliveryRepository deliveries;
    private final ChannelStatRepository stats;
    private final BotService botService;
    private final TelegramClient client;

    public StatsService(BotRepository bots, ChannelRepository channels, NewsRepository news,
            DeliveryRepository deliveries, ChannelStatRepository stats, BotService botService,
            TelegramClient client) {
        this.bots = bots;
        this.channels = channels;
        this.news = news;
        this.deliveries = deliveries;
        this.stats = stats;
        this.botService = botService;
        this.client = client;
    }

    public StatsView stats() {
        Instant since = Instant.now().minus(Duration.ofHours(24));
        Totals totals = new Totals(bots.count(), channels.count(), news.count(),
                deliveries.countByStatus(Delivery.Status.SENT), deliveries.countByStatus(Delivery.Status.FAILED),
                news.findAll().stream().filter(n -> n.createdAt != null && n.createdAt.isAfter(since)).count(),
                deliveries.countByStatusAndLastAttemptAtAfter(Delivery.Status.SENT, since),
                deliveries.countByStatusAndLastAttemptAtAfter(Delivery.Status.FAILED, since));
        List<ChannelStatView> cs = new ArrayList<>();
        for (Channel c : channels.findAll()) {
            ChannelStat last = stats.findFirstByChannelIdOrderByCollectedAtDesc(c.id).orElse(null);
            cs.add(new ChannelStatView(c.id, c.title, c.chatId, last == null ? null : last.subscribers,
                    last == null ? null : last.collectedAt,
                    deliveries.countByChannelIdAndStatus(c.id, Delivery.Status.SENT),
                    deliveries.countByChannelIdAndStatus(c.id, Delivery.Status.FAILED)));
        }
        List<BotView> bv = bots.findAll().stream().map(Dto::bot).toList();
        return new StatsView(totals, cs, bv);
    }

    /** Health-checks every bot, then snapshots subscriber counts of every channel. */
    public void refreshAll() {
        for (Bot b : bots.findAll()) {
            botService.checkHealth(b);
        }
        for (Channel c : channels.findAll()) {
            try {
                snapshot(c);
            } catch (RuntimeException e) {
                log.warn("Stats snapshot failed for channel {}: {}", c.id, e.getMessage());
            }
        }
    }

    public void snapshot(Channel c) {
        Bot b = bots.findById(c.botId).orElseThrow(() -> new ApiException(
                org.springframework.http.HttpStatus.NOT_FOUND, "Bot not found for channel " + c.id));
        ChannelStat s = new ChannelStat();
        s.channelId = c.id;
        s.subscribers = client.getChatMemberCount(b.token, c.chatId);
        stats.save(s);
    }
}
