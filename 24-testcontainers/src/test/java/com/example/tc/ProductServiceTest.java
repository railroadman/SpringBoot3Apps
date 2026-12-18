package com.example.tc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

/**
 * Pure unit test, no Spring context and no Docker. Redis caching is declarative (@Cacheable/@CacheEvict)
 * so it is not exercised here; the service has no RedisTemplate dependency.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository repository;
    @Mock
    KafkaTemplate<String, String> kafka;

    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repository, kafka, new ObjectMapper(), "product-created");
    }

    private static Product product(Long id, String name, String price) {
        Product p = new Product(name, new BigDecimal(price));
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    @Test
    void createSavesAndPublishesEvent() {
        Product input = new Product("Laptop", new BigDecimal("999.90"));
        when(repository.save(input)).thenReturn(product(7L, "Laptop", "999.90"));

        Product result = service.create(input);

        assertThat(result.getId()).isEqualTo(7L);
        ArgumentCaptor<String> json = ArgumentCaptor.forClass(String.class);
        verify(kafka).send(eq("product-created"), eq("7"), json.capture());
        assertThat(json.getValue()).contains("\"id\":7", "\"name\":\"Laptop\"", "999.90");
    }

    @Test
    void getReturnsProduct() {
        when(repository.findById(1L)).thenReturn(Optional.of(product(1L, "Mouse", "10")));

        assertThat(service.get(1L).getName()).isEqualTo("Mouse");
    }

    @Test
    void getThrowsNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void listReturnsAll() {
        List<Product> all = List.of(product(1L, "A", "1"), product(2L, "B", "2"));
        when(repository.findAll()).thenReturn(all);

        assertThat(service.list()).isEqualTo(all);
    }

    @Test
    void updateCopiesFieldsAndSaves() {
        Product existing = product(1L, "Old", "1");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Product result = service.update(1L, new Product("New", new BigDecimal("2")));

        assertThat(result.getName()).isEqualTo("New");
        assertThat(result.getPrice()).isEqualByComparingTo("2");
        verify(repository).save(existing);
    }

    @Test
    void updateThrowsNotFoundWhenMissing() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(5L, new Product("x", BigDecimal.ONE)))
                .isInstanceOf(ResponseStatusException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void deleteDelegatesToRepository() {
        service.delete(3L);

        verify(repository).deleteById(3L);
    }
}
