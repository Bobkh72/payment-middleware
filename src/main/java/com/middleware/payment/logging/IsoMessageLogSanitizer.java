package com.middleware.payment.logging;

import com.middleware.payment.iso8583.IsoMessage;
import java.util.ArrayList;
import java.util.List;

public final class IsoMessageLogSanitizer {

    private IsoMessageLogSanitizer() {
    }

    public static String summarize(IsoMessage message) {
        List<String> parts = new ArrayList<>();
        for (int fieldNumber : message.presentFields()) {
            parts.add(fieldNumber + "=" + sanitizeField(fieldNumber, message.getFieldValue(fieldNumber)));
        }
        return String.join("|", parts);
    }

    public static String maskedPan(IsoMessage message) {
        String pan = message.getFieldValue(2);
        if (pan != null) {
            return maskPanValue(pan);
        }

        String track2 = message.getFieldValue(35);
        if (track2 == null || track2.isEmpty()) {
            return null;
        }

        int separatorIndex = Math.max(track2.indexOf('D'), track2.indexOf('='));
        String trackPan = separatorIndex > 0 ? track2.substring(0, separatorIndex) : track2;
        return maskPanValue(trackPan);
    }

    private static String sanitizeField(int fieldNumber, String value) {
        if (value == null) {
            return "-";
        }

        return switch (fieldNumber) {
            case 2 -> maskPanValue(value);
            case 35 -> maskTrack2Value(value);
            case 45 -> "<redacted:track1>";
            case 52 -> "<redacted:pin-block>";
            case 55 -> "<redacted:icc-data:length=" + value.length() + ">";
            default -> value;
        };
    }

    public static String maskTrack2Value(String value) {
        int separatorIndex = Math.max(value.indexOf('D'), value.indexOf('='));
        String pan = separatorIndex > 0 ? value.substring(0, separatorIndex) : value;
        String suffix = separatorIndex > 0 ? value.substring(separatorIndex) : "";
        return maskPanValue(pan) + suffix;
    }

    public static String maskPanValue(String pan) {
        if (pan.length() <= 10) {
            return "*".repeat(Math.max(0, pan.length()));
        }
        return pan.substring(0, 6) + "*".repeat(pan.length() - 10) + pan.substring(pan.length() - 4);
    }
}
