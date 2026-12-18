package demo.flyway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FlywayApplicationIT {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) throws IOException {
        Path db = Path.of("build", "test-flyway.db").toAbsolutePath();
        Files.createDirectories(db.getParent());
        Files.deleteIfExists(db);
        r.add("spring.datasource.url", () -> "jdbc:sqlite:" + db);
    }

    @Autowired MockMvc mvc;
    @Autowired ProductRepository repo;

    @Test
    void seededProductsAreListed() throws Exception {
        mvc.perform(get("/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.name=='Keyboard')].category").value("hardware"));
    }

    @Test
    void createPersistsProduct() throws Exception {
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Cable\",\"priceCents\":300,\"category\":\"hardware\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNumber());
        assertThat(repo.findAll()).extracting(Product::getName).contains("Cable");
    }

    @Test
    void migrationsListsThreeApplied() throws Exception {
        mvc.perform(get("/migrations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[2].description").value("seed products"));
    }

    @Test
    void mainClassLoads() {
        assertThat(new FlywayApplication()).isNotNull();
    }
}
