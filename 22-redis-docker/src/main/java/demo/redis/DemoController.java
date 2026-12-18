package demo.redis;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DemoController {

    private final ProductService products;
    private final StringRedisTemplate strings;
    private final RedisTemplate<String, Object> json;
    private final MessageLog log;

    public DemoController(ProductService products, StringRedisTemplate strings,
            RedisTemplate<String, Object> json, MessageLog log) {
        this.products = products;
        this.strings = strings;
        this.json = json;
        this.log = log;
    }

    // 1. Spring Cache (first call ~1s, then served from Redis for 60s)
    @GetMapping("/products/{id}")
    public Product product(@PathVariable Long id) throws InterruptedException {
        return products.get(id);
    }

    @DeleteMapping("/products/{id}/cache")
    public void evict(@PathVariable Long id) {
        products.evict(id);
    }

    // 2. Key-value: plain string and JSON
    @PutMapping("/kv/string/{key}")
    public void putString(@PathVariable String key, @RequestBody String value) {
        strings.opsForValue().set(key, value);
    }

    @GetMapping("/kv/string/{key}")
    public String getString(@PathVariable String key) {
        return strings.opsForValue().get(key);
    }

    @PutMapping("/kv/json/{key}")
    public void putJson(@PathVariable String key, @RequestBody Map<String, Object> value) {
        json.opsForValue().set(key, value);
    }

    @GetMapping("/kv/json/{key}")
    public Object getJson(@PathVariable String key) {
        return json.opsForValue().get(key);
    }

    // 3. Rate limited (see RateLimitInterceptor)
    @GetMapping("/limited/ping")
    public String ping() {
        return "pong";
    }

    // 4. Pub/Sub
    @PostMapping("/pubsub/publish")
    public void publish(@RequestBody String message) {
        strings.convertAndSend(RedisConfig.CHANNEL, message);
    }

    @GetMapping("/pubsub/received")
    public List<String> received() {
        return log.all();
    }

    // 5. Leaderboard (ZSET)
    @PostMapping("/leaderboard/{player}")
    public Double score(@PathVariable String player, @RequestParam double points) {
        return strings.opsForZSet().incrementScore("leaderboard", player, points);
    }

    @GetMapping("/leaderboard/top")
    public Map<String, Double> top(@RequestParam(defaultValue = "3") int n) {
        Set<TypedTuple<String>> top = strings.opsForZSet().reverseRangeWithScores("leaderboard", 0, n - 1);
        Map<String, Double> result = new LinkedHashMap<>();
        if (top != null) {
            top.forEach(t -> result.put(t.getValue(), t.getScore()));
        }
        return result;
    }
}
