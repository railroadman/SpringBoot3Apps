package com.example.tgmanager.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.tgmanager.domain.Bot;
import com.example.tgmanager.domain.Channel;
import com.example.tgmanager.domain.Delivery;
import com.example.tgmanager.domain.News;
import com.example.tgmanager.domain.Repositories.BotRepository;
import com.example.tgmanager.domain.Repositories.ChannelRepository;
import com.example.tgmanager.domain.Repositories.DeliveryRepository;
import com.example.tgmanager.domain.Repositories.NewsRepository;
import com.example.tgmanager.dto.Dto;
import com.example.tgmanager.dto.Dto.NewsRequest;
import com.example.tgmanager.dto.Dto.NewsView;
import com.example.tgmanager.telegram.NewsSender;
import com.example.tgmanager.telegram.NewsSender.SendResult;
import com.example.tgmanager.telegram.TelegramProperties;

/** No @Transactional here on purpose: HTTP calls must not hold the single SQLite connection. */
@Service
public class NewsService {

    private final NewsRepository news;
    private final DeliveryRepository deliveries;
    private final ChannelRepository channels;
    private final BotRepository bots;
    private final NewsSender sender;
    private final TelegramProperties props;

    public NewsService(NewsRepository news, DeliveryRepository deliveries, ChannelRepository channels,
            BotRepository bots, NewsSender sender, TelegramProperties props) {
        this.news = news;
        this.deliveries = deliveries;
        this.channels = channels;
        this.bots = bots;
        this.sender = sender;
        this.props = props;
    }

    public NewsView create(NewsRequest r) {
        boolean all = Boolean.TRUE.equals(r.all());
        List<Channel> targets;
        if (all) {
            targets = channels.findByVerifiedTrue();
        } else {
            List<Long> ids = r.channelIds() == null ? List.of() : r.channelIds().stream().distinct().toList();
            targets = channels.findAllById(ids);
            if (targets.size() != ids.size()) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Unknown channel id(s) in channelIds");
            }
        }
        if (targets.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No target channels (set channelIds or all=true)");
        }

        News n = new News();
        n.title = r.title();
        n.body = r.body();
        n.publishAt = r.publishAt();
        boolean later = r.publishAt() != null && r.publishAt().isAfter(Instant.now());
        n.status = later ? News.Status.SCHEDULED : News.Status.DONE;
        n = news.save(n);
        for (Channel c : targets) {
            Delivery d = new Delivery();
            d.newsId = n.id;
            d.channelId = c.id;
            deliveries.save(d);
        }
        if (!later) {
            process(n);
        }
        return view(n);
    }

    public List<NewsView> list() {
        return news.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().map(this::view).toList();
    }

    public NewsView get(Long id) {
        return view(find(id));
    }

    public NewsView retry(Long id) {
        News n = find(id);
        for (Delivery d : deliveries.findByNewsIdAndStatus(id, Delivery.Status.FAILED)) {
            deliver(n, d);
        }
        return view(n);
    }

    /** Scheduled job: publish news whose publishAt has come. */
    public void processDue() {
        for (News n : news.findByStatusAndPublishAtLessThanEqual(News.Status.SCHEDULED, Instant.now())) {
            process(n);
        }
    }

    /** Scheduled job: retry retryable failed deliveries. */
    public void retryFailed() {
        for (Delivery d : deliveries.findRetryable(Delivery.Status.FAILED, props.maxDeliveryAttempts(),
                Instant.now())) {
            news.findById(d.newsId).ifPresent(n -> deliver(n, d));
        }
    }

    private void process(News n) {
        for (Delivery d : deliveries.findByNewsIdAndStatus(n.id, Delivery.Status.PENDING)) {
            deliver(n, d);
        }
        n.status = News.Status.DONE;
        news.save(n);
    }

    private void deliver(News n, Delivery d) {
        d.attempts++;
        d.lastAttemptAt = Instant.now();
        Channel c = channels.findById(d.channelId).orElse(null);
        Bot b = c == null ? null : bots.findById(c.botId).orElse(null);
        if (b == null) {
            d.status = Delivery.Status.FAILED;
            d.error = "Channel or bot no longer exists";
            d.retryable = false;
        } else {
            SendResult r = sender.send(b.token, c.chatId, n.title, n.body);
            if (r.ok()) {
                d.status = Delivery.Status.SENT;
                d.telegramMessageId = r.messageId();
                d.error = null;
                d.retryable = false;
                d.nextRetryAt = null;
            } else {
                d.status = Delivery.Status.FAILED;
                d.error = r.error();
                d.retryable = r.retryable();
                long delay = r.retryAfterSeconds() != null ? r.retryAfterSeconds() : 60L * d.attempts;
                d.nextRetryAt = Instant.now().plus(Duration.ofSeconds(delay));
            }
        }
        deliveries.save(d);
    }

    private News find(Long id) {
        return news.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "News not found: " + id));
    }

    private NewsView view(News n) {
        List<Dto.DeliveryView> ds = new ArrayList<>();
        deliveries.findByNewsId(n.id).forEach(d -> ds.add(Dto.delivery(d)));
        return new NewsView(n.id, n.title, n.body, n.status.name(), n.publishAt, n.createdAt, ds);
    }
}
