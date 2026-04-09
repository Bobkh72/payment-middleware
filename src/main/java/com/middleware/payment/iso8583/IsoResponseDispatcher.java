package com.middleware.payment.iso8583;

import static com.middleware.payment.iso8583.ConfigurableMtiResponseHandler.ResponseFieldRule.Strategy.APPROVED_RESPONSE_CODE;
import static com.middleware.payment.iso8583.ConfigurableMtiResponseHandler.ResponseFieldRule.Strategy.ECHO_IF_PRESENT;
import static com.middleware.payment.iso8583.ConfigurableMtiResponseHandler.ResponseFieldRule.Strategy.ECHO_OR_CURRENT_DATE;
import static com.middleware.payment.iso8583.ConfigurableMtiResponseHandler.ResponseFieldRule.Strategy.ECHO_OR_CURRENT_TIME;
import static com.middleware.payment.iso8583.ConfigurableMtiResponseHandler.ResponseFieldRule.Strategy.ECHO_OR_GENERATE_RRN;
import static com.middleware.payment.iso8583.ConfigurableMtiResponseHandler.ResponseFieldRule.Strategy.GENERATED_AUTH_CODE;

import com.middleware.payment.iso8583.ConfigurableMtiResponseHandler.ResponseFieldRule;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class IsoResponseDispatcher {

    private final Map<String, MtiResponseHandler> handlers;
    private final IsoResponseBuilder isoResponseBuilder;

    public IsoResponseDispatcher(
            IsoFieldDefinitionRegistry registry,
            FieldValueWriter fieldValueWriter,
            ResponseCodeService responseCodeService,
            AuthCodeGenerator authCodeGenerator,
            RetrievalReferenceGenerator retrievalReferenceGenerator
    ) {
        this(
                new IsoResponseBuilder(registry, fieldValueWriter),
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                Clock.systemUTC()
        );
    }

    IsoResponseDispatcher(
            IsoResponseBuilder isoResponseBuilder,
            ResponseCodeService responseCodeService,
            AuthCodeGenerator authCodeGenerator,
            RetrievalReferenceGenerator retrievalReferenceGenerator,
            Clock clock
    ) {
        this.isoResponseBuilder = isoResponseBuilder;
        this.handlers = buildHandlers(
                isoResponseBuilder,
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                clock
        );
    }

    public boolean supports(String requestMti) {
        return handlers.containsKey(requestMti);
    }

    public String responseMtiFor(String requestMti) {
        MtiResponseHandler handler = handlers.get(requestMti);
        if (handler == null) {
            throw new IllegalArgumentException("Unsupported request MTI " + requestMti);
        }
        return handler.responseMti();
    }

    public IsoMessage buildResponse(IsoMessage request) {
        MtiResponseHandler handler = handlers.get(request.mti());
        if (handler == null) {
            throw new IllegalArgumentException("Unsupported request MTI " + request.mti());
        }
        return handler.buildResponse(request);
    }

    public byte[] encodeApplicationData(IsoMessage message) {
        return isoResponseBuilder.encodeApplicationData(message);
    }

    public byte[] buildTcpResponseFrame(IsoMessage response, byte[] requestTpdu) {
        return isoResponseBuilder.buildTcpResponseFrame(response, requestTpdu);
    }

    private Map<String, MtiResponseHandler> buildHandlers(
            IsoResponseBuilder responseBuilder,
            ResponseCodeService responseCodeService,
            AuthCodeGenerator authCodeGenerator,
            RetrievalReferenceGenerator retrievalReferenceGenerator,
            Clock clock
    ) {
        Map<String, MtiResponseHandler> mapping = new LinkedHashMap<>();

        mapping.put("0100", new ConfigurableMtiResponseHandler(
                "0100",
                "0110",
                "Authorization response",
                List.of(
                        rule(3, ECHO_IF_PRESENT),
                        rule(11, ECHO_IF_PRESENT),
                        rule(12, ECHO_OR_CURRENT_TIME),
                        rule(13, ECHO_OR_CURRENT_DATE),
                        rule(24, ECHO_IF_PRESENT),
                        rule(37, ECHO_OR_GENERATE_RRN),
                        rule(38, GENERATED_AUTH_CODE),
                        rule(39, APPROVED_RESPONSE_CODE),
                        rule(41, ECHO_IF_PRESENT),
                        rule(62, ECHO_IF_PRESENT)
                ),
                responseBuilder,
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                clock
        ));
        mapping.put("0200", new ConfigurableMtiResponseHandler(
                "0200",
                "0210",
                "Financial transaction response",
                List.of(
                        rule(3, ECHO_IF_PRESENT),
                        rule(11, ECHO_IF_PRESENT),
                        rule(12, ECHO_OR_CURRENT_TIME),
                        rule(13, ECHO_OR_CURRENT_DATE),
                        rule(24, ECHO_IF_PRESENT),
                        rule(37, ECHO_OR_GENERATE_RRN),
                        rule(38, GENERATED_AUTH_CODE),
                        rule(39, APPROVED_RESPONSE_CODE),
                        rule(41, ECHO_IF_PRESENT),
                        rule(62, ECHO_IF_PRESENT)
                ),
                responseBuilder,
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                clock
        ));
        mapping.put("0220", new ConfigurableMtiResponseHandler(
                "0220",
                "0230",
                "Financial advice response",
                List.of(
                        rule(3, ECHO_IF_PRESENT),
                        rule(11, ECHO_IF_PRESENT),
                        rule(12, ECHO_OR_CURRENT_TIME),
                        rule(13, ECHO_OR_CURRENT_DATE),
                        rule(37, ECHO_OR_GENERATE_RRN),
                        rule(38, GENERATED_AUTH_CODE),
                        rule(39, APPROVED_RESPONSE_CODE),
                        rule(41, ECHO_IF_PRESENT),
                        rule(62, ECHO_IF_PRESENT)
                ),
                responseBuilder,
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                clock
        ));
        mapping.put("0320", new ConfigurableMtiResponseHandler(
                "0320",
                "0330",
                "Batch upload response",
                List.of(
                        rule(3, ECHO_IF_PRESENT),
                        rule(11, ECHO_IF_PRESENT),
                        rule(12, ECHO_OR_CURRENT_TIME),
                        rule(13, ECHO_OR_CURRENT_DATE),
                        rule(37, ECHO_OR_GENERATE_RRN),
                        rule(38, GENERATED_AUTH_CODE),
                        rule(39, APPROVED_RESPONSE_CODE),
                        rule(41, ECHO_IF_PRESENT),
                        rule(62, ECHO_IF_PRESENT)
                ),
                responseBuilder,
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                clock
        ));
        mapping.put("0400", new ConfigurableMtiResponseHandler(
                "0400",
                "0410",
                "Reversal response",
                List.of(
                        rule(3, ECHO_IF_PRESENT),
                        rule(11, ECHO_IF_PRESENT),
                        rule(12, ECHO_OR_CURRENT_TIME),
                        rule(13, ECHO_OR_CURRENT_DATE),
                        rule(24, ECHO_IF_PRESENT),
                        rule(37, ECHO_OR_GENERATE_RRN),
                        rule(38, GENERATED_AUTH_CODE),
                        rule(39, APPROVED_RESPONSE_CODE),
                        rule(41, ECHO_IF_PRESENT),
                        rule(62, ECHO_IF_PRESENT)
                ),
                responseBuilder,
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                clock
        ));
        mapping.put("0500", new ConfigurableMtiResponseHandler(
                "0500",
                "0510",
                "Reconciliation response",
                List.of(
                        rule(3, ECHO_IF_PRESENT),
                        rule(11, ECHO_IF_PRESENT),
                        rule(12, ECHO_OR_CURRENT_TIME),
                        rule(13, ECHO_OR_CURRENT_DATE),
                        rule(24, ECHO_IF_PRESENT),
                        rule(37, ECHO_OR_GENERATE_RRN),
                        rule(38, GENERATED_AUTH_CODE),
                        rule(39, APPROVED_RESPONSE_CODE),
                        rule(41, ECHO_IF_PRESENT)
                ),
                responseBuilder,
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                clock
        ));
        mapping.put("0800", new ConfigurableMtiResponseHandler(
                "0800",
                "0810",
                "Network management response",
                List.of(
                        rule(3, ECHO_IF_PRESENT),
                        rule(12, ECHO_OR_CURRENT_TIME),
                        rule(13, ECHO_OR_CURRENT_DATE),
                        rule(24, ECHO_IF_PRESENT),
                        rule(41, ECHO_IF_PRESENT)
                ),
                responseBuilder,
                responseCodeService,
                authCodeGenerator,
                retrievalReferenceGenerator,
                clock
        ));

        return Map.copyOf(mapping);
    }

    private static ResponseFieldRule rule(int fieldNumber, ResponseFieldRule.Strategy strategy) {
        return new ResponseFieldRule(fieldNumber, strategy);
    }
}
