package demo.mongo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ModelTest {

    @Test
    void product() {
        var p = new Product("1", "Desk", "furniture", 300.0, List.of("work"));
        assertThat(p.id()).isEqualTo("1");
        assertThat(p.name()).isEqualTo("Desk");
        assertThat(p.category()).isEqualTo("furniture");
        assertThat(p.price()).isEqualTo(300.0);
        assertThat(p.tags()).containsExactly("work");
        assertThat(p).isEqualTo(new Product("1", "Desk", "furniture", 300.0, List.of("work")));
    }

    @Test
    void categoryStats() {
        var s = new CategoryStats("c", 2, 1.5, 2.0);
        assertThat(s.category()).isEqualTo("c");
        assertThat(s.count()).isEqualTo(2);
        assertThat(s.avgPrice()).isEqualTo(1.5);
        assertThat(s.maxPrice()).isEqualTo(2.0);
        assertThat(s.toString()).contains("c");
    }
}
