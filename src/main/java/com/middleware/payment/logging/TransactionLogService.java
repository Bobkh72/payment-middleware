package com.middleware.payment.logging;

import com.middleware.payment.iso8583.FieldValueWriter;
import com.middleware.payment.iso8583.IsoFieldDefinitionRegistry;
import com.middleware.payment.iso8583.IsoMessage;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TransactionLogService {

    private static final Logger transactionLog = LoggerFactory.getLogger("com.middleware.payment.transaction.summary");

    private final TransactionLogFormatter formatter;

    public TransactionLogService(IsoFieldDefinitionRegistry registry, FieldValueWriter fieldValueWriter) {
        this.formatter = new TransactionLogFormatter(registry, fieldValueWriter);
    }

    public TransactionLogContext start(String clientIp) {
        String traceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        return new TransactionLogContext(traceId, clientIp, System.nanoTime());
    }

    public void inboundRequestReceived(TransactionLogContext context, byte[] requestFrame) {
        context.requestFrame(requestFrame);
    }

    public void requestParsed(TransactionLogContext context, IsoMessage request) {
        context.applyRequest(request);
    }

    public void responseBuilt(TransactionLogContext context, IsoMessage response) {
        context.applyResponse(response);
    }

    public void responseSent(TransactionLogContext context, byte[] responsePayload) {
        context.responseFrame(responsePayload);
        transactionLog.info(formatter.format(context));
    }

    public void completed(TransactionLogContext context) {
    }

    public void failed(TransactionLogContext context, String reason) {
        transactionLog.info(
                "FAILED traceId={} clientIp={} requestMti={} responseMti={} stan={} rrn={} terminalId={} responseCode={} durationMs={} reason={}",
                context.traceId(),
                safe(context.clientIp()),
                safe(context.requestMti()),
                safe(context.responseMti()),
                safe(context.stan()),
                safe(context.rrn()),
                safe(context.terminalId()),
                safe(context.responseCode()),
                context.durationMs(),
                reason
        );
    }

    private static String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
