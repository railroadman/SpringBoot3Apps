package demo.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

class RedisConfigTest {

    private final RedisConfig config = new RedisConfig();

    @Test
    void cacheConfigurationUsesTtl() {
        RedisCacheConfiguration c = config.cacheConfiguration(Duration.ofSeconds(60));

        assertThat(c.getTtlFunction().getTimeToLive("k", "v")).isEqualTo(Duration.ofSeconds(60));
    }

    @Test
    void jsonTemplateSerializers() {
        RedisConnectionFactory cf = mock(RedisConnectionFactory.class);

        RedisTemplate<String, Object> t = config.jsonRedisTemplate(cf);

        assertThat(t.getConnectionFactory()).isSameAs(cf);
        assertThat(t.getKeySerializer()).isInstanceOf(StringRedisSerializer.class);
        assertThat(t.getValueSerializer()).isInstanceOf(GenericJackson2JsonRedisSerializer.class);
    }

    @Test
    void listenerContainerCreated() {
        RedisConnectionFactory cf = mock(RedisConnectionFactory.class);

        RedisMessageListenerContainer c = config.listenerContainer(cf, new MessageLog());

        assertThat(c).isNotNull();
        assertThat(RedisConfig.CHANNEL).isEqualTo("demo-channel");
    }
}
