package demo.ws;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

class ChatHandlerTest {

    private SessionRegistry registry;
    private MessageLogRepository repo;
    private ChatHandler handler;
    private WebSocketSession session;

    @BeforeEach
    void setUp() {
        registry = mock(SessionRegistry.class);
        repo = mock(MessageLogRepository.class);
        handler = new ChatHandler(registry, repo);
        session = mock(WebSocketSession.class);
        when(session.getAttributes()).thenReturn(Map.of("name", "bob"));
        when(registry.size()).thenReturn(1);
    }

    @Test
    void connectRegistersAndPublishesJoin() {
        handler.afterConnectionEstablished(session);
        verify(registry).add(session);
        ArgumentCaptor<MessageLog> c = ArgumentCaptor.forClass(MessageLog.class);
        verify(repo).save(c.capture());
        assertThat(c.getValue().getSender()).isEqualTo("system");
        assertThat(c.getValue().getText()).isEqualTo("bob joined (online: 1)");
        verify(registry).broadcast("system: bob joined (online: 1)");
    }

    @Test
    void textMessageIsLoggedAndBroadcast() throws Exception {
        handler.handleMessage(session, new TextMessage("hello"));
        ArgumentCaptor<MessageLog> c = ArgumentCaptor.forClass(MessageLog.class);
        verify(repo).save(c.capture());
        assertThat(c.getValue().getSender()).isEqualTo("bob");
        verify(registry).broadcast("bob: hello");
    }

    @Test
    void closeRemovesAndPublishesLeave() {
        when(registry.size()).thenReturn(0);
        handler.afterConnectionClosed(session, CloseStatus.NORMAL);
        verify(registry).remove(session);
        verify(registry).broadcast("system: bob left (online: 0)");
        verify(repo).save(any(MessageLog.class));
    }
}
