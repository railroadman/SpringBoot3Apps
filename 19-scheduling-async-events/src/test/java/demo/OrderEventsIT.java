package demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import demo.Repos.AuditRepo;
import demo.Repos.OrderRepo;

@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:build/test-orders.db")
class OrderEventsIT {
    // avoid scheduled jobs firing during the test
    @MockitoBean Jobs jobs;

    @Autowired OrderService service;
    @Autowired OrderRepo orders;
    @Autowired AuditRepo audit;

    @BeforeAll
    static void prepare() throws Exception {
        Files.createDirectories(Path.of("build"));
        Files.deleteIfExists(Path.of("build/test-orders.db"));
    }

    @Test
    void commitFiresBothListeners() {
        long before = orders.count();
        service.create("ok-item", false);
        assertThat(orders.count()).isEqualTo(before + 1);
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
            assertThat(audit.findAll()).anyMatch(a -> "AFTER_COMMIT".equals(a.kind) && a.detail.contains("ok-item")));
        assertThat(audit.findAll()).anyMatch(a -> "EVENT_SYNC".equals(a.kind));
        assertThat(audit.findAll().stream().filter(a -> "AFTER_COMMIT".equals(a.kind)).findFirst().get().thread)
            .startsWith("job-");
    }

    @Test
    void rollbackSkipsAfterCommitAndPersistsNothing() throws Exception {
        long before = orders.count();
        long auditBefore = audit.count();
        assertThatThrownBy(() -> service.create("bad-item", true)).isInstanceOf(IllegalStateException.class);
        Thread.sleep(500);
        assertThat(orders.count()).isEqualTo(before);
        assertThat(audit.count()).isEqualTo(auditBefore);
        assertThat(audit.findAll()).noneMatch(a -> a.detail != null && a.detail.contains("committed: bad-item"));
    }
}
