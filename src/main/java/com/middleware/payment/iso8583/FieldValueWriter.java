package com.middleware.payment.iso8583;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class FieldValueWriter {

    public byte[] write(String value, IsoFieldDefinition definition) {
        validateLength(value, definition);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (definition.isVariableLength()) {
            output.writeBytes(encodeLengthHeader(value.length(), definition.lengthType()));
        }
        output.writeBytes(encodeValueBytes(value, definition));
        return output.toByteArray();
    }

    public byte[] encodeValueBytes(String value, IsoFieldDefinition definition) {
        validateLength(value, definition);
        return encodeValue(value, definition);
    }

    private void validateLength(String value, IsoFieldDefinition definition) {
        int logicalLength = value.length();
        if (logicalLength > definition.maxLength()) {
            throw new IllegalArgumentException(
                    "Field " + definition.fieldNumber() + " value exceeds max length " + definition.maxLength()
            );
        }
        if (!definition.isVariableLength() && logicalLength != definition.maxLength()) {
            throw new IllegalArgumentException(
                    "Field " + definition.fieldNumber() + " requires exact length " + definition.maxLength()
            );
        }
    }

    private byte[] encodeLengthHeader(int logicalLength, IsoFieldDefinition.LengthType lengthType) {
        return switch (lengthType) {
            case LLVAR -> packDigits(String.format("%02d", logicalLength));
            case LLLVAR -> packDigits(String.format("%04d", logicalLength));
            case FIXED -> throw new IllegalArgumentException("Fixed field does not use a length header");
        };
    }

    private byte[] encodeValue(String value, IsoFieldDefinition definition) {
        return switch (definition.dataFormat()) {
            case NUMERIC -> packDigits(leftPadNumeric(value, definition.maxLength(), definition.isVariableLength()));
            case TRACK2 -> packDigits(rightPadTrack2(value));
            case ALPHANUMERIC, ALPHANUMERIC_SPECIAL -> value.getBytes(StandardCharsets.US_ASCII);
            case BINARY -> hexToBytes(value);
        };
    }

    private String leftPadNumeric(String value, int maxLength, boolean variableLength) {
        if (variableLength || value.length() % 2 == 0) {
            return value;
        }
        return "0" + value;
    }

    private String rightPadTrack2(String value) {
        return value.length() % 2 == 0 ? value : value + "F";
    }

    private byte[] packDigits(String digits) {
        if (digits.length() % 2 != 0) {
            throw new IllegalArgumentException("Packed digits require an even number of nibbles");
        }

        byte[] bytes = new byte[digits.length() / 2];
        for (int index = 0; index < bytes.length; index++) {
            int high = Character.digit(digits.charAt(index * 2), 16);
            int low = Character.digit(digits.charAt(index * 2 + 1), 16);
            if (high < 0 || low < 0) {
                throw new IllegalArgumentException("Invalid packed digit content: " + digits);
            }
            bytes[index] = (byte) ((high << 4) | low);
        }
        return bytes;
    }

    private byte[] hexToBytes(String hex) {
        if (hex.length() % 2 != 0) {
            throw new IllegalArgumentException("Binary field hex content must have even length");
        }

        byte[] bytes = new byte[hex.length() / 2];
        for (int index = 0; index < bytes.length; index++) {
            bytes[index] = (byte) Integer.parseInt(hex.substring(index * 2, index * 2 + 2), 16);
        }
        return bytes;
    }
}
