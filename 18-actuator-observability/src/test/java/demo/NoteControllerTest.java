package demo;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NoteControllerTest {
    private NoteRepository repo;
    private SimpleMeterRegistry registry;
    private NoteController controller;

    @BeforeEach
    void setUp() {
        repo = mock(NoteRepository.class);
        registry = new SimpleMeterRegistry();
        controller = new NoteController(repo, registry);
    }

    @Test
    void createSavesNoteAndIncrementsCounter() {
        Note in = new Note("hello");
        when(repo.save(in)).thenReturn(in);

        Note out = controller.create(in);

        assertThat(out).isSameAs(in);
        verify(repo).save(in);
        assertThat(registry.get("notes.created").counter().count()).isEqualTo(1.0);
        controller.create(in);
        assertThat(registry.get("notes.created").counter().count()).isEqualTo(2.0);
    }

    @Test
    void listReturnsNotesAndRecordsTimer() {
        List<Note> notes = List.of(new Note("a"), new Note("b"));
        when(repo.findAll()).thenReturn(notes);

        assertThat(controller.list()).isEqualTo(notes);

        var timer = registry.get("notes.list.time").timer();
        assertThat(timer.count()).isEqualTo(1);
        assertThat(timer.totalTime(TimeUnit.NANOSECONDS)).isGreaterThanOrEqualTo(0);
    }
}
