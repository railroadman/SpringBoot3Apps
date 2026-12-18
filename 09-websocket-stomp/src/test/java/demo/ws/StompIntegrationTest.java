package demo.ws;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:sqlite:build/test-ws-stomp.db")
class StompIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    ChatMessageRepository repo;

    @Test
    void messageIsBroadcastAndPersisted() throws Exception {
        WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
        client.setMessageConverter(new MappingJackson2MessageConverter());
        BlockingQueue<Map<?, ?>> queue = new LinkedBlockingQueue<>();

        StompSession session = client.connectAsync("ws://localhost:" + port + "/ws/websocket",
                new WebSocketHttpHeaders(), new StompHeaders(), new StompSessionHandlerAdapter() {})
                .get(5, TimeUnit.SECONDS);
        session.subscribe("/topic/messages", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Map.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                queue.add((Map<?, ?>) payload);
            }
        });
        Thread.sleep(500);
        session.send("/app/chat", Map.of("sender", "alice", "content", "hello"));

        Map<?, ?> got = queue.poll(5, TimeUnit.SECONDS);
        session.disconnect();
        client.stop();

        assertThat(got).isNotNull();
        assertThat(got.get("sender")).isEqualTo("alice");
        assertThat(got.get("content")).isEqualTo("hello");
        assertThat(repo.count()).isGreaterThanOrEqualTo(1);
    }
}
