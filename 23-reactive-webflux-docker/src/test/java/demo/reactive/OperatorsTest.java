package demo.reactive;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

class OperatorsTest {

    @Test
    void zipCombinesBoth() {
        StepVerifier.create(Operators.zipped())
                .expectNext("reactor-3")
                .verifyComplete();
    }

    @Test
    void retryEventuallySucceeds() {
        StepVerifier.create(Operators.flakyWithRetry())
                .expectNext("ok after 3 attempts")
                .verifyComplete();
    }

    @Test
    void fallbackOnError() {
        StepVerifier.create(Operators.alwaysFailsWithFallback())
                .expectNext("fallback (boom)")
                .verifyComplete();
    }

    @Test
    void flatMapEmitsAllSquares() {
        StepVerifier.create(Operators.squaresConcurrent(5).collectSortedList())
                .expectNext(List.of(1, 4, 9, 16, 25))
                .expectComplete()
                .verify(Duration.ofSeconds(5));
    }
}
