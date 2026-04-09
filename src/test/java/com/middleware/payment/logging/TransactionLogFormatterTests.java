package com.middleware.payment.logging;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.middleware.payment.iso8583.FieldValueWriter;
import com.middleware.payment.iso8583.IsoFieldDefinitionRegistry;
import com.middleware.payment.iso8583.IsoMessage;
import org.junit.jupiter.api.Test;

class TransactionLogFormatterTests {

    @Test
    void shouldFormatTransactionLogLikePosSample() {
        TransactionLogFormatter formatter = new TransactionLogFormatter(
                IsoFieldDefinitionRegistry.posLineDefaults(),
                new FieldValueWriter()
        );

        TransactionLogContext context = new TransactionLogContext("trace123456789012", "192.168.1.109", System.nanoTime());

        IsoMessage request = IsoMessage.of(
                "0200",
                IsoMessage.primaryBitmapFromFields(java.util.Set.of(2, 3, 4, 11, 12, 13, 24, 35, 41, 62)),
                java.util.Map.of(
                        2, "4268683986602730",
                        3, "000000",
                        4, "000000666600",
                        11, "000092",
                        12, "113531",
                        13, "0902",
                        24, "016",
                        35, "4268683986602730D2604221105629990000",
                        41, "19110201",
                        62, "000092"
                )
        );
        context.requestFrame(new byte[] {
                0x01, (byte) 0x81, 0x60, 0x00, 0x07, 0x59, 0x04
        });
        context.applyRequest(request);

        IsoMessage response = IsoMessage.of(
                "0210",
                IsoMessage.primaryBitmapFromFields(java.util.Set.of(3, 11, 12, 13, 24, 37, 38, 39, 41, 62)),
                java.util.Map.of(
                        3, "000000",
                        11, "000092",
                        12, "113531",
                        13, "0902",
                        24, "016",
                        37, "088203442275",
                        38, "008549",
                        39, "00",
                        41, "19110201",
                        62, "000092"
                )
        );
        context.responseFrame(new byte[] {
                0x00, 0x64, 0x60, 0x59, 0x04, 0x00, 0x07
        });
        context.applyResponse(response);

        String formatted = formatter.format(context);

        assertTrue(formatted.contains("Len:0181"));
        assertTrue(formatted.contains("TPDU:6000075904"));
        assertTrue(formatted.contains("MTI:0200"));
        assertTrue(formatted.contains("POS DE:02 L:16 V:426868******2730"));
        assertTrue(formatted.contains("POS DE:41 L:16 V:3139313130323031[19110201]"));
        assertTrue(formatted.contains("Online >"));
        assertTrue(formatted.contains("Len:0064"));
        assertTrue(formatted.contains("TPDU:6059040007"));
        assertTrue(formatted.contains("MTI:0210"));
        assertTrue(formatted.contains("Online DE:37 L:24 V:303838323033343432323735[088203442275]"));
        assertTrue(formatted.contains("Online DE:38 L:12 V:303038353439[008549]"));
        assertTrue(formatted.contains("Online DE:39 L:04 V:3030[00]"));
    }
}
