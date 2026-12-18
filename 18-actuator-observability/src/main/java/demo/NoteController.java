package demo;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notes")
public class NoteController {
    private static final Logger log = LoggerFactory.getLogger(NoteController.class);

    private final NoteRepository repo;
    private final Counter created;
    private final Timer listTimer;

    public NoteController(NoteRepository repo, MeterRegistry registry) {
        this.repo = repo;
        this.created = Counter.builder("notes.created").description("Notes created").register(registry);
        this.listTimer = Timer.builder("notes.list.time").description("Time to list notes").register(registry);
    }

    @PostMapping
    public Note create(@RequestBody Note note) {
        Note saved = repo.save(note);
        created.increment();
        log.info("Created note id={}", saved.getId());
        return saved;
    }

    @GetMapping
    public List<Note> list() {
        log.debug("Listing notes");
        return listTimer.record(repo::findAll);
    }
}
