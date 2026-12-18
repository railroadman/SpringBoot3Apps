package demo.reactive;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

/** Context-free tests (no Spring context, no DB): controller bound directly with a mocked repository. */
class ProductControllerBranchesTest {

    ProductRepository repository;
    ProductController controller;
    WebTestClient client;

    @BeforeEach
    void setUp() {
        repository = mock(ProductRepository.class);
        controller = new ProductController(repository);
        client = WebTestClient.bindToController(controller).controllerAdvice(new GlobalErrorHandler()).build();
    }

    @Test
    void filterByNameUsesSearch() {
        when(repository.findByNameContainingIgnoreCase("pe"))
                .thenReturn(Flux.just(new Product(1L, "Pen", BigDecimal.ONE)));

        client.get().uri("/products?name=pe").exchange()
                .expectStatus().isOk()
                .expectBodyList(Product.class).hasSize(1);
    }

    @Test
    void getOneFound() {
        when(repository.findById(1L)).thenReturn(Mono.just(new Product(1L, "Pen", BigDecimal.ONE)));

        client.get().uri("/products/1").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Pen");
    }

    @Test
    void getOneMissingIs404ProblemDetail() {
        when(repository.findById(5L)).thenReturn(Mono.empty());

        client.get().uri("/products/5").exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.status").isEqualTo(404);
    }

    @Test
    void createReturns201() {
        when(repository.save(any(Product.class)))
                .thenReturn(Mono.just(new Product(10L, "Pen", new BigDecimal("2"))));

        client.post().uri("/products")
                .bodyValue(new Product(null, "Pen", new BigDecimal("2")))
                .exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.id").isEqualTo(10);
    }

    @Test
    void createWithNullPriceIs400() {
        client.post().uri("/products")
                .bodyValue(new Product(null, "NoPrice", null))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.detail").isEqualTo("price must be >= 0");
    }

    @Test
    void deleteReturns204() {
        when(repository.deleteById(3L)).thenReturn(Mono.empty());

        client.delete().uri("/products/3").exchange().expectStatus().isNoContent();
        verify(repository).deleteById(3L);
    }

    @Test
    void ticksVirtualTime() {
        StepVerifier.withVirtualTime(() -> controller.ticks().take(3))
                .thenAwait(Duration.ofSeconds(3))
                .expectNext("tick-0", "tick-1", "tick-2")
                .verifyComplete();
    }

    @Test
    void ticksOverSse() {
        StepVerifier.create(client.get().uri("/stream/ticks")
                        .exchange()
                        .expectStatus().isOk()
                        .returnResult(String.class)
                        .getResponseBody().take(3))
                .expectNext("tick-0", "tick-1", "tick-2")
                .expectComplete()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    void streamProductsVirtualTime() {
        Product a = new Product(1L, "A", BigDecimal.ONE);
        Product b = new Product(2L, "B", BigDecimal.TEN);
        when(repository.findAll()).thenReturn(Flux.just(a, b));

        StepVerifier.withVirtualTime(controller::streamProducts)
                .thenAwait(Duration.ofSeconds(1))
                .expectNext(a, b)
                .verifyComplete();
    }
}
