package demo.redis;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = DemoController.class,
        properties = { "app.rate-limit.max=5", "app.rate-limit.window-seconds=10" })
class DemoControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductService products;
    @MockitoBean
    StringRedisTemplate strings;
    @MockitoBean
    RedisTemplate<String, Object> json;
    @MockitoBean
    MessageLog log;

    @SuppressWarnings("unchecked")
    ValueOperations<String, String> strOps = org.mockito.Mockito.mock(ValueOperations.class);
    @SuppressWarnings("unchecked")
    ValueOperations<String, Object> jsonOps = org.mockito.Mockito.mock(ValueOperations.class);
    @SuppressWarnings("unchecked")
    ZSetOperations<String, String> zops = org.mockito.Mockito.mock(ZSetOperations.class);

    @BeforeEach
    void setUp() {
        when(strings.opsForValue()).thenReturn(strOps);
        when(strings.opsForZSet()).thenReturn(zops);
        when(json.opsForValue()).thenReturn(jsonOps);
    }

    @Test
    void productReturnsJson() throws Exception {
        when(products.get(1L)).thenReturn(new Product(1L, "Keyboard", 49.9));

        mvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.price").value(49.9));
    }

    @Test
    void evictCallsService() throws Exception {
        mvc.perform(delete("/api/products/2/cache")).andExpect(status().isOk());
        verify(products).evict(2L);
    }

    @Test
    void putAndGetString() throws Exception {
        mvc.perform(put("/api/kv/string/k").contentType(MediaType.TEXT_PLAIN).content("v"))
                .andExpect(status().isOk());
        verify(strOps).set("k", "v");

        when(strOps.get("k")).thenReturn("v");
        mvc.perform(get("/api/kv/string/k"))
                .andExpect(status().isOk())
                .andExpect(content().string("v"));
    }

    @Test
    void putAndGetJson() throws Exception {
        mvc.perform(put("/api/kv/json/j").contentType(MediaType.APPLICATION_JSON).content("{\"a\":1}"))
                .andExpect(status().isOk());
        verify(jsonOps).set(eq("j"), eq(Map.of("a", 1)));

        when(jsonOps.get("j")).thenReturn(Map.of("a", 1));
        mvc.perform(get("/api/kv/json/j"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.a").value(1));
    }

    @Test
    void publishSendsToChannel() throws Exception {
        mvc.perform(post("/api/pubsub/publish").contentType(MediaType.TEXT_PLAIN).content("hello"))
                .andExpect(status().isOk());
        verify(strings).convertAndSend(RedisConfig.CHANNEL, "hello");
    }

    @Test
    void receivedReturnsLog() throws Exception {
        when(log.all()).thenReturn(List.of("a", "b"));

        mvc.perform(get("/api/pubsub/received"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("a"))
                .andExpect(jsonPath("$[1]").value("b"));
    }

    @Test
    void scoreIncrementsPlayer() throws Exception {
        when(zops.incrementScore("leaderboard", "bob", 10.0)).thenReturn(30.0);

        mvc.perform(post("/api/leaderboard/bob").param("points", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string("30.0"));
    }

    @Test
    void topReturnsOrderedMap() throws Exception {
        Set<TypedTuple<String>> tuples = new LinkedHashSet<>();
        tuples.add(new DefaultTypedTuple<>("alice", 50.0));
        tuples.add(new DefaultTypedTuple<>("bob", 30.0));
        when(zops.reverseRangeWithScores("leaderboard", 0, 1)).thenReturn(tuples);

        mvc.perform(get("/api/leaderboard/top").param("n", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alice").value(50.0))
                .andExpect(jsonPath("$.bob").value(30.0));
    }

    @Test
    void topHandlesNullResult() throws Exception {
        when(zops.reverseRangeWithScores(any(), eq(0L), eq(2L))).thenReturn(null);

        mvc.perform(get("/api/leaderboard/top"))
                .andExpect(status().isOk())
                .andExpect(content().json("{}"));
    }

    @Test
    void pingAllowedThenLimited() throws Exception {
        when(strOps.increment(any())).thenReturn(1L, 5L, 6L);

        mvc.perform(get("/api/limited/ping")).andExpect(status().isOk()).andExpect(content().string("pong"));
        verify(strings).expire(any(), any(java.time.Duration.class));
        mvc.perform(get("/api/limited/ping")).andExpect(status().isOk());
        mvc.perform(get("/api/limited/ping")).andExpect(status().isTooManyRequests());
    }
}
