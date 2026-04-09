package com.middleware.payment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "middleware.logging.transactions")
public record TransactionLoggingProperties(
        String fileName,
        boolean rawIsoEnabled
) {
}
