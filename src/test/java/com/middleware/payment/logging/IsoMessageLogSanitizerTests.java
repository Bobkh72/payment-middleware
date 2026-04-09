package com.middleware.payment.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.middleware.payment.iso8583.IsoMessage;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class IsoMessageLogSanitizerTests {

    @Test
    void shouldMaskPanAndSensitiveFields() {
        Map<Integer, String> fields = new LinkedHashMap<>();
        fields.put(2, "4123456789123456");
        fields.put(35, "4123456789123456D25122011234567890");
        fields.put(52, "1234ABCD5678EF90");
        fields.put(55, "9F2608D5B9D30BDC79AED0");
        IsoMessage message = IsoMessage.of("0200", IsoMessage.primaryBitmapFromFields(fields.keySet()), fields);

        assertEquals("412345******3456", IsoMessageLogSanitizer.maskedPan(message));
        assertEquals(
                "2=412345******3456|35=412345******3456D25122011234567890|52=<redacted:pin-block>|55=<redacted:icc-data:length=22>",
                IsoMessageLogSanitizer.summarize(message)
        );
    }
}
