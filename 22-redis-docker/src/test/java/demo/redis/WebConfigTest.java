package demo.redis;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

class WebConfigTest {

    @Test
    void registersInterceptor() {
        WebConfig cfg = new WebConfig(mock(RateLimitInterceptor.class));

        assertThatCode(() -> cfg.addInterceptors(new InterceptorRegistry())).doesNotThrowAnyException();
    }
}
