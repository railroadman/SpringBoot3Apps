package com.example.jpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:data/test.db")
class ProductServiceTest {

    @Autowired
    ProductService service;

    @Test
    void prePersistSetsTimestampsAndJpqlFinds() {
        Product p = new Product();
        p.setName("Test");
        p.setCategory("test-cat");
        p.setPrice(new BigDecimal("10"));
        service.create(p);
        assertNotNull(p.getCreatedAt());
        assertFalse(service.search("test-cat", BigDecimal.ONE).isEmpty());
    }
}
