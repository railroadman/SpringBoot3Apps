package demo.ws;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LogController {
    private final MessageLogRepository repo;

    public LogController(MessageLogRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/api/log")
    public List<MessageLog> log() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }
}
