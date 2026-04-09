package com.middleware.payment.logging;

import com.middleware.payment.iso8583.FieldValueWriter;
import com.middleware.payment.iso8583.IsoFieldDefinition;
import com.middleware.payment.iso8583.IsoFieldDefinitionRegistry;
import com.middleware.payment.iso8583.IsoMessage;
import com.middleware.payment.util.HexUtil;
import java.util.Arrays;
import java.util.stream.Collectors;

public class TransactionLogFormatter {

    private static final String REQUEST_SEPARATOR = "<-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------";
    private static final String RESPONSE_HEADER = "Online >----------------------------------------------------------------------------------------------------------------------------";
    private static final String RESPONSE_SEPARATOR = "<-----------------------------------------------------------------------------------------------------------------------------------";

    private final IsoFieldDefinitionRegistry registry;
    private final FieldValueWriter fieldValueWriter;

    public TransactionLogFormatter(IsoFieldDefinitionRegistry registry, FieldValueWriter fieldValueWriter) {
        this.registry = registry;
        this.fieldValueWriter = fieldValueWriter;
    }

    public String format(TransactionLogContext context) {
        if (context.requestFrame() == null || context.responseFrame() == null
                || context.requestMessage() == null || context.responseMessage() == null) {
            throw new IllegalArgumentException("Transaction context is incomplete for formatted transaction logging");
        }

        StringBuilder builder = new StringBuilder();
        appendMessageBlock(builder, context.requestFrame(), context.requestMessage(), "POS");
        builder.append(System.lineSeparator());
        builder.append(REQUEST_SEPARATOR).append(System.lineSeparator());
        builder.append(RESPONSE_HEADER).append(System.lineSeparator());
        appendMessageBlock(builder, context.responseFrame(), context.responseMessage(), "Online");
        builder.append(System.lineSeparator());
        builder.append(RESPONSE_SEPARATOR);
        return builder.toString();
    }

    private void appendMessageBlock(StringBuilder builder, byte[] frame, IsoMessage message, String prefix) {
        builder.append(HexUtil.toHex(frame)).append(System.lineSeparator());
        builder.append("Len:").append(HexUtil.toHex(Arrays.copyOfRange(frame, 0, 2))).append(System.lineSeparator());
        builder.append("TPDU:").append(HexUtil.toHex(Arrays.copyOfRange(frame, 2, 7))).append(System.lineSeparator());
        builder.append("MTI:").append(message.mti()).append(System.lineSeparator());
        builder.append("BITMAP:")
                .append(HexUtil.toHex(message.primaryBitmap()))
                .append(" (")
                .append(message.presentFields().stream().map(String::valueOf).collect(Collectors.joining(" ")))
                .append(" )")
                .append(System.lineSeparator());

        for (int fieldNumber : message.presentFields()) {
            builder.append(prefix)
                    .append(" DE:")
                    .append(String.format("%02d", fieldNumber))
                    .append(" L:")
                    .append(String.format("%02d", encodedHexLength(fieldNumber, message)))
                    .append(" V:")
                    .append(formatFieldValue(fieldNumber, message))
                    .append(System.lineSeparator());
        }
    }

    private int encodedHexLength(int fieldNumber, IsoMessage message) {
        IsoFieldDefinition definition = registry.getRequired(fieldNumber);
        byte[] encodedValue = fieldValueWriter.encodeValueBytes(message.getFieldValue(fieldNumber), definition);
        return encodedValue.length * 2;
    }

    private String formatFieldValue(int fieldNumber, IsoMessage message) {
        IsoFieldDefinition definition = registry.getRequired(fieldNumber);
        String value = message.getFieldValue(fieldNumber);
        byte[] encodedValue = fieldValueWriter.encodeValueBytes(value, definition);

        return switch (definition.dataFormat()) {
            case ALPHANUMERIC, ALPHANUMERIC_SPECIAL -> HexUtil.toHex(encodedValue) + "[" + sanitizeValue(fieldNumber, value) + "]";
            case NUMERIC, TRACK2 -> sanitizeValue(fieldNumber, value);
            case BINARY -> sanitizeValue(fieldNumber, HexUtil.toHex(encodedValue));
        };
    }

    private String sanitizeValue(int fieldNumber, String value) {
        return switch (fieldNumber) {
            case 2 -> IsoMessageLogSanitizer.maskPanValue(value);
            case 35 -> IsoMessageLogSanitizer.maskTrack2Value(value);
            case 45 -> "<redacted:track1>";
            case 52 -> "<redacted:pin-block>";
            default -> value;
        };
    }
}
