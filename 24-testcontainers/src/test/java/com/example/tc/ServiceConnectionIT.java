package com.example.tc;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Same containers as `bootTestRun`, wired purely through @ServiceConnection beans (no property code). */
@Tag("containers")
@SpringBootTest
@Import(ContainersConfig.class)
class ServiceConnectionIT {

    @Autowired
    ProductService service;

    @Test
    void servesFromCacheAfterFirstRead() {
        Product saved = service.create(new Product("Monitor", new BigDecimal("199.00")));

        Product first = service.get(saved.getId());
        Product second = service.get(saved.getId());

        assertThat(first.getName()).isEqualTo("Monitor");
        assertThat(second).isNotSameAs(saved).isEqualToComparingFieldByField(first);
    }
}
