package com.middleware.payment.iso8583;

import java.util.concurrent.ThreadLocalRandom;

public class AuthCodeGenerator {

    public String generate() {
        int value = ThreadLocalRandom.current().nextInt(0, 1_000_000);
        return String.format("%06d", value);
    }
}
