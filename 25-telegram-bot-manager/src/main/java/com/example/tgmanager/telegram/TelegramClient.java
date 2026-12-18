package com.example.tgmanager.telegram;

import java.util.Map;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.databind.JsonNode;

/** Thin Telegram Bot API client over RestClient. Returns the "result" node or throws TelegramApiException. */
@Component
public class TelegramClient {

    private final RestClient rest;

    public TelegramClient(RestClient.Builder builder, TelegramProperties props) {
        String base = props.apiBase().replaceAll("/+$", "");
        this.rest = builder.baseUrl(base).build();
    }

    public JsonNode call(String token, String method, Map<String, Object> params) {
        JsonNode body;
        try {
            body = rest.post()
                    .uri("/bot{token}/{method}", token, method)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(params)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        // Telegram puts the error details in the JSON body; parsed below
                    })
                    .body(JsonNode.class);
        } catch (RestClientException e) {
            String msg = String.valueOf(e.getMessage()).replace(token, "***");
            throw new TelegramApiException(0, msg, null);
        }
        if (body == null) {
            throw new TelegramApiException(0, "Empty response", null);
        }
        if (!body.path("ok").asBoolean(false)) {
            JsonNode ra = body.path("parameters").path("retry_after");
            throw new TelegramApiException(body.path("error_code").asInt(0),
                    body.path("description").asText("Unknown error"), ra.isNumber() ? ra.asInt() : null);
        }
        return body.path("result");
    }

    public JsonNode getMe(String token) {
        return call(token, "getMe", Map.of());
    }

    public JsonNode getChat(String token, String chatId) {
        return call(token, "getChat", Map.of("chat_id", chatId));
    }

    public JsonNode getChatMember(String token, String chatId, long userId) {
        return call(token, "getChatMember", Map.of("chat_id", chatId, "user_id", userId));
    }

    public long getChatMemberCount(String token, String chatId) {
        return call(token, "getChatMemberCount", Map.of("chat_id", chatId)).asLong();
    }
}
