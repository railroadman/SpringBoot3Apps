package com.example.tgmanager.telegram;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;

/** Sends one message to one chat with HTML escaping and 429 retry_after handling. DB-free. */
@Component
public class NewsSender {

    public record SendResult(boolean ok, Long messageId, String error, boolean retryable, Integer retryAfterSeconds) {
        static SendResult success(long id) {
            return new SendResult(true, id, null, false, null);
        }

        static SendResult failed(String error, boolean retryable, Integer retryAfter) {
            return new SendResult(false, null, error, retryable, retryAfter);
        }
    }

    private final TelegramClient client;
    private final TelegramProperties props;

    public NewsSender(TelegramClient client, TelegramProperties props) {
        this.client = client;
        this.props = props;
    }

    public SendResult send(String token, String chatId, String title, String body) {
        String text = "<b>" + escape(title) + "</b>\n\n" + escape(body);
        int retries = 0;
        while (true) {
            try {
                JsonNode r = client.call(token, "sendMessage",
                        Map.of("chat_id", chatId, "text", text, "parse_mode", "HTML"));
                return SendResult.success(r.path("message_id").asLong());
            } catch (TelegramApiException e) {
                Integer wait = e.getRetryAfter();
                if (e.getCode() == 429 && wait != null) {
                    if (wait <= props.maxRateLimitWaitSeconds() && retries++ < props.inlineRetries()) {
                        try {
                            Thread.sleep(wait * 1000L);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            return SendResult.failed("Interrupted while waiting for rate limit", true, wait);
                        }
                        continue;
                    }
                    return SendResult.failed(e.getMessage(), true, wait);
                }
                boolean retryable = e.getCode() == 0 || e.getCode() == 429 || e.getCode() >= 500;
                return SendResult.failed(e.getMessage(), retryable, null);
            }
        }
    }

    static String escape(String s) {
        // Telegram HTML mode needs only &, <, > escaped
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
