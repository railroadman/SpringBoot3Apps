package com.example.tc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;

class ProductApiIT extends AbstractIntegrationTest {

    @Autowired
    TestRestTemplate rest;
    @Autowired
    StringRedisTemplate redis;
    @Autowired
    ProductRepository repository;

    @Test
    void createsAndReadsProductAndCachesIt() {
        var created = rest.postForEntity("/products", new Product("Laptop", new BigDecimal("999.90")), Product.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long id = created.getBody().getId();

        assertThat(rest.getForObject("/products/" + id, Product.class).getName()).isEqualTo("Laptop");
        assertThat(redis.keys("products::" + id)).hasSize(1);

        // change DB behind the cache's back: cached read still returns the old value
        Product row = repository.findById(id).orElseThrow();
        row.setName("Changed");
        repository.save(row);
        assertThat(rest.getForObject("/products/" + id, Product.class).getName()).isEqualTo("Laptop");
    }

    @Test
    void searchUsesPostgresIlike() {
        repository.save(new Product("Gaming Mouse", BigDecimal.TEN));
        assertThat(repository.searchByName("MOUSE")).extracting(Product::getName).contains("Gaming Mouse");
    }

    @Test
    void publishesProductCreatedEvent() {
        String name = "Event-" + UUID.randomUUID();
        try (var consumer = new KafkaConsumer<String, String>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, UUID.randomUUID().toString(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class))) {
            consumer.subscribe(List.of("product-created"));

            rest.postForEntity("/products", new Product(name, BigDecimal.ONE), Product.class);

            // async: poll until the matching event arrives
            await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
                var values = new java.util.ArrayList<String>();
                consumer.poll(Duration.ofMillis(300)).forEach(r -> values.add(r.value()));
                assertThat(values).anyMatch(v -> v.contains(name));
            });
        }
    }
}
