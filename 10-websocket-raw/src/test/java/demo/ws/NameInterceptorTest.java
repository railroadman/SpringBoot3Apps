package demo.ws;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.socket.WebSocketHandler;

class NameInterceptorTest {

    private final NameInterceptor interceptor = new NameInterceptor();
    private final WebSocketHandler h = mock(WebSocketHandler.class);

    private ServerHttpRequest req(String uri) {
        ServerHttpRequest r = mock(ServerHttpRequest.class);
        org.mockito.Mockito.when(r.getURI()).thenReturn(URI.create(uri));
        return r;
    }

    @Test
    void acceptsNameAndStoresIt() {
        Map<String, Object> attrs = new HashMap<>();
        ServerHttpResponse res = mock(ServerHttpResponse.class);
        assertThat(interceptor.beforeHandshake(req("ws://x/ws?name=alice"), res, h, attrs)).isTrue();
        assertThat(attrs).containsEntry("name", "alice");
    }

    @Test
    void rejectsMissingName() {
        ServerHttpResponse res = mock(ServerHttpResponse.class);
        Map<String, Object> attrs = new HashMap<>();
        assertThat(interceptor.beforeHandshake(req("ws://x/ws"), res, h, attrs)).isFalse();
        org.mockito.Mockito.verify(res).setStatusCode(HttpStatus.BAD_REQUEST);
        assertThat(attrs).isEmpty();
    }

    @Test
    void rejectsBlankName() {
        ServerHttpResponse res = mock(ServerHttpResponse.class);
        assertThat(interceptor.beforeHandshake(req("ws://x/ws?name=%20"), res, h, new HashMap<>())).isFalse();
    }

    @Test
    void afterHandshakeIsNoOp() {
        interceptor.afterHandshake(req("ws://x/ws"), mock(ServerHttpResponse.class), h, null);
    }
}
