package com.example.tc;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** JPA slice only: no web, Redis or Kafka. Real PostgreSQL instead of the embedded H2. */
@Tag("containers")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class ProductRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    ProductRepository repository;

    @Test
    void savesAndSearchesCaseInsensitively() {
        repository.save(new Product("Keyboard", new BigDecimal("49.99")));

        assertThat(repository.searchByName("keyBOARD")).hasSize(1);
        assertThat(repository.findAll()).extracting(Product::getId).doesNotContainNull();
    }
}
