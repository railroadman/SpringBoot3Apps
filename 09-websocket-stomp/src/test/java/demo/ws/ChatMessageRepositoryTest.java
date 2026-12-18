package demo.ws;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.datasource.url=jdbc:sqlite:build/test-ws-jpa.db")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ChatMessageRepositoryTest {

    @Autowired
    ChatMessageRepository repo;

    @Test
    void findTop50ReturnsNewestFirstAndLimitsTo50() {
        for (int i = 0; i < 55; i++) {
            ChatMessage m = new ChatMessage();
            m.setSender("s");
            m.setContent("m" + i);
            m.setSentAt(Instant.now());
            repo.save(m);
        }
        List<ChatMessage> top = repo.findTop50ByOrderByIdDesc();

        assertThat(top).hasSize(50);
        assertThat(top.get(0).getContent()).isEqualTo("m54");
        assertThat(top.get(0).getId()).isNotNull();
        assertThat(top.get(0).getSender()).isEqualTo("s");
        assertThat(top.get(0).getSentAt()).isNotNull();
    }
}
