package demo.ws;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Sort;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MessageLogRepositoryTest {

    @Autowired
    MessageLogRepository repo;

    @Test
    void savesAndReadsSortedDesc() {
        repo.save(new MessageLog("a", "one"));
        repo.save(new MessageLog("b", "two"));
        List<MessageLog> all = repo.findAll(Sort.by(Sort.Direction.DESC, "id"));
        assertThat(all).hasSize(2);
        assertThat(all.get(0).getText()).isEqualTo("two");
        assertThat(all.get(0).getId()).isNotNull();
        assertThat(all.get(0).getSender()).isEqualTo("b");
        assertThat(all.get(0).getCreatedAt()).isNotNull();
    }
}
