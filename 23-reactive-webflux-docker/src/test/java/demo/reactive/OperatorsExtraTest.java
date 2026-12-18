package demo.reactive;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

class OperatorsExtraTest {

    @Test
    void limitRateKeepsMultiplesOf25() {
        StepVerifier.create(Operators.limitRate())
                .expectNext(List.of(25, 50, 75, 100))
                .verifyComplete();
    }

    @Test
    void squaresConcurrentVirtualTime() {
        StepVerifier.withVirtualTime(() -> Operators.squaresConcurrent(6).collectSortedList())
                .thenAwait(Duration.ofSeconds(1))
                .expectNext(List.of(1, 4, 9, 16, 25, 36))
                .verifyComplete();
    }

    @Test
    void zippedVirtualTime() {
        StepVerifier.withVirtualTime(Operators::zipped)
                .expectNoEvent(Duration.ofMillis(99))
                .thenAwait(Duration.ofMillis(1))
                .expectNext("reactor-3")
                .verifyComplete();
    }
}
