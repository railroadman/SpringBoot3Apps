package demo.reactive;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class DemoControllerTest {

    private static ClientResponse json(String body) {
        return ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(body).build();
    }

    private static ClientResponse text(String body) {
        return ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_EVENT_STREAM_VALUE)
                .body(body).build();
    }

    private DemoController controller() {
        ExchangeFunction fn = req -> {
            String path = req.url().getPath();
            return switch (path) {
                case "/products" -> Mono.just(json("[{\"id\":1,\"name\":\"Pen\",\"price\":1.5},"
                        + "{\"id\":2,\"name\":\"Ink\",\"price\":2}]"));
                case "/products/1" -> Mono.just(json("{\"id\":1,\"name\":\"Pen\",\"price\":1.5}"));
                case "/stream/ticks" -> Mono.just(text("data:tick-0\n\ndata:tick-1\n\ndata:tick-2\n\ndata:tick-3\n\n"));
                default -> Mono.just(ClientResponse.create(HttpStatus.NOT_FOUND).build());
            };
        };
        return new DemoController(WebClient.builder().exchangeFunction(fn), 8080);
    }

    @Test
    void webClientZipsCountAndFirst() {
        StepVerifier.create(controller().webClient())
                .assertNext(m -> {
                    org.junit.jupiter.api.Assertions.assertEquals(2, m.get("count"));
                    org.junit.jupiter.api.Assertions.assertEquals(
                            new Product(1L, "Pen", new java.math.BigDecimal("1.5")), m.get("first"));
                })
                .verifyComplete();
    }

    @Test
    void clientSseTakesThree() {
        StepVerifier.create(controller().clientSse())
                .expectNext("tick-0", "tick-1", "tick-2")
                .verifyComplete();
    }

    @Test
    void operatorsAggregatesAll() {
        StepVerifier.create(controller().operators())
                .assertNext((Map<String, Object> m) -> {
                    org.junit.jupiter.api.Assertions.assertEquals(
                            List.of("flatMapConcurrency3", "zip", "retry", "onErrorResume", "limitRate"),
                            List.copyOf(m.keySet()));
                    org.junit.jupiter.api.Assertions.assertEquals("reactor-3", m.get("zip"));
                    org.junit.jupiter.api.Assertions.assertEquals(List.of(25, 50, 75, 100), m.get("limitRate"));
                })
                .expectComplete()
                .verify(java.time.Duration.ofSeconds(10));
    }
}
