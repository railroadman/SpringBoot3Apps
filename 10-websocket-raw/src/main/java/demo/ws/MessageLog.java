package demo.ws;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class MessageLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sender;
    private String text;
    private Instant createdAt = Instant.now();

    protected MessageLog() {
    }

    public MessageLog(String sender, String text) {
        this.sender = sender;
        this.text = text;
    }

    public Long getId() { return id; }
    public String getSender() { return sender; }
    public String getText() { return text; }
    public Instant getCreatedAt() { return createdAt; }
}
