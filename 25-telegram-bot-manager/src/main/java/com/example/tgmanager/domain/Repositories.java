package com.example.tgmanager.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public final class Repositories {

    private Repositories() {
    }

    public interface BotRepository extends JpaRepository<Bot, Long> {
        boolean existsByToken(String token);
    }

    public interface ChannelRepository extends JpaRepository<Channel, Long> {
        List<Channel> findByVerifiedTrue();

        long countByBotId(Long botId);
    }

    public interface NewsRepository extends JpaRepository<News, Long> {
        List<News> findByStatusAndPublishAtLessThanEqual(News.Status status, Instant now);
    }

    public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
        List<Delivery> findByNewsId(Long newsId);

        List<Delivery> findByNewsIdAndStatus(Long newsId, Delivery.Status status);

        long countByStatus(Delivery.Status status);

        long countByStatusAndLastAttemptAtAfter(Delivery.Status status, Instant since);

        long countByChannelIdAndStatus(Long channelId, Delivery.Status status);

        void deleteByChannelId(Long channelId);

        @Query("select d from Delivery d where d.status = :status and d.retryable = true and d.attempts < :max "
                + "and (d.nextRetryAt is null or d.nextRetryAt <= :now)")
        List<Delivery> findRetryable(@Param("status") Delivery.Status status, @Param("max") int max,
                @Param("now") Instant now);
    }

    public interface ChannelStatRepository extends JpaRepository<ChannelStat, Long> {
        List<ChannelStat> findByChannelIdOrderByCollectedAtDesc(Long channelId, Pageable pageable);

        Optional<ChannelStat> findFirstByChannelIdOrderByCollectedAtDesc(Long channelId);

        void deleteByChannelId(Long channelId);
    }
}
