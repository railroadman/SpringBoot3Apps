package com.example.tgmanager.service;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Repositories.BotRepository;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.dto.Dto;
import com.example.tgmanager.dto.Dto.BotRequest;
import com.example.tgmanager.dto.Dto.BotView;
import com.example.tgmanager.telegram.TelegramApiException;
import com.example.tgmanager.telegram.TelegramClient;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class BotService {

    private final BotRepository bots;
    private final ChannelRepository channels;
    private final TelegramClient client;

    public BotService(BotRepository bots, ChannelRepository channels, TelegramClient client) {
        this.bots = bots;
        this.channels = channels;
        this.client = client;
    }

    public List<BotView> list() {
        return bots.findAll().stream().map(Dto::bot).toList();
    }

    public Bot get(Long id) {
        return bots.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Bot not found: " + id));
    }

    public BotView view(Long id) {
        return Dto.bot(get(id));
    }

    public BotView register(BotRequest r) {
        if (r.token() == null || r.token().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "token is required");
        }
        if (bots.existsByToken(r.token())) {
            throw new ApiException(HttpStatus.CONFLICT, "Bot with this token already registered");
        }
        Bot b = new Bot();
        b.name = r.name();
        b.token = r.token();
        verify(b); // throws if getMe fails -> bot is not saved
        return Dto.bot(bots.save(b));
    }

    public BotView update(Long id, BotRequest r) {
        Bot b = get(id);
        b.name = r.name();
        if (r.token() != null && !r.token().isBlank() && !r.token().equals(b.token)) {
            b.token = r.token();
            verify(b);
        }
        return Dto.bot(bots.save(b));
    }

    public void delete(Long id) {
        Bot b = get(id);
        if (channels.countByBotId(id) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Bot has channels; delete them first");
        }
        bots.delete(b);
    }

    /** getMe check; stores status. Throws on failure only when called from register/update. */
    private void verify(Bot b) {
        JsonNode me = client.getMe(b.token);
        b.telegramId = me.path("id").asLong();
        b.username = me.path("username").asText(null);
        b.status = Bot.Health.OK;
        b.lastError = null;
        b.lastCheckAt = Instant.now();
    }

    /** Health probe: never throws, persists result. */
    public BotView health(Long id) {
        return Dto.bot(checkHealth(get(id)));
    }

    public Bot checkHealth(Bot b) {
        try {
            verify(b);
        } catch (TelegramApiException e) {
            b.status = Bot.Health.FAIL;
            b.lastError = e.getMessage();
            b.lastCheckAt = Instant.now();
        }
        return bots.save(b);
    }
}
