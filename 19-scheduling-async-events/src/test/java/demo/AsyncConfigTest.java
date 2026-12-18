package demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

class AsyncConfigTest {
    @Test
    void executorConfigured() {
        ThreadPoolTaskExecutor ex = (ThreadPoolTaskExecutor) new AsyncConfig().jobExecutor();
        try {
            assertThat(ex.getCorePoolSize()).isEqualTo(2);
            assertThat(ex.getMaxPoolSize()).isEqualTo(4);
            assertThat(ex.getThreadNamePrefix()).isEqualTo("job-");
        } finally {
            ex.shutdown();
        }
    }
}
