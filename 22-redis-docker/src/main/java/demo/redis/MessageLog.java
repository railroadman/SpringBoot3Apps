package demo.redis;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

/** Keeps the last received pub/sub messages in memory. */
@Component
public class MessageLog {

    private final List<String> messages = new ArrayList<>();

    public synchronized void add(String m) {
        messages.add(m);
        if (messages.size() > 50) {
            messages.remove(0);
        }
    }

    public synchronized List<String> all() {
        return List.copyOf(messages);
    }
}
