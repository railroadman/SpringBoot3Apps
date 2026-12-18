package com.example.tgmanager.dto;

import java.time.Instant;
import java.util.List;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Channel;
import com.example.tgmanager.domain.Delivery;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class Dto {

    private Dto() {
    }

    public record BotRequest(@NotBlank String name, String token) {
    }

    public record BotView(Long id, String name, String username, String token, String status, String lastError,
            Instant lastCheckAt, Instant createdAt) {
    }

    public record ChannelRequest(Long botId, String chatId) {
    }

    public record ChannelView(Long id, Long botId, String chatId, String username, String title, String type,
            boolean verified, Instant createdAt) {
    }

    public record NewsRequest(@NotBlank @Size(max = 200) String title, @NotBlank @Size(max = 3500) String body,
            List<Long> channelIds, Boolean all, Instant publishAt) {
    }

    public record DeliveryView(Long id, Long channelId, String status, String error, Long telegramMessageId,
            int attempts, boolean retryable, Instant lastAttemptAt, Instant nextRetryAt) {
    }

    public record NewsView(Long id, String title, String body, String status, Instant publishAt, Instant createdAt,
            List<DeliveryView> deliveries) {
    }

    public record Totals(long bots, long channels, long news, long deliveriesSent, long deliveriesFailed,
            long newsLast24h, long sentLast24h, long failedLast24h) {
    }

    public record ChannelStatView(Long channelId, String title, String chatId, Long subscribers, Instant collectedAt,
            long sent, long failed) {
    }

    public record StatsView(Totals totals, List<ChannelStatView> channels, List<BotView> bots) {
    }

    public record StatPoint(long subscribers, Instant collectedAt) {
    }

    public static String mask(String token) {
        if (token == null || token.length() <= 8) {
            return "****";
        }
        return token.substring(0, 4) + "****" + token.substring(token.length() - 4);
    }

    public static BotView bot(Bot b) {
        return new BotView(b.id, b.name, b.username, mask(b.token), b.status.name(), b.lastError, b.lastCheckAt,
                b.createdAt);
    }

    public static ChannelView channel(Channel c) {
        return new ChannelView(c.id, c.botId, c.chatId, c.username, c.title, c.type, c.verified, c.createdAt);
    }

    public static DeliveryView delivery(Delivery d) {
        return new DeliveryView(d.id, d.channelId, d.status.name(), d.error, d.telegramMessageId, d.attempts,
                d.retryable, d.lastAttemptAt, d.nextRetryAt);
    }
}
