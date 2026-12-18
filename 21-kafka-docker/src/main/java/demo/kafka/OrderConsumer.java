package demo.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final OrderEventRepository repo;

    public OrderConsumer(OrderEventRepository repo) {
        this.repo = repo;
    }

    @KafkaListener(topics = KafkaConfig.TOPIC, groupId = "orders-group")
    void onOrder(ConsumerRecord<String, Order> rec) {
        Order o = rec.value();
        log.info("received key={} partition={} offset={} {}", rec.key(), rec.partition(), rec.offset(), o);
        if ("fail".equalsIgnoreCase(o.customer())) {
            throw new IllegalStateException("poison order " + o.orderId());
        }
        repo.save(new OrderEvent(o, rec.partition(), rec.offset()));
    }

    @KafkaListener(topics = KafkaConfig.DLT, groupId = "orders-dlt-group")
    void onDead(ConsumerRecord<String, Order> rec) {
        log.warn("DEAD LETTER key={} value={}", rec.key(), rec.value());
    }
}
