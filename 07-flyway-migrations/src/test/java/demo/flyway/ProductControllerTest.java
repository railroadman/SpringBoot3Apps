package demo.flyway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock ProductRepository repo;
    @Mock JdbcTemplate jdbc;
    @InjectMocks ProductController controller;

    @Test
    void allReturnsRepoContent() {
        Product p = new Product();
        when(repo.findAll()).thenReturn(List.of(p));
        assertThat(controller.all()).containsExactly(p);
    }

    @Test
    void createSavesProduct() {
        Product p = new Product();
        when(repo.save(p)).thenReturn(p);
        assertThat(controller.create(p)).isSameAs(p);
    }

    @Test
    void migrationsQueriesHistory() {
        List<Map<String, Object>> rows = List.of(Map.of("version", "1"));
        when(jdbc.queryForList(org.mockito.ArgumentMatchers.contains("flyway_schema_history"))).thenReturn(rows);
        assertThat(controller.migrations()).isEqualTo(rows);
    }

    @Test
    void productAccessors() {
        Product p = new Product();
        assertThat(p.getCategory()).isEqualTo("general");
        assertThat(p.getId()).isNull();
        p.setName("n");
        p.setPriceCents(5);
        p.setCategory("c");
        assertThat(p.getName()).isEqualTo("n");
        assertThat(p.getPriceCents()).isEqualTo(5);
        assertThat(p.getCategory()).isEqualTo("c");
    }
}
