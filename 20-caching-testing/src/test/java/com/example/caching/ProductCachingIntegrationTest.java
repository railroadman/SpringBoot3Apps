package com.example.caching;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.MediaType;

// Full context + real SQLite + real Caffeine; spy on repository to prove cache hits/evictions.
@SpringBootTest
@AutoConfigureMockMvc
class ProductCachingIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CacheManager cacheManager;
    @Autowired ProductService service;
    @MockitoSpyBean ProductRepository repository;

    @BeforeEach
    void reset() {
        cacheManager.getCache(ProductService.CACHE).clear();
        clearInvocations(repository);
    }

    @Test
    void secondGetIsServedFromCache() {
        Product p = service.create(new Product("Cached", 10.0));
        clearInvocations(repository);

        service.get(p.getId());
        service.get(p.getId());

        verify(repository, times(1)).findById(p.getId());
        assertThat(cacheManager.getCache(ProductService.CACHE).get(p.getId())).isNotNull();
    }

    @Test
    void updateRefreshesCacheViaCachePut() {
        Product p = service.create(new Product("Old", 1.0));
        service.get(p.getId());

        service.update(p.getId(), new Product("New", 2.0));
        clearInvocations(repository);

        assertThat(service.get(p.getId()).getName()).isEqualTo("New");
        verify(repository, times(0)).findById(p.getId());
    }

    @Test
    void deleteEvictsCacheEntry() {
        Product p = service.create(new Product("Gone", 1.0));
        service.get(p.getId());

        service.delete(p.getId());

        assertThat(cacheManager.getCache(ProductService.CACHE).get(p.getId())).isNull();
    }

    @Test
    void evictAllClearsCache() {
        Product p = service.create(new Product("E", 1.0));
        service.get(p.getId());

        service.evictAll();

        assertThat(cacheManager.getCache(ProductService.CACHE).get(p.getId())).isNull();
    }

    @Test
    void endToEndCreateThenGetWithBasicAuth() throws Exception {
        String body = mvc.perform(post("/api/products")
                .with(httpBasic("admin", "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"E2E\",\"price\":3.5}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(get("/api/products/" + id).with(httpBasic("user", "user")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("E2E"));
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        mvc.perform(get("/api/products").with(httpBasic("user", "bad")))
            .andExpect(status().isUnauthorized());
    }
}