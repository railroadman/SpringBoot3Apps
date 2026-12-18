package demo.ws;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

class SessionRegistryTest {

    private WebSocketSession session(String id, boolean open) {
        WebSocketSession s = mock(WebSocketSession.class);
        when(s.getId()).thenReturn(id);
        when(s.isOpen()).thenReturn(open);
        return s;
    }

    @Test
    void addAndRemoveChangeSize() {
        SessionRegistry r = new SessionRegistry();
        WebSocketSession a = session("a", true);
        r.add(a);
        r.add(session("b", true));
        assertThat(r.size()).isEqualTo(2);
        r.remove(a);
        assertThat(r.size()).isEqualTo(1);
    }

    @Test
    void broadcastSendsToOpenSessionsOnly() throws IOException {
        SessionRegistry r = new SessionRegistry();
        WebSocketSession open = session("a", true);
        WebSocketSession closed = session("b", false);
        r.add(open);
        r.add(closed);
        r.broadcast("hi");
        verify(open).sendMessage(any(TextMessage.class));
        verify(closed, never()).sendMessage(any());
    }

    @Test
    void broadcastRemovesSessionOnIoError() throws IOException {
        SessionRegistry r = new SessionRegistry();
        WebSocketSession bad = session("a", true);
        org.mockito.Mockito.doThrow(new IOException("boom")).when(bad).sendMessage(any());
        r.add(bad);
        r.broadcast("hi");
        assertThat(r.size()).isZero();
    }
}
