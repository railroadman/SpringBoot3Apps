package demo.redis;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MessageLogTest {

    @Test
    void keepsMessagesInOrder() {
        MessageLog log = new MessageLog();
        log.add("a");
        log.add("b");

        assertThat(log.all()).containsExactly("a", "b");
    }

    @Test
    void keepsOnlyLast50() {
        MessageLog log = new MessageLog();
        for (int i = 0; i < 60; i++) {
            log.add("m" + i);
        }

        assertThat(log.all()).hasSize(50).startsWith("m10").endsWith("m59");
    }
}
