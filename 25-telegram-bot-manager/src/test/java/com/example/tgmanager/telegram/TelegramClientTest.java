package com.example.tgmanager.telegram;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;

class TelegramClientTest {

    private static final String BASE = "https://api.telegram.org/botTOK/";

    private MockRestServiceServer server;
    private TelegramClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        // trailing slashes in apiBase must be trimmed
        client = new TelegramClient(builder, new TelegramProperties("https://api.telegram.org//", 5, 3, 5));
    }

    private void respondOk(String method, String json) {
        server.expect(requestTo(BASE + method)).andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }

    @Test
    void getMe() {
        respondOk("getMe", "{\"ok\":true,\"result\":{\"id\":5,\"username\":\"my_bot\"}}");
        JsonNode me = client.getMe("TOK");
        assertThat(me.path("id").asLong()).isEqualTo(5L);
        assertThat(me.path("username").asText()).isEqualTo("my_bot");
        server.verify();
    }

    @Test
    void getChat() {
        server.expect(requestTo(BASE + "getChat")).andExpect(jsonPath("$.chat_id").value("@c"))
                .andRespond(withSuccess("{\"ok\":true,\"result\":{\"id\":-100,\"title\":\"T\"}}",
                        MediaType.APPLICATION_JSON));
        assertThat(client.getChat("TOK", "@c").path("title").asText()).isEqualTo("T");
        server.verify();
    }

    @Test
    void getChatMember() {
        server.expect(requestTo(BASE + "getChatMember")).andExpect(jsonPath("$.user_id").value(7))
                .andRespond(withSuccess("{\"ok\":true,\"result\":{\"status\":\"administrator\"}}",
                        MediaType.APPLICATION_JSON));
        assertThat(client.getChatMember("TOK", "-100", 7L).path("status").asText()).isEqualTo("administrator");
        server.verify();
    }

    @Test
    void getChatMemberCount() {
        respondOk("getChatMemberCount", "{\"ok\":true,\"result\":1234}");
        assertThat(client.getChatMemberCount("TOK", "-100")).isEqualTo(1234L);
        server.verify();
    }

    @Test
    void sendMessageSuccess() {
        respondOk("sendMessage", "{\"ok\":true,\"result\":{\"message_id\":9}}");
        JsonNode r = client.call("TOK", "sendMessage", Map.of("chat_id", "1", "text", "hi"));
        assertThat(r.path("message_id").asLong()).isEqualTo(9L);
        server.verify();
    }

    @Test
    void errorJsonBecomesTelegramApiException() {
        server.expect(requestTo(BASE + "sendMessage")).andRespond(withStatus(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"ok\":false,\"error_code\":400,\"description\":\"chat not found\"}"));
        assertThatThrownBy(() -> client.call("TOK", "sendMessage", Map.of("chat_id", "1")))
                .isInstanceOfSatisfying(TelegramApiException.class, e -> {
                    assertThat(e.getCode()).isEqualTo(400);
                    assertThat(e.getRetryAfter()).isNull();
                    assertThat(e.getMessage()).contains("chat not found");
                });
    }

    @Test
    void errorJsonWithRetryAfter() {
        server.expect(requestTo(BASE + "sendMessage")).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"ok\":false,\"error_code\":429,\"description\":\"slow\",\"parameters\":{\"retry_after\":12}}"));
        assertThatThrownBy(() -> client.call("TOK", "sendMessage", Map.of()))
                .isInstanceOfSatisfying(TelegramApiException.class, e -> assertThat(e.getRetryAfter()).isEqualTo(12));
    }

    @Test
    void errorJsonWithoutFieldsUsesDefaults() {
        respondOk("getMe", "{\"ok\":false}");
        assertThatThrownBy(() -> client.getMe("TOK")).isInstanceOfSatisfying(TelegramApiException.class, e -> {
            assertThat(e.getCode()).isZero();
            assertThat(e.getMessage()).contains("Unknown error");
        });
    }

    @Test
    void emptyBodyIsError() {
        server.expect(requestTo(BASE + "getMe")).andRespond(withSuccess());
        assertThatThrownBy(() -> client.getMe("TOK")).isInstanceOfSatisfying(TelegramApiException.class,
                e -> assertThat(e.getCode()).isZero());
    }

    @Test
    void transportErrorDoesNotLeakToken() {
        server.expect(requestTo(BASE + "getMe")).andRespond(withException(new IOException("boom")));
        assertThatThrownBy(() -> client.getMe("TOK")).isInstanceOfSatisfying(TelegramApiException.class, e -> {
            assertThat(e.getCode()).isZero();
            assertThat(e.getMessage()).doesNotContain("TOK");
        });
    }
}
