package demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class NoteRepositoryTest {
    @Autowired NoteRepository repo;

    @Test
    void saveAndFind() {
        Note saved = repo.saveAndFlush(new Note("persisted"));

        assertThat(saved.getId()).isNotNull();
        assertThat(repo.findById(saved.getId())).get().extracting(Note::getText).isEqualTo("persisted");
        assertThat(repo.findAll()).extracting(Note::getText).contains("persisted");
    }

    @Test
    void updateText() {
        Note n = repo.saveAndFlush(new Note("old"));
        n.setText("new");
        repo.saveAndFlush(n);
        assertThat(repo.findById(n.getId()).orElseThrow().getText()).isEqualTo("new");
    }
}
