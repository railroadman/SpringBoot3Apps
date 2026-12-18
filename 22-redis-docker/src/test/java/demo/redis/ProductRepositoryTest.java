package demo.redis;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:sqlite:build/test-product-repo.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC",
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryTest {

    @BeforeAll
    static void createFolder() throws Exception {
        Files.createDirectories(Path.of("build"));
    }

    @Autowired
    ProductRepository repo;

    @Test
    void saveAndFind() {
        repo.save(new Product(1L, "Keyboard", 49.9));

        assertThat(repo.findById(1L)).isPresent().get()
                .extracting(Product::getName).isEqualTo("Keyboard");
        assertThat(repo.count()).isEqualTo(1);
    }

    @Test
    void findMissingIsEmpty() {
        assertThat(repo.findById(404L)).isEmpty();
    }
}
