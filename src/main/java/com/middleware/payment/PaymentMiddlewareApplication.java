package com.middleware.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PaymentMiddlewareApplication {

    private static final Logger log = LoggerFactory.getLogger(PaymentMiddlewareApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(PaymentMiddlewareApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("Payment middleware application started successfully");
    }
}
