package demo.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductServiceTest {

    private ProductRepository repo;
    private ProductService service;

    @BeforeEach
    void setUp() {
        repo = mock(ProductRepository.class);
        service = new ProductService(repo);
    }

    @Test
    void getReturnsProductWhenFound() throws Exception {
        Product p = new Product(1L, "Keyboard", 49.9);
        when(repo.findById(1L)).thenReturn(Optional.of(p));

        assertThat(service.get(1L)).isSameAs(p);
    }

    @Test
    void getReturnsNullWhenMissing() throws Exception {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.get(9L)).isNull();
    }

    @Test
    void evictDoesNothingObservable() {
        service.evict(1L);
        verify(repo, never()).deleteById(any());
    }

    @Test
    void seedSavesProductsWhenEmpty() throws Exception {
        when(repo.count()).thenReturn(0L);

        service.seed().run();

        verify(repo, times(3)).save(any(Product.class));
    }

    @Test
    void seedSkipsWhenDataExists() throws Exception {
        when(repo.count()).thenReturn(3L);

        service.seed().run();

        verify(repo, never()).save(any(Product.class));
    }
}
