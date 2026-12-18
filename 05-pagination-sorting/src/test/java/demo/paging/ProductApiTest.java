package demo.paging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) throws Exception {
        Path dir = Path.of("build");
        Files.createDirectories(dir);
        Files.deleteIfExists(dir.resolve("test-paging.db"));
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:build/test-paging.db");
    }

    @Autowired
    MockMvc mvc;
    @Autowired
    ProductRepository repo;
    @Autowired
    ObjectMapper om;

    @Test
    void seedCreatesProducts() {
        assertThat(repo.count()).isGreaterThanOrEqualTo(25);
    }

    @Test
    void pageDefaultsToFiveSortedById() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.content[0].name").value("Product 1"))
                .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    void pageFiltersAndSorts() throws Exception {
        mvc.perform(get("/products")
                        .param("q", "product 1")
                        .param("size", "3")
                        .param("sort", "name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.size").value(3));
    }

    @Test
    void pageSizeCappedAtMax() throws Exception {
        mvc.perform(get("/products").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(50));
    }

    @Test
    void sliceReturnsContent() throws Exception {
        mvc.perform(get("/products/slice").param("size", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(4))
                .andExpect(jsonPath("$.first").value(true));
    }

    @Test
    void createAndUpdate() throws Exception {
        String body = om.writeValueAsString(new ProductController.ProductRequest("Widget", new BigDecimal("12.50")));
        String json = mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Widget"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn().getResponse().getContentAsString();
        long id = om.readTree(json).get("id").asLong();

        String upd = om.writeValueAsString(new ProductController.ProductRequest("Gadget", new BigDecimal("99.00")));
        mvc.perform(put("/products/{id}", id).contentType(MediaType.APPLICATION_JSON).content(upd))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gadget"));

        Product p = repo.findById(id).orElseThrow();
        assertThat(p.getName()).isEqualTo("Gadget");
        assertThat(p.getPrice()).isEqualByComparingTo("99.00");
        assertThat(p.getUpdatedAt()).isNotNull();
    }

    @Test
    void updateUnknownIdFails() {
        String upd = "{\"name\":\"x\",\"price\":1}";
        assertThatThrownBy(() -> mvc.perform(put("/products/{id}", 987654L)
                        .contentType(MediaType.APPLICATION_JSON).content(upd)))
                .hasRootCauseInstanceOf(NoSuchElementException.class);
    }
}
