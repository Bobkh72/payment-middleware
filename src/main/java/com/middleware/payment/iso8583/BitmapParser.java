package com.middleware.payment.iso8583;

import java.util.LinkedHashSet;
import java.util.Set;

public class BitmapParser {

    public Set<Integer> parsePrimaryBitmap(byte[] bitmapBytes) {
        if (bitmapBytes.length != 8) {
            throw new IllegalArgumentException("POSLine primary bitmap must be exactly 8 bytes");
        }

        Set<Integer> presentFields = new LinkedHashSet<>();
        for (int byteIndex = 0; byteIndex < bitmapBytes.length; byteIndex++) {
            int unsignedByte = bitmapBytes[byteIndex] & 0xFF;
            for (int bitIndex = 0; bitIndex < 8; bitIndex++) {
                if ((unsignedByte & (1 << (7 - bitIndex))) != 0) {
                    presentFields.add(byteIndex * 8 + bitIndex + 1);
                }
            }
        }
        return presentFields;
    }
}
