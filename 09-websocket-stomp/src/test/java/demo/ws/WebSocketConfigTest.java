package demo.ws;

import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.config.SimpleBrokerRegistration;
import org.springframework.web.socket.config.annotation.SockJsServiceRegistration;
import org.springframework.web.socket.config.annotation.StompEndpointRegistration;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebSocketConfigTest {

    @Test
    void registersWsEndpointWithSockJs() {
        StompEndpointRegistry registry = mock(StompEndpointRegistry.class);
        StompEndpointRegistration reg = mock(StompEndpointRegistration.class);
        when(registry.addEndpoint("/ws")).thenReturn(reg);
        when(reg.setAllowedOriginPatterns("*")).thenReturn(reg);
        when(reg.withSockJS()).thenReturn(mock(SockJsServiceRegistration.class));

        new WebSocketConfig().registerStompEndpoints(registry);

        verify(registry).addEndpoint("/ws");
        verify(reg).withSockJS();
    }

    @Test
    void configuresBroker() {
        MessageBrokerRegistry registry = mock(MessageBrokerRegistry.class);
        when(registry.enableSimpleBroker("/topic")).thenReturn(mock(SimpleBrokerRegistration.class));

        new WebSocketConfig().configureMessageBroker(registry);

        verify(registry).enableSimpleBroker("/topic");
        verify(registry).setApplicationDestinationPrefixes("/app");
    }
}
