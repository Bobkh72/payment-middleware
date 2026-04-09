package com.middleware.payment.util;

import java.nio.charset.StandardCharsets;

public final class HexUtil {

    private static final char[] HEX_DIGITS = "0123456789ABCDEF".toCharArray();

    private HexUtil() {
    }

    public static String toHex(byte[] data) {
        char[] hexChars = new char[data.length * 2];
        for (int index = 0; index < data.length; index++) {
            int value = data[index] & 0xFF;
            hexChars[index * 2] = HEX_DIGITS[value >>> 4];
            hexChars[index * 2 + 1] = HEX_DIGITS[value & 0x0F];
        }
        return new String(hexChars);
    }

    public static String toDisplayText(byte[] data) {
        return new String(data, StandardCharsets.UTF_8)
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    public static boolean isAsciiHex(byte[] data) {
        if (data.length == 0 || data.length % 2 != 0) {
            return false;
        }

        for (byte value : data) {
            char character = (char) value;
            if (!isHexCharacter(character)) {
                return false;
            }
        }
        return true;
    }

    public static byte[] fromHex(String hex) {
        if (hex.length() % 2 != 0) {
            throw new IllegalArgumentException("Hex string length must be even");
        }

        byte[] bytes = new byte[hex.length() / 2];
        for (int index = 0; index < bytes.length; index++) {
            int high = Character.digit(hex.charAt(index * 2), 16);
            int low = Character.digit(hex.charAt(index * 2 + 1), 16);
            if (high < 0 || low < 0) {
                throw new IllegalArgumentException("Invalid hex character in input");
            }
            bytes[index] = (byte) ((high << 4) | low);
        }
        return bytes;
    }

    public static int decodeBcdInteger(byte[] data, int offset, int lengthInBytes) {
        if (offset < 0 || lengthInBytes <= 0 || offset + lengthInBytes > data.length) {
            throw new IllegalArgumentException("Invalid BCD range");
        }

        StringBuilder digits = new StringBuilder(lengthInBytes * 2);
        for (int index = offset; index < offset + lengthInBytes; index++) {
            int value = data[index] & 0xFF;
            digits.append((value >>> 4) & 0x0F);
            digits.append(value & 0x0F);
        }
        return Integer.parseInt(digits.toString());
    }

    public static byte[] encodeBcdInteger(int value, int lengthInBytes) {
        if (value < 0) {
            throw new IllegalArgumentException("BCD value cannot be negative");
        }

        String digits = String.format("%0" + (lengthInBytes * 2) + "d", value);
        if (digits.length() > lengthInBytes * 2) {
            throw new IllegalArgumentException("BCD value exceeds target byte length");
        }
        return fromHex(digits);
    }

    private static boolean isHexCharacter(char character) {
        return (character >= '0' && character <= '9')
                || (character >= 'A' && character <= 'F')
                || (character >= 'a' && character <= 'f');
    }
}
