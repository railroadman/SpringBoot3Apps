package demo.ws;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class ChatHandler extends TextWebSocketHandler {
    private final SessionRegistry registry;
    private final MessageLogRepository log;

    public ChatHandler(SessionRegistry registry, MessageLogRepository log) {
        this.registry = registry;
        this.log = log;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession s) {
        registry.add(s);
        publish("system", name(s) + " joined (online: " + registry.size() + ")");
    }

    @Override
    protected void handleTextMessage(WebSocketSession s, TextMessage m) {
        publish(name(s), m.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession s, CloseStatus status) {
        registry.remove(s);
        publish("system", name(s) + " left (online: " + registry.size() + ")");
    }

    private void publish(String sender, String text) {
        log.save(new MessageLog(sender, text));
        registry.broadcast(sender + ": " + text);
    }

    private String name(WebSocketSession s) {
        return (String) s.getAttributes().get("name");
    }
}
