package demo.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:build/test-repo.db")
class UserRepositoryTest {

    static {
        try {
            Files.createDirectories(Path.of("build"));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Autowired
    UserRepository repo;

    @Test
    void saveAndFind() {
        var u = new AppUser();
        u.setName("Ann");
        u.setEmail("a@x.com");
        u.setAge(21);
        var saved = repo.saveAndFlush(u);
        assertThat(saved.getId()).isNotNull();
        assertThat(repo.findById(saved.getId())).get().extracting(AppUser::getName).isEqualTo("Ann");
        assertThat(repo.findAll()).extracting(AppUser::getEmail).contains("a@x.com");
    }

    @Test
    void deleteRemovesUser() {
        var u = new AppUser();
        u.setName("Bob");
        var saved = repo.saveAndFlush(u);
        repo.deleteById(saved.getId());
        repo.flush();
        assertThat(repo.findById(saved.getId())).isEmpty();
    }
}
