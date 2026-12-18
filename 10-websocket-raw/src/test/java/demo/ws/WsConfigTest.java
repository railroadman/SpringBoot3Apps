package demo.ws;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistration;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

class WsConfigTest {

    @Test
    void registersHandlerOnWsPath() {
        ChatHandler handler = mock(ChatHandler.class);
        NameInterceptor interceptor = new NameInterceptor();
        WebSocketHandlerRegistry registry = mock(WebSocketHandlerRegistry.class);
        WebSocketHandlerRegistration reg = mock(WebSocketHandlerRegistration.class, RETURNS_SELF);
        when(registry.addHandler(any(WebSocketHandler.class), eq("/ws"))).thenReturn(reg);

        new WsConfig(handler, interceptor).registerWebSocketHandlers(registry);

        verify(registry).addHandler(handler, "/ws");
        verify(reg).addInterceptors(interceptor);
        verify(reg).setAllowedOrigins("*");
    }
}
