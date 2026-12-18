package com.example.tgmanager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Channel;
import com.example.tgmanager.domain.ChannelStat;
import com.example.tgmanager.domain.Delivery;
import com.example.tgmanager.domain.News;
import com.example.tgmanager.domain.Repositories.BotRepository;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.domain.Repositories.ChannelStatRepository;
import com.example.tgmanager.domain.Repositories.DeliveryRepository;
import com.example.tgmanager.domain.Repositories.NewsRepository;
import com.example.tgmanager.dto.Dto.StatsView;
import com.example.tgmanager.telegram.TelegramApiException;
import com.example.tgmanager.telegram.TelegramClient;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StatsServiceTest {

    @Mock BotRepository bots;
    @Mock ChannelRepository channels;
    @Mock NewsRepository news;
    @Mock DeliveryRepository deliveries;
    @Mock ChannelStatRepository stats;
    @Mock BotService botService;
    @Mock TelegramClient client;

    StatsService service;

    @BeforeEach
    void setUp() {
        service = new StatsService(bots, channels, news, deliveries, stats, botService, client);
    }

    static Bot bot(long id) {
        Bot b = new Bot();
        b.id = id;
        b.name = "b" + id;
        b.token = "token-" + id + "-abcdef";
        return b;
    }

    static Channel channel(long id, long botId) {
        Channel c = new Channel();
        c.id = id;
        c.botId = botId;
        c.chatId = "-" + id;
        c.title = "C" + id;
        return c;
    }

    @Test
    void statsTotalsAndChannels() {
        Bot b = bot(1);
        Channel c1 = channel(1, 1), c2 = channel(2, 1);
        when(bots.count()).thenReturn(1L);
        when(channels.count()).thenReturn(2L);
        when(news.count()).thenReturn(3L);
        when(deliveries.countByStatus(Delivery.Status.SENT)).thenReturn(10L);
        when(deliveries.countByStatus(Delivery.Status.FAILED)).thenReturn(2L);
        when(deliveries.countByStatusAndLastAttemptAtAfter(any(), any())).thenReturn(4L);
        News recent = new News();
        recent.createdAt = Instant.now();
        News old = new News();
        old.createdAt = Instant.now().minus(Duration.ofDays(3));
        News nullDate = new News();
        nullDate.createdAt = null;
        when(news.findAll()).thenReturn(List.of(recent, old, nullDate));
        when(channels.findAll()).thenReturn(List.of(c1, c2));
        ChannelStat s = new ChannelStat();
        s.subscribers = 500;
        s.collectedAt = Instant.EPOCH;
        when(stats.findFirstByChannelIdOrderByCollectedAtDesc(1L)).thenReturn(Optional.of(s));
        when(stats.findFirstByChannelIdOrderByCollectedAtDesc(2L)).thenReturn(Optional.empty());
        when(deliveries.countByChannelIdAndStatus(1L, Delivery.Status.SENT)).thenReturn(7L);
        when(deliveries.countByChannelIdAndStatus(1L, Delivery.Status.FAILED)).thenReturn(1L);
        when(bots.findAll()).thenReturn(List.of(b));

        StatsView v = service.stats();

        assertThat(v.totals().bots()).isEqualTo(1);
        assertThat(v.totals().channels()).isEqualTo(2);
        assertThat(v.totals().news()).isEqualTo(3);
        assertThat(v.totals().deliveriesSent()).isEqualTo(10);
        assertThat(v.totals().deliveriesFailed()).isEqualTo(2);
        assertThat(v.totals().newsLast24h()).isEqualTo(1);
        assertThat(v.totals().sentLast24h()).isEqualTo(4);
        assertThat(v.totals().failedLast24h()).isEqualTo(4);
        assertThat(v.channels()).hasSize(2);
        assertThat(v.channels().get(0).subscribers()).isEqualTo(500L);
        assertThat(v.channels().get(0).sent()).isEqualTo(7);
        assertThat(v.channels().get(0).failed()).isEqualTo(1);
        assertThat(v.channels().get(1).subscribers()).isNull();
        assertThat(v.channels().get(1).collectedAt()).isNull();
        assertThat(v.bots()).singleElement().satisfies(bv -> assertThat(bv.token()).contains("****"));
    }

    @Test
    void snapshotStoresSubscribers() {
        Bot b = bot(1);
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        when(client.getChatMemberCount(b.token, "-5")).thenReturn(321L);

        service.snapshot(channel(5, 1));

        ArgumentCaptor<ChannelStat> cap = ArgumentCaptor.forClass(ChannelStat.class);
        verify(stats).save(cap.capture());
        assertThat(cap.getValue().channelId).isEqualTo(5L);
        assertThat(cap.getValue().subscribers).isEqualTo(321L);
    }

    @Test
    void snapshotWithoutBotIs404() {
        when(bots.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.snapshot(channel(5, 9))).isInstanceOf(ApiException.class);
        verify(stats, never()).save(any());
    }

    @Test
    void refreshAllChecksBotsAndSurvivesSnapshotErrors() {
        Bot b = bot(1);
        when(bots.findAll()).thenReturn(List.of(b));
        when(bots.findById(1L)).thenReturn(Optional.of(b));
        when(channels.findAll()).thenReturn(List.of(channel(1, 1), channel(2, 1)));
        when(client.getChatMemberCount(b.token, "-1")).thenThrow(new TelegramApiException(403, "kicked", null));
        when(client.getChatMemberCount(b.token, "-2")).thenReturn(42L);

        service.refreshAll();

        verify(botService).checkHealth(b);
        verify(stats, times(1)).save(any(ChannelStat.class));
    }
}
