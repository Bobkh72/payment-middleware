package com.middleware.payment.iso8583;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RetrievalReferenceGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("DDDHHmmssSSS");

    private final Clock clock;

    public RetrievalReferenceGenerator() {
        this(Clock.systemUTC());
    }

    public RetrievalReferenceGenerator(Clock clock) {
        this.clock = clock;
    }

    public String generate() {
        return FORMATTER.format(LocalDateTime.now(clock)).substring(0, 12);
    }
}
