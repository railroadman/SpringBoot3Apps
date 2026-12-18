package com.example.tgmanager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Channel;
import com.example.tgmanager.domain.Delivery;
import com.example.tgmanager.domain.News;
import com.example.tgmanager.domain.Repositories.BotRepository;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.domain.Repositories.DeliveryRepository;
import com.example.tgmanager.domain.Repositories.NewsRepository;
import com.example.tgmanager.dto.Dto.NewsRequest;
import com.example.tgmanager.dto.Dto.NewsView;
import com.example.tgmanager.telegram.NewsSender;
import com.example.tgmanager.telegram.NewsSender.SendResult;
import com.example.tgmanager.telegram.TelegramProperties;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NewsServiceTest {

    @Mock NewsRepository news;
    @Mock DeliveryRepository deliveries;
    @Mock ChannelRepository channels;
    @Mock BotRepository bots;
    @Mock NewsSender sender;

    NewsService service;
    List<Delivery> saved = new ArrayList<>();

    @BeforeEach
    void setUp() {
        service = new NewsService(news, deliveries, channels, bots, sender,
                new TelegramProperties("https://api.telegram.org", 30, 3, 5));
        when(news.save(any(News.class))).thenAnswer(i -> {
            News n = i.getArgument(0);
            n.id = 10L;
            return n;
        });
        when(deliveries.save(any(Delivery.class))).thenAnswer(i -> {
            Delivery d = i.getArgument(0);
            if (saved.stream().noneMatch(x -> x == d)) {
                saved.add(d);
            }
            return d;
        });
        // pending deliveries = whatever was created so far
        when(deliveries.findByNewsIdAndStatus(eq(10L), eq(Delivery.Status.PENDING)))
                .thenAnswer(i -> saved.stream().filter(d -> d.status == Delivery.Status.PENDING).toList());
        when(deliveries.findByNewsId(10L)).thenAnswer(i -> new ArrayList<>(saved));
        for (long id : new long[] { 1, 2 }) {
            when(channels.findById(id)).thenReturn(Optional.of(channel(id)));
        }
        Bot b = new Bot();
        b.id = 1L;
        b.token = "TOKEN";
        when(bots.findById(1L)).thenReturn(Optional.of(b));
    }

    static Channel channel(long id) {
        Channel c = new Channel();
        c.id = id;
        c.botId = 1L;
        c.chatId = "-10" + id;
        return c;
    }

    static SendResult ok(long id) {
        return new SendResult(true, id, null, false, null);
    }

    @Test
    void toSpecificChannelsSendsImmediately() {
        when(channels.findAllById(List.of(1L, 2L))).thenReturn(List.of(channel(1), channel(2)));
        when(sender.send(eq("TOKEN"), anyString(), eq("T"), eq("B"))).thenReturn(ok(77));

        NewsView v = service.create(new NewsRequest("T", "B", List.of(1L, 2L, 2L), null, null));

        assertThat(v.status()).isEqualTo("DONE");
        assertThat(v.deliveries()).hasSize(2).allSatisfy(d -> {
            assertThat(d.status()).isEqualTo("SENT");
            assertThat(d.telegramMessageId()).isEqualTo(77L);
            assertThat(d.attempts()).isEqualTo(1);
        });
        verify(sender, times(2)).send(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void toAllUsesVerifiedChannels() {
        when(channels.findByVerifiedTrue()).thenReturn(List.of(channel(1)));
        when(sender.send(anyString(), anyString(), anyString(), anyString())).thenReturn(ok(1));

        NewsView v = service.create(new NewsRequest("T", "B", null, true, null));

        assertThat(v.deliveries()).hasSize(1);
        verify(channels, never()).findAllById(any());
    }

    @Test
    void unknownChannelIs404() {
        when(channels.findAllById(List.of(1L, 2L))).thenReturn(List.of(channel(1)));
        assertThatThrownBy(() -> service.create(new NewsRequest("T", "B", List.of(1L, 2L), false, null)))
                .satisfies(e -> assertThat(((ApiException) e).getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void noTargetsIs400() {
        when(channels.findAllById(List.of())).thenReturn(List.of());
        assertThatThrownBy(() -> service.create(new NewsRequest("T", "B", null, null, null)))
                .satisfies(e -> assertThat(((ApiException) e).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(news, never()).save(any());
    }

    @Test
    void futurePublishAtIsScheduledAndNotSent() {
        when(channels.findAllById(List.of(1L))).thenReturn(List.of(channel(1)));
        Instant later = Instant.now().plus(Duration.ofHours(1));

        NewsView v = service.create(new NewsRequest("T", "B", List.of(1L), null, later));

        assertThat(v.status()).isEqualTo("SCHEDULED");
        assertThat(v.publishAt()).isEqualTo(later);
        assertThat(v.deliveries()).singleElement().satisfies(d -> assertThat(d.status()).isEqualTo("PENDING"));
        verify(sender, never()).send(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void pastPublishAtSendsNow() {
        when(channels.findAllById(List.of(1L))).thenReturn(List.of(channel(1)));
        when(sender.send(anyString(), anyString(), anyString(), anyString())).thenReturn(ok(1));
        NewsView v = service.create(new NewsRequest("T", "B", List.of(1L), null, Instant.now().minusSeconds(60)));
        assertThat(v.status()).isEqualTo("DONE");
    }

    @Test
    void processDuePublishesScheduledNews() {
        when(channels.findAllById(List.of(1L))).thenReturn(List.of(channel(1)));
        NewsView created = service.create(new NewsRequest("T", "B", List.of(1L), null,
                Instant.now().plus(Duration.ofHours(1))));
        assertThat(created.status()).isEqualTo("SCHEDULED");

        News due = new News();
        due.id = 10L;
        due.title = "T";
        due.body = "B";
        due.status = News.Status.SCHEDULED;
        when(news.findByStatusAndPublishAtLessThanEqual(eq(News.Status.SCHEDULED), any(Instant.class)))
                .thenReturn(List.of(due));
        when(sender.send(anyString(), anyString(), anyString(), anyString())).thenReturn(ok(5));

        service.processDue();

        assertThat(due.status).isEqualTo(News.Status.DONE);
        assertThat(saved.get(0).status).isEqualTo(Delivery.Status.SENT);
        verify(news, times(2)).save(any(News.class));
    }

    private Delivery failed(int attempts) {
        Delivery d = new Delivery();
        d.id = 100L;
        d.newsId = 10L;
        d.channelId = 1L;
        d.status = Delivery.Status.FAILED;
        d.attempts = attempts;
        d.retryable = true;
        return d;
    }

    private News newsEntity() {
        News n = new News();
        n.id = 10L;
        n.title = "T";
        n.body = "B";
        return n;
    }

    @Test
    void retryJobPicksRetryableAndSucceeds() {
        Delivery d = failed(1);
        when(deliveries.findRetryable(eq(Delivery.Status.FAILED), eq(5), any(Instant.class))).thenReturn(List.of(d));
        when(news.findById(10L)).thenReturn(Optional.of(newsEntity()));
        when(sender.send(anyString(), anyString(), anyString(), anyString())).thenReturn(ok(8));

        service.retryFailed();

        assertThat(d.status).isEqualTo(Delivery.Status.SENT);
        assertThat(d.attempts).isEqualTo(2);
        assertThat(d.retryable).isFalse();
        assertThat(d.nextRetryAt).isNull();
    }

    @Test
    void failedSendSchedulesBackoffAndHonorsRetryAfter() {
        Delivery d = failed(2); // becomes attempt 3 -> 180s
        when(deliveries.findRetryable(any(), anyInt(), any())).thenReturn(List.of(d));
        when(news.findById(10L)).thenReturn(Optional.of(newsEntity()));
        when(sender.send(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new SendResult(false, null, "boom", true, null));

        Instant before = Instant.now();
        service.retryFailed();

        assertThat(d.status).isEqualTo(Delivery.Status.FAILED);
        assertThat(d.error).isEqualTo("boom");
        assertThat(d.nextRetryAt).isAfterOrEqualTo(before.plusSeconds(180)).isBefore(before.plusSeconds(200));

        when(sender.send(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new SendResult(false, null, "slow", true, 600));
        before = Instant.now();
        service.retryFailed();
        assertThat(d.nextRetryAt).isAfterOrEqualTo(before.plusSeconds(600));
    }

    @Test
    void retryJobSkipsMissingNews() {
        when(deliveries.findRetryable(any(), anyInt(), any())).thenReturn(List.of(failed(1)));
        when(news.findById(10L)).thenReturn(Optional.empty());
        service.retryFailed();
        verify(sender, never()).send(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void manualRetryResendsFailedOnly() {
        Delivery d = failed(1);
        when(news.findById(10L)).thenReturn(Optional.of(newsEntity()));
        when(deliveries.findByNewsIdAndStatus(10L, Delivery.Status.FAILED)).thenReturn(List.of(d));
        when(sender.send(anyString(), anyString(), anyString(), anyString())).thenReturn(ok(3));

        NewsView v = service.retry(10L);

        assertThat(d.status).isEqualTo(Delivery.Status.SENT);
        assertThat(v.id()).isEqualTo(10L);
    }

    @Test
    void deliveryToMissingChannelFailsPermanently() {
        Delivery d = failed(0);
        d.channelId = 404L;
        when(news.findById(10L)).thenReturn(Optional.of(newsEntity()));
        when(deliveries.findByNewsIdAndStatus(10L, Delivery.Status.FAILED)).thenReturn(List.of(d));
        when(channels.findById(404L)).thenReturn(Optional.empty());

        service.retry(10L);

        assertThat(d.status).isEqualTo(Delivery.Status.FAILED);
        assertThat(d.retryable).isFalse();
        assertThat(d.error).contains("no longer exists");
    }

    @Test
    void deliveryToChannelWithMissingBotFails() {
        Delivery d = failed(0);
        Channel c = channel(1);
        c.botId = 55L;
        when(channels.findById(1L)).thenReturn(Optional.of(c));
        when(bots.findById(55L)).thenReturn(Optional.empty());
        when(news.findById(10L)).thenReturn(Optional.of(newsEntity()));
        when(deliveries.findByNewsIdAndStatus(10L, Delivery.Status.FAILED)).thenReturn(List.of(d));

        service.retry(10L);

        assertThat(d.retryable).isFalse();
    }

    @Test
    void getAndListAndNotFound() {
        News n = newsEntity();
        when(news.findById(10L)).thenReturn(Optional.of(n));
        when(news.findAll(any(Sort.class))).thenReturn(List.of(n));
        assertThat(service.get(10L).title()).isEqualTo("T");
        assertThat(service.list()).hasSize(1);
        when(news.findById(11L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(11L)).isInstanceOf(ApiException.class);
    }
}
