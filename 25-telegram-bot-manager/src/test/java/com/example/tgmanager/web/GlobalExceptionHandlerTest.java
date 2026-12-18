package com.example.tgmanager.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.example.tgmanager.service.ApiException;
import com.example.tgmanager.telegram.TelegramApiException;

class GlobalExceptionHandlerTest {

    GlobalExceptionHandler h = new GlobalExceptionHandler();

    @Test
    void apiException() {
        var r = h.api(new ApiException(HttpStatus.CONFLICT, "dup"));
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(r.getBody()).containsEntry("status", 409).containsEntry("error", "dup").containsKey("timestamp");
    }

    @Test
    void telegramClientErrorsMapTo422() {
        for (int code : new int[] { 400, 401, 403, 404 }) {
            assertThat(h.telegram(new TelegramApiException(code, "x", null)).getStatusCode())
                    .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }

    @Test
    void telegramOtherErrorsMapTo502() {
        for (int code : new int[] { 0, 429, 500 }) {
            assertThat(h.telegram(new TelegramApiException(code, "x", null)).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_GATEWAY);
        }
    }
}
