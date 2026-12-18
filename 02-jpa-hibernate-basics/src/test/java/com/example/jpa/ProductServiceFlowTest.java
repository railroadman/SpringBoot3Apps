package com.example.jpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.File;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ProductServiceFlowTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        new File("build").mkdirs();
        r.add("spring.datasource.url", () -> "jdbc:sqlite:build/test-flow.db");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    ProductService service;

    private Product create(String name, String cat, String price) {
        Product p = new Product();
        p.setName(name);
        p.setCategory(cat);
        p.setPrice(new BigDecimal(price));
        return service.create(p);
    }

    @Test
    void crudFlow() {
        Product p = create("n1", "crud", "10");
        Long id = p.getId();
        assertThat(id).isNotNull();
        assertThat(p.getCreatedAt()).isNotNull();

        assertThat(service.find(id).getName()).isEqualTo("n1");
        assertThat(service.findAll()).extracting(Product::getId).contains(id);

        Product in = new Product();
        in.setName("n2");
        in.setCategory("crud");
        in.setPrice(new BigDecimal("20"));
        assertThat(service.update(id, in).getName()).isEqualTo("n2");
        assertThat(service.find(id).getName()).isEqualTo("n2");
        assertThat(service.update(-1L, in)).isNull();

        assertThat(service.delete(id)).isTrue();
        assertThat(service.delete(id)).isFalse();
        assertThat(service.find(id)).isNull();
    }

    @Test
    void searchStatsAndRaise() {
        create("a", "grp", "10");
        create("b", "grp", "30");
        assertThat(service.search("grp", new BigDecimal("20"))).hasSize(1);
        assertThat(service.search("grp", BigDecimal.ZERO)).hasSize(2);
        assertThat(service.statsByCategory()).anyMatch(r -> "grp".equals(r[0]));
        assertThat(service.raisePrices("grp", new BigDecimal("10"))).isEqualTo(2);
    }
}
