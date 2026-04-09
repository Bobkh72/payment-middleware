package com.middleware.payment.logging;

import com.middleware.payment.iso8583.IsoMessage;

public final class TransactionLogContext {

    private final String traceId;
    private final String clientIp;
    private final long startedAtNanos;
    private String requestMti;
    private String responseMti;
    private String stan;
    private String rrn;
    private String terminalId;
    private String responseCode;
    private byte[] requestFrame;
    private byte[] responseFrame;
    private IsoMessage requestMessage;
    private IsoMessage responseMessage;

    TransactionLogContext(String traceId, String clientIp, long startedAtNanos) {
        this.traceId = traceId;
        this.clientIp = clientIp;
        this.startedAtNanos = startedAtNanos;
    }

    public String traceId() {
        return traceId;
    }

    public String clientIp() {
        return clientIp;
    }

    public long durationMs() {
        return (System.nanoTime() - startedAtNanos) / 1_000_000;
    }

    public String requestMti() {
        return requestMti;
    }

    public String responseMti() {
        return responseMti;
    }

    public String stan() {
        return stan;
    }

    public String rrn() {
        return rrn;
    }

    public String terminalId() {
        return terminalId;
    }

    public String responseCode() {
        return responseCode;
    }

    public byte[] requestFrame() {
        return requestFrame == null ? null : requestFrame.clone();
    }

    public byte[] responseFrame() {
        return responseFrame == null ? null : responseFrame.clone();
    }

    public IsoMessage requestMessage() {
        return requestMessage;
    }

    public IsoMessage responseMessage() {
        return responseMessage;
    }

    public void applyRequest(IsoMessage request) {
        requestMessage = request;
        requestMti = request.mti();
        stan = request.getFieldValue(11);
        rrn = request.getFieldValue(37);
        terminalId = request.getFieldValue(41);
    }

    public void applyResponse(IsoMessage response) {
        responseMessage = response;
        responseMti = response.mti();
        if (response.getFieldValue(37) != null) {
            rrn = response.getFieldValue(37);
        }
        if (response.getFieldValue(41) != null) {
            terminalId = response.getFieldValue(41);
        }
        responseCode = response.getFieldValue(39);
    }

    public void requestFrame(byte[] frame) {
        requestFrame = frame == null ? null : frame.clone();
    }

    public void responseFrame(byte[] frame) {
        responseFrame = frame == null ? null : frame.clone();
    }
}
