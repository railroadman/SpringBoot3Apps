package com.example.tgmanager.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import com.example.tgmanager.domain.Repositories.BotRepository;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.domain.Repositories.ChannelStatRepository;
import com.example.tgmanager.domain.Repositories.DeliveryRepository;
import com.example.tgmanager.domain.Repositories.NewsRepository;

/** Uses a temp SQLite file (build/test-repo.db, see application-test.yml); the build dir exists when gradle runs. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class RepositoriesTest {

    @Autowired BotRepository bots;
    @Autowired ChannelRepository channels;
    @Autowired NewsRepository news;
    @Autowired DeliveryRepository deliveries;
    @Autowired ChannelStatRepository stats;

    @Test
    void botExistsByToken() {
        Bot b = new Bot();
        b.name = "n";
        b.token = "tok-1";
        bots.save(b);
        assertThat(bots.existsByToken("tok-1")).isTrue();
        assertThat(bots.existsByToken("nope")).isFalse();
    }

    @Test
    void channelQueries() {
        Channel a = new Channel();
        a.botId = 5L;
        a.chatId = "-1";
        a.verified = true;
        Channel b = new Channel();
        b.botId = 5L;
        b.chatId = "-2";
        channels.save(a);
        channels.save(b);
        assertThat(channels.findByVerifiedTrue()).extracting(c -> c.chatId).containsExactly("-1");
        assertThat(channels.countByBotId(5L)).isEqualTo(2);
        assertThat(channels.countByBotId(6L)).isZero();
    }

    @Test
    void newsDueQuery() {
        News due = new News();
        due.title = "a";
        due.body = "b";
        due.status = News.Status.SCHEDULED;
        due.publishAt = Instant.now().minusSeconds(3600);
        News future = new News();
        future.title = "c";
        future.body = "d";
        future.status = News.Status.SCHEDULED;
        future.publishAt = Instant.now().plusSeconds(3600);
        news.save(due);
        news.save(future);
        List<News> r = news.findByStatusAndPublishAtLessThanEqual(News.Status.SCHEDULED, Instant.now());
        assertThat(r).extracting(n -> n.title).containsExactly("a");
    }

    private Delivery delivery(long newsId, long channelId, Delivery.Status st, int attempts, boolean retryable,
            Instant next) {
        Delivery d = new Delivery();
        d.newsId = newsId;
        d.channelId = channelId;
        d.status = st;
        d.attempts = attempts;
        d.retryable = retryable;
        d.nextRetryAt = next;
        return deliveries.save(d);
    }

    @Test
    void deliveryQueries() {
        Instant now = Instant.now();
        Delivery ready = delivery(1, 1, Delivery.Status.FAILED, 1, true, null);
        delivery(1, 1, Delivery.Status.FAILED, 1, true, now.minusSeconds(60));
        delivery(1, 2, Delivery.Status.FAILED, 1, true, now.plusSeconds(600)); // not due
        delivery(1, 2, Delivery.Status.FAILED, 5, true, null); // attempts exhausted
        delivery(1, 2, Delivery.Status.FAILED, 1, false, null); // not retryable
        delivery(2, 2, Delivery.Status.SENT, 1, false, null);

        assertThat(deliveries.findRetryable(Delivery.Status.FAILED, 5, now)).hasSize(2).contains(ready);
        assertThat(deliveries.findByNewsId(1L)).hasSize(5);
        assertThat(deliveries.findByNewsIdAndStatus(2L, Delivery.Status.SENT)).hasSize(1);
        assertThat(deliveries.countByStatus(Delivery.Status.FAILED)).isEqualTo(5);
        assertThat(deliveries.countByChannelIdAndStatus(2L, Delivery.Status.FAILED)).isEqualTo(3);

        deliveries.deleteByChannelId(2L);
        assertThat(deliveries.count()).isEqualTo(2);
    }

    @Test
    void deliveryCountByLastAttempt() {
        Delivery d = delivery(1, 1, Delivery.Status.SENT, 1, false, null);
        d.lastAttemptAt = Instant.now();
        deliveries.save(d);
        assertThat(deliveries.countByStatusAndLastAttemptAtAfter(Delivery.Status.SENT, Instant.now().minusSeconds(60)))
                .isEqualTo(1);
        assertThat(deliveries.countByStatusAndLastAttemptAtAfter(Delivery.Status.SENT, Instant.now().plusSeconds(60)))
                .isZero();
    }

    @Test
    void statQueries() {
        for (int i = 1; i <= 3; i++) {
            ChannelStat s = new ChannelStat();
            s.channelId = 7L;
            s.subscribers = i * 10;
            s.collectedAt = Instant.parse("2024-01-0" + i + "T00:00:00Z");
            stats.save(s);
        }
        assertThat(stats.findFirstByChannelIdOrderByCollectedAtDesc(7L)).get().extracting(s -> s.subscribers)
                .isEqualTo(30L);
        assertThat(stats.findByChannelIdOrderByCollectedAtDesc(7L, PageRequest.of(0, 2))).extracting(s -> s.subscribers)
                .containsExactly(30L, 20L);
        stats.deleteByChannelId(7L);
        assertThat(stats.findFirstByChannelIdOrderByCollectedAtDesc(7L)).isEmpty();
    }
}
