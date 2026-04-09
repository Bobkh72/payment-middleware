package com.middleware.payment.iso8583;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class FieldValueReader {

    public ReadResult read(byte[] payload, int offset, IsoFieldDefinition definition) {
        int logicalLength = definition.isVariableLength()
                ? readVariableLength(payload, offset, definition.lengthType())
                : definition.maxLength();

        if (logicalLength > definition.maxLength()) {
            throw new IllegalArgumentException(
                    "Field " + definition.fieldNumber() + " length " + logicalLength
                            + " exceeds max length " + definition.maxLength()
            );
        }

        int headerLength = switch (definition.lengthType()) {
            case FIXED -> 0;
            case LLVAR -> 1;
            case LLLVAR -> 2;
        };
        int valueOffset = offset + headerLength;
        int encodedLength = definition.encodedLengthInBytes(logicalLength);

        if (valueOffset + encodedLength > payload.length) {
            throw new IllegalArgumentException(
                    "Field " + definition.fieldNumber() + " exceeds available payload bytes"
            );
        }

        byte[] valueBytes = Arrays.copyOfRange(payload, valueOffset, valueOffset + encodedLength);
        String decodedValue = decodeValue(valueBytes, logicalLength, definition);
        return new ReadResult(decodedValue, headerLength + encodedLength);
    }

    private int readVariableLength(byte[] payload, int offset, IsoFieldDefinition.LengthType lengthType) {
        return switch (lengthType) {
            case LLVAR -> Integer.parseInt(decodePackedDigits(payload, offset, 1, 2));
            case LLLVAR -> Integer.parseInt(decodePackedDigits(payload, offset, 2, 4));
            case FIXED -> throw new IllegalArgumentException("Fixed length field has no length header");
        };
    }

    private String decodeValue(byte[] valueBytes, int logicalLength, IsoFieldDefinition definition) {
        return switch (definition.dataFormat()) {
            case NUMERIC -> decodeNumeric(valueBytes, logicalLength, definition.isVariableLength());
            case TRACK2 -> decodeTrack2(valueBytes, logicalLength);
            case ALPHANUMERIC, ALPHANUMERIC_SPECIAL -> new String(valueBytes, StandardCharsets.US_ASCII);
            case BINARY -> toHex(valueBytes);
        };
    }

    private String decodeNumeric(byte[] valueBytes, int logicalLength, boolean variableLength) {
        String digits = toHex(valueBytes);
        if (variableLength) {
            return digits.substring(0, logicalLength);
        }
        return digits.substring(digits.length() - logicalLength);
    }

    private String decodeTrack2(byte[] valueBytes, int logicalLength) {
        return toHex(valueBytes).substring(0, logicalLength);
    }

    private String decodePackedDigits(byte[] payload, int offset, int bytesToRead, int totalDigits) {
        if (offset + bytesToRead > payload.length) {
            throw new IllegalArgumentException("Not enough data for packed length header");
        }
        return toHex(Arrays.copyOfRange(payload, offset, offset + bytesToRead))
                .substring(totalDigits == 2 ? 0 : 1);
    }

    private String toHex(byte[] valueBytes) {
        char[] chars = new char[valueBytes.length * 2];
        final char[] alphabet = "0123456789ABCDEF".toCharArray();
        for (int index = 0; index < valueBytes.length; index++) {
            int value = valueBytes[index] & 0xFF;
            chars[index * 2] = alphabet[value >>> 4];
            chars[index * 2 + 1] = alphabet[value & 0x0F];
        }
        return new String(chars);
    }

    public record ReadResult(String value, int bytesConsumed) {
    }
}
