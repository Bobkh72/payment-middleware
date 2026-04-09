package com.middleware.payment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "middleware.tcp")
public record TcpServerProperties(
        int port,
        int bufferSize
) {
}
