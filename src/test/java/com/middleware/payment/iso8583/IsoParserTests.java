package com.middleware.payment.iso8583;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IsoParserTests {

    private final IsoParser parser = new IsoParser(
            IsoFieldDefinitionRegistry.posLineDefaults(),
            new BitmapParser(),
            new FieldValueReader()
    );

    @Test
    void parsesSyntheticPosLine0200Message() {
        String applicationDataHex =
                "0200" +
                "3038050000C00004" +
                "000000" +
                "000000000800" +
                "000011" +
                "225742" +
                "0326" +
                "070" +
                "016" +
                "00" +
                asciiToHex("56531001") +
                asciiToHex("100000056531001") +
                "0006" + asciiToHex("100011");

        IsoMessage message = parser.parse(hexToBytes(applicationDataHex));

        assertEquals("0200", message.mti());
        assertTrue(message.hasField(3));
        assertTrue(message.hasField(41));
        assertEquals("000000", message.getFieldValue(3));
        assertEquals("000000000800", message.getFieldValue(4));
        assertEquals("56531001", message.getFieldValue(41));
        assertEquals("100000056531001", message.getFieldValue(42));
        assertEquals("100011", message.getFieldValue(62));
    }

    private byte[] hexToBytes(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int index = 0; index < bytes.length; index++) {
            bytes[index] = (byte) Integer.parseInt(hex.substring(index * 2, index * 2 + 2), 16);
        }
        return bytes;
    }

    private String asciiToHex(String value) {
        StringBuilder builder = new StringBuilder(value.length() * 2);
        for (char character : value.toCharArray()) {
            builder.append(String.format("%02X", (int) character));
        }
        return builder.toString();
    }
}
