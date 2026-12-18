package demo.jpa;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiTest {

    @DynamicPropertySource
    static void db(DynamicPropertyRegistry r) throws IOException {
        Path dir = Path.of("build");
        Files.createDirectories(dir);
        Files.deleteIfExists(dir.resolve("test-jpa.db"));
        r.add("spring.datasource.url", () -> "jdbc:sqlite:build/test-jpa.db");
    }

    @Autowired MockMvc mvc;
    @Autowired ProductRepository repo;

    @Test
    void seedLoaded() {
        assertThat(repo.count()).isEqualTo(6);
        assertThat(repo.countByCategory("books")).isEqualTo(2);
        Product p = repo.findAll().get(0);
        assertThat(p.getId()).isNotNull();
        assertThat(p.getName()).isEqualTo("Laptop");
        assertThat(p.getCategory()).isEqualTo("electronics");
        assertThat(p.getPrice()).isEqualByComparingTo("1200.00");
        assertThat(p.getStock()).isEqualTo(5);
        assertThat(p.isActive()).isTrue();
    }

    @Test
    void all() throws Exception {
        mvc.perform(get("/products")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(6)));
    }

    @Test
    void byCategory() throws Exception {
        mvc.perform(get("/products/category/ELECTRONICS")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void priceRange() throws Exception {
        mvc.perform(get("/products/price-range").param("min", "10").param("max", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Novel")));
    }

    @Test
    void search() throws Exception {
        mvc.perform(get("/products/search").param("q", "o").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    void inStock() throws Exception {
        mvc.perform(get("/products/in-stock").param("min", "10")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].name", is("Novel")));
        mvc.perform(get("/products/in-stock")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
    }

    @Test
    void outOfStock() throws Exception {
        mvc.perform(get("/products/out-of-stock")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Phone")));
    }

    @Test
    void filterNoParams() throws Exception {
        mvc.perform(get("/products/filter")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(6)));
    }

    @Test
    void filterAllParams() throws Exception {
        mvc.perform(get("/products/filter").param("category", "Electronics").param("minPrice", "100")
                .param("maxPrice", "1000").param("inStock", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Headphones")));
    }

    @Test
    void summary() throws Exception {
        mvc.perform(get("/products/summary/home")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Mug")));
    }

    @Test
    void dto() throws Exception {
        mvc.perform(get("/products/dto")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].category").exists());
    }

    @Test
    void specsAndRepoDirect() {
        assertThat(repo.findAll(ProductSpecs.inStock(false))).hasSize(6);
        assertThat(repo.findAll(Specification.allOf(ProductSpecs.minPrice(new BigDecimal("100")),
                ProductSpecs.maxPrice(null)))).hasSize(4);
        assertThat(repo.findByNameContainingIgnoreCase("MUG", PageRequest.of(0, 5)).getTotalElements()).isEqualTo(1);
        assertThat(new ProductDto("a", "b", BigDecimal.ONE).name()).isEqualTo("a");
    }
}
