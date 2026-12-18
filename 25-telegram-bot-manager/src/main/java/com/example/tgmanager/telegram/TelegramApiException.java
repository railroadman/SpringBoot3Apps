package com.example.tgmanager.telegram;

public class TelegramApiException extends RuntimeException {

    private final int code;
    private final Integer retryAfter;

    public TelegramApiException(int code, String description, Integer retryAfter) {
        super("Telegram error " + code + ": " + description);
        this.code = code;
        this.retryAfter = retryAfter;
    }

    /** Telegram error_code, or 0 for transport/parse errors. */
    public int getCode() {
        return code;
    }

    /** Seconds from parameters.retry_after on HTTP 429, else null. */
    public Integer getRetryAfter() {
        return retryAfter;
    }
}
