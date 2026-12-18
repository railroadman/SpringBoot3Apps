package demo.kafka;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class OrderEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderId;
    private String customer;
    private BigDecimal amount;
    private int kafkaPartition;
    private long kafkaOffset;
    private Instant receivedAt = Instant.now();

    protected OrderEvent() {
    }

    public OrderEvent(Order o, int partition, long offset) {
        this.orderId = o.orderId();
        this.customer = o.customer();
        this.amount = o.amount();
        this.kafkaPartition = partition;
        this.kafkaOffset = offset;
    }

    public Long getId() { return id; }
    public String getOrderId() { return orderId; }
    public String getCustomer() { return customer; }
    public BigDecimal getAmount() { return amount; }
    public int getKafkaPartition() { return kafkaPartition; }
    public long getKafkaOffset() { return kafkaOffset; }
    public Instant getReceivedAt() { return receivedAt; }
}
