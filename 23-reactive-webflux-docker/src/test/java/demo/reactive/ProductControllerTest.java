package demo.reactive;

import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@WebFluxTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    WebTestClient client;

    @MockitoBean
    ProductRepository repository;

    @Test
    void listsProducts() {
        when(repository.findAll()).thenReturn(Flux.just(new Product(1L, "Pen", new BigDecimal("1.50"))));

        client.get().uri("/products").exchange()
                .expectStatus().isOk()
                .expectBodyList(Product.class).hasSize(1);
    }

    @Test
    void missingProductIs404() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        client.get().uri("/products/99").exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.detail").isEqualTo("Product 99 not found");
    }

    @Test
    void negativePriceIs400() {
        client.post().uri("/products")
                .bodyValue(new Product(null, "Bad", new BigDecimal("-1")))
                .exchange()
                .expectStatus().isBadRequest();
    }
}
