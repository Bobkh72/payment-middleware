package com.middleware.payment.iso8583;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.middleware.payment.iso8583.IsoFieldDefinition.DataFormat;
import com.middleware.payment.iso8583.IsoFieldDefinition.LengthType;
import com.middleware.payment.iso8583.IsoFieldDefinition.LengthUnit;
import org.junit.jupiter.api.Test;

class FieldValueReaderTests {

    private final FieldValueReader reader = new FieldValueReader();

    @Test
    void readsFixedPackedNumericField() {
        IsoFieldDefinition definition = new IsoFieldDefinition(
                4,
                "Amount, Transaction",
                LengthType.FIXED,
                12,
                DataFormat.NUMERIC,
                LengthUnit.DIGITS,
                true
        );

        FieldValueReader.ReadResult result = reader.read(hexToBytes("000000001234"), 0, definition);

        assertEquals("000000001234", result.value());
        assertEquals(6, result.bytesConsumed());
    }

    @Test
    void readsLlvarPackedNumericField() {
        IsoFieldDefinition definition = new IsoFieldDefinition(
                2,
                "Primary Account Number",
                LengthType.LLVAR,
                19,
                DataFormat.NUMERIC,
                LengthUnit.DIGITS,
                true
        );

        FieldValueReader.ReadResult result = reader.read(hexToBytes("161234567890123456"), 0, definition);

        assertEquals("1234567890123456", result.value());
        assertEquals(9, result.bytesConsumed());
    }

    @Test
    void readsLllvarAsciiField() {
        IsoFieldDefinition definition = new IsoFieldDefinition(
                62,
                "Invoice/ECR Reference",
                LengthType.LLLVAR,
                999,
                DataFormat.ALPHANUMERIC_SPECIAL,
                LengthUnit.BYTES,
                true
        );

        FieldValueReader.ReadResult result = reader.read(hexToBytes("0006313030303131"), 0, definition);

        assertEquals("100011", result.value());
        assertEquals(8, result.bytesConsumed());
    }

    private byte[] hexToBytes(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int index = 0; index < bytes.length; index++) {
            bytes[index] = (byte) Integer.parseInt(hex.substring(index * 2, index * 2 + 2), 16);
        }
        return bytes;
    }
}
