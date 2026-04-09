package com.middleware.payment.iso8583;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class BitmapParserTests {

    private final BitmapParser bitmapParser = new BitmapParser();

    @Test
    void parsesPresentFieldsFromPrimaryBitmap() {
        byte[] bitmap = hexToBytes("7038058020C00204");

        Set<Integer> fields = bitmapParser.parsePrimaryBitmap(bitmap);

        assertEquals(Set.of(2, 3, 4, 11, 12, 13, 22, 24, 25, 35, 41, 42, 55, 62), fields);
        assertTrue(fields.contains(55));
    }

    private byte[] hexToBytes(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int index = 0; index < bytes.length; index++) {
            bytes[index] = (byte) Integer.parseInt(hex.substring(index * 2, index * 2 + 2), 16);
        }
        return bytes;
    }
}
