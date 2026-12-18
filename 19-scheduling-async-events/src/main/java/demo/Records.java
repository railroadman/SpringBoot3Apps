package demo;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

public class Records {

    @Entity
    @Table(name = "job_result")
    public static class JobResult {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        public String source;   // scheduled-fixedRate, scheduled-cron, async
        public String message;
        public String thread;
        public Instant createdAt = Instant.now();
    }

    @Entity
    @Table(name = "audit_log")
    public static class Audit {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        public String kind;     // EVENT_SYNC, AFTER_COMMIT
        public String detail;
        public String thread;
        public Instant createdAt = Instant.now();
    }

    @Entity
    @Table(name = "orders")
    public static class Order {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        public Long id;
        public String item;
    }

    public record OrderCreated(Long orderId, String item) {}
}
