package demo.ws;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

@Component
public class SessionRegistry {
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public void add(WebSocketSession s) {
        // decorator makes concurrent sends to one session safe
        sessions.put(s.getId(), new ConcurrentWebSocketSessionDecorator(s, 5000, 64 * 1024));
    }

    public void remove(WebSocketSession s) {
        sessions.remove(s.getId());
    }

    public int size() {
        return sessions.size();
    }

    public void broadcast(String text) {
        TextMessage msg = new TextMessage(text);
        sessions.values().forEach(s -> {
            try {
                if (s.isOpen()) s.sendMessage(msg);
            } catch (IOException e) {
                remove(s);
            }
        });
    }
}
