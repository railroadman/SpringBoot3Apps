package demo.reactive;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Pure Reactor examples, no Spring: easy to test with StepVerifier. */
public final class Operators {

    private Operators() {
    }

    /** flatMap with concurrency 3: at most 3 inner publishers subscribed at once; order not guaranteed. */
    public static Flux<Integer> squaresConcurrent(int count) {
        return Flux.range(1, count)
                .flatMap(i -> Mono.just(i * i).delayElement(Duration.ofMillis(50)), 3);
    }

    /** zip waits for both sources and combines them. */
    public static Mono<String> zipped() {
        Mono<String> name = Mono.just("reactor").delayElement(Duration.ofMillis(50));
        Mono<Integer> version = Mono.just(3).delayElement(Duration.ofMillis(100));
        return Mono.zip(name, version, (n, v) -> n + "-" + v);
    }

    /** Fails twice, succeeds on 3rd subscription; retry(3) resubscribes. */
    public static Mono<String> flakyWithRetry() {
        AtomicInteger attempts = new AtomicInteger();
        return Mono.defer(() -> attempts.incrementAndGet() < 3
                        ? Mono.<String>error(new IllegalStateException("fail #" + attempts.get()))
                        : Mono.just("ok after " + attempts.get() + " attempts"))
                .retry(3);
    }

    /** Always fails; onErrorResume provides a fallback value. */
    public static Mono<String> alwaysFailsWithFallback() {
        return Mono.<String>error(new IllegalStateException("boom"))
                .retry(1)
                .onErrorResume(e -> Mono.just("fallback (" + e.getMessage() + ")"));
    }

    /** Backpressure: the subscriber requests in batches; limitRate(10) makes upstream request 10 at a time. */
    public static Mono<List<Integer>> limitRate() {
        return Flux.range(1, 100).limitRate(10).filter(i -> i % 25 == 0).collectList();
    }
}
