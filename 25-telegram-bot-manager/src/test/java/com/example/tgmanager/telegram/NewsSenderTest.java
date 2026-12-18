package com.example.tgmanager.telegram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.example.tgmanager.telegram.NewsSender.SendResult;

class NewsSenderTest {

    private static final String URL = "https://api.telegram.org/botTOKEN/sendMessage";

    private MockRestServiceServer server;
    private NewsSender sender;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        TelegramProperties props = new TelegramProperties("https://api.telegram.org", 5, 3, 5);
        sender = new NewsSender(new TelegramClient(builder, props), props);
    }

    @Test
    void sendsEscapedHtmlAndReturnsMessageId() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.chat_id").value("@chan"))
                .andExpect(jsonPath("$.parse_mode").value("HTML"))
                .andExpect(jsonPath("$.text").value("<b>A &amp; B</b>\n\n1 &lt; 2 &gt; 0"))
                .andRespond(withSuccess("{\"ok\":true,\"result\":{\"message_id\":42}}", MediaType.APPLICATION_JSON));

        SendResult r = sender.send("TOKEN", "@chan", "A & B", "1 < 2 > 0");

        assertTrue(r.ok());
        assertEquals(42L, r.messageId());
        server.verify();
    }

    @Test
    void retriesAfterRateLimit() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"ok\":false,\"error_code\":429,\"description\":\"Too Many Requests\","
                        + "\"parameters\":{\"retry_after\":0}}"));
        server.expect(requestTo(URL))
                .andRespond(withSuccess("{\"ok\":true,\"result\":{\"message_id\":7}}", MediaType.APPLICATION_JSON));

        SendResult r = sender.send("TOKEN", "-100", "t", "b");

        assertTrue(r.ok());
        assertEquals(7L, r.messageId());
        server.verify();
    }

    @Test
    void longRateLimitIsDeferredNotSlept() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"ok\":false,\"error_code\":429,\"description\":\"Too Many Requests\","
                        + "\"parameters\":{\"retry_after\":600}}"));

        SendResult r = sender.send("TOKEN", "-100", "t", "b");

        assertFalse(r.ok());
        assertTrue(r.retryable());
        assertEquals(600, r.retryAfterSeconds());
        server.verify();
    }

    @Test
    void forbiddenIsNotRetryable() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.FORBIDDEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"ok\":false,\"error_code\":403,\"description\":\"bot was kicked\"}"));

        SendResult r = sender.send("TOKEN", "-100", "t", "b");

        assertFalse(r.ok());
        assertFalse(r.retryable());
        assertNull(r.retryAfterSeconds());
        assertTrue(r.error().contains("bot was kicked"));
        server.verify();
    }
}
