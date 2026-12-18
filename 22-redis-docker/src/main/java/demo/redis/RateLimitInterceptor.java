package demo.redis;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Fixed-window limiter: INCR per client key, EXPIRE set on the first hit of the window. */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redis;
    private final int max;
    private final Duration window;

    public RateLimitInterceptor(StringRedisTemplate redis,
            @Value("${app.rate-limit.max}") int max,
            @Value("${app.rate-limit.window-seconds}") long windowSeconds) {
        this.redis = redis;
        this.max = max;
        this.window = Duration.ofSeconds(windowSeconds);
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res) throws Exception {
        String key = "rate:" + req.getRemoteAddr();
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1) {
            redis.expire(key, window);
        }
        if (count != null && count > max) {
            res.setStatus(429);
            res.getWriter().write("Too Many Requests");
            return false;
        }
        return true;
    }
}
