package com.example.tgmanager.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Channel;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.domain.Repositories.ChannelStatRepository;
import com.example.tgmanager.domain.Repositories.DeliveryRepository;
import com.example.tgmanager.dto.Dto;
import com.example.tgmanager.dto.Dto.ChannelRequest;
import com.example.tgmanager.dto.Dto.ChannelView;
import com.example.tgmanager.dto.Dto.StatPoint;
import com.example.tgmanager.telegram.TelegramApiException;
import com.example.tgmanager.telegram.TelegramClient;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class ChannelService {

    private final ChannelRepository channels;
    private final ChannelStatRepository stats;
    private final DeliveryRepository deliveries;
    private final BotService botService;
    private final TelegramClient client;

    public ChannelService(ChannelRepository channels, ChannelStatRepository stats, DeliveryRepository deliveries,
            BotService botService, TelegramClient client) {
        this.channels = channels;
        this.stats = stats;
        this.deliveries = deliveries;
        this.botService = botService;
        this.client = client;
    }

    public List<ChannelView> list() {
        return channels.findAll().stream().map(Dto::channel).toList();
    }

    public Channel get(Long id) {
        return channels.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Channel not found: " + id));
    }

    /** Registers an existing channel (created by a human) after verifying the bot is an admin there. */
    public ChannelView register(ChannelRequest r) {
        if (r.botId() == null || r.chatId() == null || r.chatId().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "botId and chatId are required");
        }
        Bot bot = botService.get(r.botId());
        Channel c = new Channel();
        c.botId = bot.id;
        c.chatId = r.chatId().trim();
        doVerify(c, bot);
        return Dto.channel(channels.save(c));
    }

    public ChannelView update(Long id, ChannelRequest r) {
        Channel c = get(id);
        if (r.botId() != null) {
            c.botId = r.botId();
        }
        if (r.chatId() != null && !r.chatId().isBlank()) {
            c.chatId = r.chatId().trim();
        }
        doVerify(c, botService.get(c.botId));
        return Dto.channel(channels.save(c));
    }

    public ChannelView verify(Long id) {
        Channel c = get(id);
        try {
            doVerify(c, botService.get(c.botId));
        } catch (ApiException | TelegramApiException e) {
            c.verified = false;
            channels.save(c);
            throw e;
        }
        return Dto.channel(channels.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Channel c = get(id);
        stats.deleteByChannelId(id);
        deliveries.deleteByChannelId(id);
        channels.delete(c);
    }

    public List<StatPoint> history(Long id, int limit) {
        get(id);
        return stats.findByChannelIdOrderByCollectedAtDesc(id, PageRequest.of(0, Math.max(1, Math.min(limit, 1000))))
                .stream().map(s -> new StatPoint(s.subscribers, s.collectedAt)).toList();
    }

    private void doVerify(Channel c, Bot bot) {
        JsonNode chat = client.getChat(bot.token, c.chatId);
        c.chatId = chat.path("id").asText(c.chatId);
        c.title = chat.path("title").asText(null);
        c.username = chat.path("username").asText(null);
        c.type = chat.path("type").asText(null);
        if (bot.telegramId == null) {
            throw new ApiException(HttpStatus.CONFLICT, "Bot telegram id unknown; run bot health check first");
        }
        JsonNode m = client.getChatMember(bot.token, c.chatId, bot.telegramId);
        String st = m.path("status").asText();
        if (!st.equals("creator") && !st.equals("administrator")) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Bot is not an administrator of this chat (status: " + st + "). Add it as admin first.");
        }
        if (st.equals("administrator") && m.has("can_post_messages") && !m.get("can_post_messages").asBoolean()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Bot lacks the 'Post messages' admin right");
        }
        c.verified = true;
    }
}
