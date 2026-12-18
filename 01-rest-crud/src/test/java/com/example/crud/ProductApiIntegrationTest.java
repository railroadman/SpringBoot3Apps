package com.example.crud;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiIntegrationTest {

    @DynamicPropertySource
    static void db(DynamicPropertyRegistry r) throws IOException {
        Path dir = Path.of("build");
        Files.createDirectories(dir);
        Path file = dir.resolve("test-product-api.db");
        Files.deleteIfExists(file);
        r.add("spring.datasource.url", () -> "jdbc:sqlite:" + file);
    }

    @Autowired MockMvc mvc;
    @Autowired ProductRepository repo;

    @Test
    void crudRoundTrip() throws Exception {
        String body = mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Pen\",\"price\":1.50,\"quantity\":3}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(body);
        assertThat(m.find()).isTrue();
        long id = Long.parseLong(m.group(1));

        mvc.perform(get("/api/products/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pen"));

        mvc.perform(put("/api/products/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ink\",\"price\":2.00,\"quantity\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ink"));
        assertThat(repo.findById(id)).get().extracting(Product::getName).isEqualTo("Ink");

        mvc.perform(get("/api/products")).andExpect(status().isOk());

        mvc.perform(delete("/api/products/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/products/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void entityAccessors() {
        Product p = new Product();
        p.setId(1L);
        p.setName("A");
        p.setPrice(BigDecimal.TEN);
        p.setQuantity(2);
        assertThat(p.getId()).isEqualTo(1L);
        assertThat(p.getName()).isEqualTo("A");
        assertThat(p.getPrice()).isEqualByComparingTo("10");
        assertThat(p.getQuantity()).isEqualTo(2);
        assertThat(new NotFoundException(3L)).hasMessage("Product 3 not found");
    }
}
