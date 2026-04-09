package com.middleware.payment.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HexUtilTests {

    @Test
    void detectsAsciiHexPayloads() {
        assertTrue(HexUtil.isAsciiHex("01916000072974".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
        assertFalse(HexUtil.isAsciiHex("MOCK-RESPONSE-OK".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
    }

    @Test
    void decodesHexStringsToBytes() {
        byte[] decoded = HexUtil.fromHex("01916000072974");

        assertArrayEquals(new byte[] {
                (byte) 0x01,
                (byte) 0x91,
                (byte) 0x60,
                (byte) 0x00,
                (byte) 0x07,
                (byte) 0x29,
                (byte) 0x74
        }, decoded);
    }

    @Test
    void decodesAndEncodesBcdInteger() {
        byte[] encoded = HexUtil.encodeBcdInteger(191, 2);

        assertArrayEquals(new byte[] {(byte) 0x01, (byte) 0x91}, encoded);
        assertEquals(191, HexUtil.decodeBcdInteger(encoded, 0, 2));
    }
}
