package demo.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitInterceptorTest {

    private StringRedisTemplate redis;
    private ValueOperations<String, String> ops;
    private RateLimitInterceptor interceptor;
    private MockHttpServletRequest req;
    private MockHttpServletResponse res;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        redis = mock(StringRedisTemplate.class);
        ops = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(ops);
        interceptor = new RateLimitInterceptor(redis, 5, 10);
        req = new MockHttpServletRequest();
        req.setRemoteAddr("1.2.3.4");
        res = new MockHttpServletResponse();
    }

    @Test
    void firstRequestSetsExpire() throws Exception {
        when(ops.increment("rate:1.2.3.4")).thenReturn(1L);

        assertThat(interceptor.preHandle(req, res)).isTrue();

        verify(redis).expire("rate:1.2.3.4", Duration.ofSeconds(10));
    }

    @Test
    void fifthRequestAllowedWithoutExpire() throws Exception {
        when(ops.increment("rate:1.2.3.4")).thenReturn(5L);

        assertThat(interceptor.preHandle(req, res)).isTrue();

        verify(redis, never()).expire(any(), any(Duration.class));
        assertThat(res.getStatus()).isEqualTo(200);
    }

    @Test
    void sixthRequestRejectedWith429() throws Exception {
        when(ops.increment("rate:1.2.3.4")).thenReturn(6L);

        assertThat(interceptor.preHandle(req, res)).isFalse();

        assertThat(res.getStatus()).isEqualTo(429);
        assertThat(res.getContentAsString()).isEqualTo("Too Many Requests");
    }

    @Test
    void nullCounterIsAllowed() throws Exception {
        when(ops.increment("rate:1.2.3.4")).thenReturn(null);

        assertThat(interceptor.preHandle(req, res)).isTrue();
        verify(redis, never()).expire(any(), any(Duration.class));
    }
}
