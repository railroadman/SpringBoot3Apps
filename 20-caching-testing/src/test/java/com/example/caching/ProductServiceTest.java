package com.example.caching;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository repository;

    @InjectMocks
    ProductService service;

    @Test
    void getReturnsProduct() {
        Product p = new Product("A", 1.0);
        when(repository.findById(1L)).thenReturn(Optional.of(p));

        assertThat(service.get(1L)).isSameAs(p);
    }

    @Test
    void getMissingThrows() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(9L))
            .isInstanceOf(ProductNotFoundException.class)
            .hasMessage("Product not found: 9");
    }

    @Test
    void listDelegates() {
        when(repository.findAll()).thenReturn(List.of(new Product("A", 1.0)));

        assertThat(service.list()).hasSize(1);
    }

    @Test
    void createClearsId() {
        Product p = new Product("A", 1.0);
        p.setId(77L);
        when(repository.save(p)).thenReturn(p);

        Product result = service.create(p);

        assertThat(result.getId()).isNull();
        verify(repository).save(p);
    }

    @Test
    void updateSetsIdAndSaves() {
        Product p = new Product("B", 2.0);
        when(repository.existsById(4L)).thenReturn(true);
        when(repository.save(p)).thenReturn(p);

        assertThat(service.update(4L, p).getId()).isEqualTo(4L);
    }

    @Test
    void updateMissingThrows() {
        when(repository.existsById(4L)).thenReturn(false);

        assertThatThrownBy(() -> service.update(4L, new Product("B", 2.0)))
            .isInstanceOf(ProductNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void deleteRemoves() {
        when(repository.existsById(3L)).thenReturn(true);

        service.delete(3L);

        verify(repository).deleteById(3L);
    }

    @Test
    void deleteMissingThrows() {
        when(repository.existsById(3L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(3L)).isInstanceOf(ProductNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void evictAllIsNoOpWithoutCacheProxy() {
        service.evictAll();
    }
}
