package demo.ws;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

/** Rejects handshake without ?name=..., stores it in session attributes. */
@Component
public class NameInterceptor implements HandshakeInterceptor {
    @Override
    public boolean beforeHandshake(ServerHttpRequest req, ServerHttpResponse res,
                                   WebSocketHandler h, Map<String, Object> attrs) {
        String name = UriComponentsBuilder.fromUri(req.getURI()).build().getQueryParams().getFirst("name");
        if (name == null || name.isBlank()) {
            res.setStatusCode(HttpStatus.BAD_REQUEST);
            return false;
        }
        attrs.put("name", name);
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest req, ServerHttpResponse res, WebSocketHandler h, Exception ex) {
    }
}
