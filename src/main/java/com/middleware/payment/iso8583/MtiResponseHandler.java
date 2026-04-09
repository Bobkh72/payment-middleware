package com.middleware.payment.iso8583;

public interface MtiResponseHandler {

    String requestMti();

    String responseMti();

    String messagePurpose();

    IsoMessage buildResponse(IsoMessage request);
}
