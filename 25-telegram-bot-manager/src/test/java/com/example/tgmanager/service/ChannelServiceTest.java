package com.example.tgmanager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Channel;
import com.example.tgmanager.domain.ChannelStat;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.domain.Repositories.ChannelStatRepository;
import com.example.tgmanager.domain.Repositories.DeliveryRepository;
import com.example.tgmanager.dto.Dto.ChannelRequest;
import com.example.tgmanager.dto.Dto.ChannelView;
import com.example.tgmanager.dto.Dto.StatPoint;
import com.example.tgmanager.telegram.TelegramApiException;
import com.example.tgmanager.telegram.TelegramClient;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChannelServiceTest {

    static final ObjectMapper JSON = new ObjectMapper();

    @Mock ChannelRepository channels;
    @Mock ChannelStatRepository stats;
    @Mock DeliveryRepository deliveries;
    @Mock BotService botService;
    @Mock TelegramClient client;

    ChannelService service;
    Bot bot;

    @BeforeEach
    void setUp() throws Exception {
        service = new ChannelService(channels, stats, deliveries, botService, client);
        bot = new Bot();
        bot.id = 1L;
        bot.token = "TOKEN";
        bot.telegramId = 99L;
        when(botService.get(1L)).thenReturn(bot);
        when(channels.save(any(Channel.class))).thenAnswer(i -> i.getArgument(0));
        when(client.getChat("TOKEN", "@chan"))
                .thenReturn(JSON.readTree("{\"id\":-100,\"title\":\"T\",\"username\":\"chan\",\"type\":\"channel\"}"));
    }

    private void member(String json) throws Exception {
        when(client.getChatMember("TOKEN", "-100", 99L)).thenReturn(JSON.readTree(json));
    }

    private static ApiException api(Throwable t) {
        return (ApiException) t;
    }

    @Test
    void registerSuccess() throws Exception {
        member("{\"status\":\"administrator\",\"can_post_messages\":true}");
        ChannelView v = service.register(new ChannelRequest(1L, " @chan "));
        assertThat(v.verified()).isTrue();
        assertThat(v.chatId()).isEqualTo("-100");
        assertThat(v.title()).isEqualTo("T");
        assertThat(v.type()).isEqualTo("channel");
    }

    @Test
    void registerCreatorWithoutPostFlag() throws Exception {
        member("{\"status\":\"creator\"}");
        assertThat(service.register(new ChannelRequest(1L, "@chan")).verified()).isTrue();
    }

    @Test
    void registerBotNotAdminIs422() throws Exception {
        member("{\"status\":\"member\"}");
        assertThatThrownBy(() -> service.register(new ChannelRequest(1L, "@chan")))
                .isInstanceOf(ApiException.class)
                .satisfies(e -> assertThat(api(e).getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY));
        verify(channels, never()).save(any());
    }

    @Test
    void registerWithoutPostRightIs422() throws Exception {
        member("{\"status\":\"administrator\",\"can_post_messages\":false}");
        assertThatThrownBy(() -> service.register(new ChannelRequest(1L, "@chan")))
                .satisfies(e -> assertThat(api(e).getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY));
    }

    @Test
    void registerUnknownBotTelegramIdIs409() {
        bot.telegramId = null;
        assertThatThrownBy(() -> service.register(new ChannelRequest(1L, "@chan")))
                .satisfies(e -> assertThat(api(e).getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void registerMissingFieldsIs400() {
        assertThatThrownBy(() -> service.register(new ChannelRequest(null, "@chan")))
                .satisfies(e -> assertThat(api(e).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        assertThatThrownBy(() -> service.register(new ChannelRequest(1L, " ")))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.register(new ChannelRequest(1L, null)))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void registerPropagatesTelegramError() {
        when(client.getChat("TOKEN", "@bad")).thenThrow(new TelegramApiException(400, "chat not found", null));
        assertThatThrownBy(() -> service.register(new ChannelRequest(1L, "@bad")))
                .isInstanceOf(TelegramApiException.class);
    }

    @Test
    void getUnknownIs404() {
        when(channels.findById(5L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(5L))
                .satisfies(e -> assertThat(api(e).getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    private Channel existing() {
        Channel c = new Channel();
        c.id = 5L;
        c.botId = 1L;
        c.chatId = "@chan";
        when(channels.findById(5L)).thenReturn(Optional.of(c));
        return c;
    }

    @Test
    void updateReverifies() throws Exception {
        Channel c = existing();
        member("{\"status\":\"administrator\"}");
        ChannelView v = service.update(5L, new ChannelRequest(1L, "@chan"));
        assertThat(v.verified()).isTrue();
        assertThat(c.chatId).isEqualTo("-100");
    }

    @Test
    void updateNullFieldsKeepsOld() throws Exception {
        Channel c = existing();
        member("{\"status\":\"creator\"}");
        service.update(5L, new ChannelRequest(null, null));
        assertThat(c.botId).isEqualTo(1L);
    }

    @Test
    void verifyFailureMarksUnverifiedAndRethrows() throws Exception {
        Channel c = existing();
        c.verified = true;
        member("{\"status\":\"left\"}");
        assertThatThrownBy(() -> service.verify(5L)).isInstanceOf(ApiException.class);
        assertThat(c.verified).isFalse();
        verify(channels).save(c);
    }

    @Test
    void verifySuccess() throws Exception {
        existing();
        member("{\"status\":\"administrator\"}");
        assertThat(service.verify(5L).verified()).isTrue();
    }

    @Test
    void deleteRemovesDependents() {
        Channel c = existing();
        service.delete(5L);
        verify(stats).deleteByChannelId(5L);
        verify(deliveries).deleteByChannelId(5L);
        verify(channels).delete(c);
    }

    @Test
    void listMaps() {
        Channel c = existing();
        when(channels.findAll()).thenReturn(List.of(c));
        assertThat(service.list()).hasSize(1);
    }

    @Test
    void historyClampsLimit() {
        existing();
        ChannelStat s = new ChannelStat();
        s.subscribers = 10;
        s.collectedAt = Instant.EPOCH;
        when(stats.findByChannelIdOrderByCollectedAtDesc(eq(5L), any(Pageable.class))).thenReturn(List.of(s));

        List<StatPoint> pts = service.history(5L, 0);

        assertThat(pts).containsExactly(new StatPoint(10, Instant.EPOCH));
        verify(stats).findByChannelIdOrderByCollectedAtDesc(5L, PageRequest.of(0, 1));
        service.history(5L, 99999);
        verify(stats).findByChannelIdOrderByCollectedAtDesc(5L, PageRequest.of(0, 1000));
    }
}
