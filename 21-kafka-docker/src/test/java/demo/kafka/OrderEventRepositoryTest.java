package demo.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OrderEventRepositoryTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) throws IOException {
        Files.createDirectories(Path.of("build"));
        Files.deleteIfExists(Path.of("build", "test-repo.db"));
        r.add("spring.datasource.url", () -> "jdbc:sqlite:build/test-repo.db");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    OrderEventRepository repo;

    @Test
    void savesAndReadsBack() {
        OrderEvent saved = repo.saveAndFlush(new OrderEvent(new Order("o1", "alice", new BigDecimal("9.99")), 1, 5L));

        assertThat(saved.getId()).isNotNull();
        OrderEvent found = repo.findById(saved.getId()).orElseThrow();
        assertThat(found.getOrderId()).isEqualTo("o1");
        assertThat(found.getCustomer()).isEqualTo("alice");
        assertThat(found.getKafkaPartition()).isEqualTo(1);
        assertThat(found.getKafkaOffset()).isEqualTo(5L);
        assertThat(found.getReceivedAt()).isNotNull();
        assertThat(repo.findAll()).hasSize(1);
    }
}
