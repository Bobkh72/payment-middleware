package com.middleware.payment.iso8583;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigurableMtiResponseHandler implements MtiResponseHandler {

    private static final DateTimeFormatter LOCAL_TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmmss");
    private static final DateTimeFormatter LOCAL_DATE_FORMATTER = DateTimeFormatter.ofPattern("MMdd");

    private final String requestMti;
    private final String responseMti;
    private final String purpose;
    private final List<ResponseFieldRule> rules;
    private final IsoResponseBuilder isoResponseBuilder;
    private final ResponseCodeService responseCodeService;
    private final AuthCodeGenerator authCodeGenerator;
    private final RetrievalReferenceGenerator retrievalReferenceGenerator;
    private final Clock clock;

    public ConfigurableMtiResponseHandler(
            String requestMti,
            String responseMti,
            String purpose,
            List<ResponseFieldRule> rules,
            IsoResponseBuilder isoResponseBuilder,
            ResponseCodeService responseCodeService,
            AuthCodeGenerator authCodeGenerator,
            RetrievalReferenceGenerator retrievalReferenceGenerator,
            Clock clock
    ) {
        this.requestMti = requestMti;
        this.responseMti = responseMti;
        this.purpose = purpose;
        this.rules = List.copyOf(rules);
        this.isoResponseBuilder = isoResponseBuilder;
        this.responseCodeService = responseCodeService;
        this.authCodeGenerator = authCodeGenerator;
        this.retrievalReferenceGenerator = retrievalReferenceGenerator;
        this.clock = clock;
    }

    @Override
    public String requestMti() {
        return requestMti;
    }

    @Override
    public String responseMti() {
        return responseMti;
    }

    @Override
    public String messagePurpose() {
        return purpose;
    }

    @Override
    public IsoMessage buildResponse(IsoMessage request) {
        Map<Integer, String> fields = new LinkedHashMap<>();
        for (ResponseFieldRule rule : rules) {
            applyRule(rule, request, fields);
        }
        return isoResponseBuilder.createMessage(responseMti, fields);
    }

    private void applyRule(ResponseFieldRule rule, IsoMessage request, Map<Integer, String> fields) {
        switch (rule.strategy()) {
            case ECHO_REQUIRED -> fields.put(rule.fieldNumber(), isoResponseBuilder.requireField(request, rule.fieldNumber()));
            case ECHO_IF_PRESENT -> isoResponseBuilder.copyIfPresent(request, fields, rule.fieldNumber());
            case ECHO_OR_GENERATE_RRN -> fields.put(
                    rule.fieldNumber(),
                    request.hasField(rule.fieldNumber())
                            ? request.getFieldValue(rule.fieldNumber())
                            : retrievalReferenceGenerator.generate()
            );
            case ECHO_OR_CURRENT_TIME -> fields.put(
                    rule.fieldNumber(),
                    request.hasField(rule.fieldNumber())
                            ? request.getFieldValue(rule.fieldNumber())
                            : LOCAL_TIME_FORMATTER.format(LocalDateTime.now(clock))
            );
            case ECHO_OR_CURRENT_DATE -> fields.put(
                    rule.fieldNumber(),
                    request.hasField(rule.fieldNumber())
                            ? request.getFieldValue(rule.fieldNumber())
                            : LOCAL_DATE_FORMATTER.format(LocalDateTime.now(clock))
            );
            case GENERATED_RRN -> fields.put(rule.fieldNumber(), retrievalReferenceGenerator.generate());
            case GENERATED_AUTH_CODE -> fields.put(rule.fieldNumber(), authCodeGenerator.generate());
            case APPROVED_RESPONSE_CODE -> fields.put(rule.fieldNumber(), responseCodeService.approvedResponseCode());
        }
    }

    public record ResponseFieldRule(int fieldNumber, Strategy strategy) {

        public enum Strategy {
            ECHO_REQUIRED,
            ECHO_IF_PRESENT,
            ECHO_OR_GENERATE_RRN,
            ECHO_OR_CURRENT_TIME,
            ECHO_OR_CURRENT_DATE,
            GENERATED_RRN,
            GENERATED_AUTH_CODE,
            APPROVED_RESPONSE_CODE
        }
    }
}
