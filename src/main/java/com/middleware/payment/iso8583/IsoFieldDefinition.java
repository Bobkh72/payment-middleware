package com.middleware.payment.iso8583;

public record IsoFieldDefinition(
        int fieldNumber,
        String description,
        LengthType lengthType,
        int maxLength,
        DataFormat dataFormat,
        LengthUnit lengthUnit,
        boolean supported
) {

    public enum LengthType {
        FIXED,
        LLVAR,
        LLLVAR
    }

    public enum DataFormat {
        NUMERIC,
        ALPHANUMERIC,
        ALPHANUMERIC_SPECIAL,
        TRACK2,
        BINARY
    }

    public enum LengthUnit {
        DIGITS,
        BYTES,
        BITS
    }

    public boolean isVariableLength() {
        return lengthType != LengthType.FIXED;
    }

    public int encodedLengthInBytes(int logicalLength) {
        return switch (lengthUnit) {
            case DIGITS -> (logicalLength + 1) / 2;
            case BYTES -> logicalLength;
            case BITS -> {
                if (logicalLength % 8 != 0) {
                    throw new IllegalArgumentException(
                            "Bit length for field " + fieldNumber + " must be divisible by 8"
                    );
                }
                yield logicalLength / 8;
            }
        };
    }

    public int fixedEncodedLengthInBytes() {
        if (isVariableLength()) {
            throw new IllegalStateException("Field " + fieldNumber + " is variable length");
        }
        return encodedLengthInBytes(maxLength);
    }
}
