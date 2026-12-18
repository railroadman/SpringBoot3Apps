package demo.mongo;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MongoAppSeedTest {

    @Test
    @SuppressWarnings("unchecked")
    void seedsWhenEmpty() throws Exception {
        ProductRepository repo = mock(ProductRepository.class);
        when(repo.count()).thenReturn(0L);

        new MongoApp().seed(repo).run();

        ArgumentCaptor<Iterable<Product>> cap = ArgumentCaptor.forClass(Iterable.class);
        verify(repo).saveAll(cap.capture());
        assertThat((List<Product>) cap.getValue()).hasSize(4)
                .extracting(Product::name).containsExactly("Laptop", "Phone", "Desk", "Chair");
    }

    @Test
    void skipsWhenNotEmpty() throws Exception {
        ProductRepository repo = mock(ProductRepository.class);
        when(repo.count()).thenReturn(4L);

        new MongoApp().seed(repo).run();

        verify(repo, never()).saveAll(anyIterable());
    }
}
