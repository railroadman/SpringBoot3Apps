package demo.redis;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void constructorAndAccessors() {
        Product p = new Product(1L, "Mouse", 19.9);
        assertThat(p.getId()).isEqualTo(1L);
        assertThat(p.getName()).isEqualTo("Mouse");
        assertThat(p.getPrice()).isEqualTo(19.9);

        Product q = new Product();
        q.setId(2L);
        q.setName("Monitor");
        q.setPrice(199.0);
        assertThat(q.getId()).isEqualTo(2L);
        assertThat(q.getName()).isEqualTo("Monitor");
        assertThat(q.getPrice()).isEqualTo(199.0);
    }
}
