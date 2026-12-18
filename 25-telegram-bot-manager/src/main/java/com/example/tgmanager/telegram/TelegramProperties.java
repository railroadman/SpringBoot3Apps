package com.example.tgmanager.telegram;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("telegram")
public record TelegramProperties(
        @DefaultValue("https://api.telegram.org") String apiBase,
        @DefaultValue("30") int maxRateLimitWaitSeconds,
        @DefaultValue("3") int inlineRetries,
        @DefaultValue("5") int maxDeliveryAttempts) {
}
