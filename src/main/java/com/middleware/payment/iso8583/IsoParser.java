package com.middleware.payment.iso8583;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class IsoParser {

    private final IsoFieldDefinitionRegistry registry;
    private final BitmapParser bitmapParser;
    private final FieldValueReader fieldValueReader;

    public IsoParser(
            IsoFieldDefinitionRegistry registry,
            BitmapParser bitmapParser,
            FieldValueReader fieldValueReader
    ) {
        this.registry = registry;
        this.bitmapParser = bitmapParser;
        this.fieldValueReader = fieldValueReader;
    }

    public IsoMessage parse(byte[] applicationData) {
        if (applicationData.length < 10) {
            throw new IllegalArgumentException("ISO8583 application data must contain MTI and primary bitmap");
        }

        String mti = decodeMti(applicationData);
        byte[] bitmap = new byte[8];
        System.arraycopy(applicationData, 2, bitmap, 0, 8);

        Set<Integer> presentFields = bitmapParser.parsePrimaryBitmap(bitmap);
        if (presentFields.contains(1)) {
            throw new IllegalArgumentException("POSLine does not support secondary bitmaps");
        }

        Map<Integer, String> fields = new LinkedHashMap<>();
        int offset = 10;
        for (int fieldNumber : presentFields) {
            IsoFieldDefinition definition = registry.getRequired(fieldNumber);
            if (!definition.supported()) {
                throw new IllegalArgumentException(
                        "Field " + fieldNumber + " is marked unsupported in the POSLine registry"
                );
            }
            FieldValueReader.ReadResult result = fieldValueReader.read(applicationData, offset, definition);
            fields.put(fieldNumber, result.value());
            offset += result.bytesConsumed();
        }

        if (offset != applicationData.length) {
            throw new IllegalArgumentException(
                    "ISO8583 payload has " + (applicationData.length - offset) + " unread trailing bytes"
            );
        }

        return new IsoMessage(mti, bitmap, presentFields, fields);
    }

    private String decodeMti(byte[] applicationData) {
        return String.format(
                "%01X%01X%01X%01X",
                (applicationData[0] >> 4) & 0x0F,
                applicationData[0] & 0x0F,
                (applicationData[1] >> 4) & 0x0F,
                applicationData[1] & 0x0F
        );
    }
}
