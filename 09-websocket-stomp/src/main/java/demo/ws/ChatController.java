package demo.ws;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

@RestController
public class ChatController {

    public record Incoming(String sender, String content) {}

    private final ChatMessageRepository repo;

    public ChatController(ChatMessageRepository repo) {
        this.repo = repo;
    }

    /** Client sends to /app/chat; result is persisted and broadcast to /topic/messages. */
    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    public ChatMessage chat(Incoming in) {
        ChatMessage m = new ChatMessage();
        m.setSender(in.sender());
        m.setContent(in.content());
        m.setSentAt(Instant.now());
        return repo.save(m);
    }

    /** Last 50 messages, oldest first. */
    @GetMapping("/api/messages")
    public List<ChatMessage> history() {
        List<ChatMessage> l = repo.findTop50ByOrderByIdDesc();
        Collections.reverse(l);
        return l;
    }
}
