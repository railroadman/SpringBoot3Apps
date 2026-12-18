package demo.reactive;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class FunctionalRoutesTest {

    private final WebTestClient client =
            WebTestClient.bindToRouterFunction(new FunctionalRoutes().hello()).build();

    @Test
    void helloReturnsText() {
        client.get().uri("/fn/hello").exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("hello from functional endpoint");
    }

    @Test
    void unknownPathIs404() {
        client.get().uri("/fn/nope").exchange().expectStatus().isNotFound();
    }
}
