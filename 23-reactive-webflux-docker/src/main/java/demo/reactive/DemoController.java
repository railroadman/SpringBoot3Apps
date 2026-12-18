package demo.reactive;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class DemoController {

    private final WebClient client;

    public DemoController(WebClient.Builder builder, @Value("${server.port:8080}") int port) {
        this.client = builder.baseUrl("http://localhost:" + port).build();
    }

    /** WebClient calling this very app: /products and /products/1 in parallel, then zipped. */
    @GetMapping("/demo/client")
    Mono<Map<String, Object>> webClient() {
        Mono<java.util.List<Product>> all = client.get().uri("/products").retrieve()
                .bodyToFlux(Product.class).collectList();
        Mono<Product> first = client.get().uri("/products/1").retrieve().bodyToMono(Product.class);
        return Mono.zip(all, first, (a, f) -> Map.of("count", (Object) a.size(), "first", f));
    }

    /** Streams the WebClient view of the SSE endpoint (first 3 ticks). */
    @GetMapping("/demo/client-sse")
    Flux<String> clientSse() {
        return client.get().uri("/stream/ticks").retrieve().bodyToFlux(String.class).take(3);
    }

    @GetMapping("/demo/operators")
    Mono<Map<String, Object>> operators() {
        return Mono.zip(
                Operators.squaresConcurrent(10).collectList(),
                Operators.zipped(),
                Operators.flakyWithRetry(),
                Operators.alwaysFailsWithFallback(),
                Operators.limitRate())
                .map(t -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("flatMapConcurrency3", t.getT1());
                    m.put("zip", t.getT2());
                    m.put("retry", t.getT3());
                    m.put("onErrorResume", t.getT4());
                    m.put("limitRate", t.getT5());
                    return m;
                });
    }
}
