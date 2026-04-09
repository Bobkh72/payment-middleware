package com.middleware.payment.iso8583;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public record IsoMessage(
        String mti,
        byte[] primaryBitmap,
        Set<Integer> presentFields,
        Map<Integer, String> fields
) {

    public IsoMessage {
        primaryBitmap = primaryBitmap.clone();
        presentFields = Collections.unmodifiableSet(new LinkedHashSet<>(presentFields));
        fields = Collections.unmodifiableMap(new LinkedHashMap<>(fields));
    }

    public boolean hasField(int fieldNumber) {
        return presentFields.contains(fieldNumber);
    }

    public String getFieldValue(int fieldNumber) {
        return fields.get(fieldNumber);
    }

    public static IsoMessage of(String mti, byte[] primaryBitmap, Map<Integer, String> fields) {
        return new IsoMessage(mti, primaryBitmap, fields.keySet(), fields);
    }

    public static byte[] primaryBitmapFromFields(Collection<Integer> fieldNumbers) {
        byte[] bitmap = new byte[8];
        for (int fieldNumber : new LinkedHashSet<>(fieldNumbers)) {
            if (fieldNumber < 1 || fieldNumber > 64) {
                throw new IllegalArgumentException("POSLine supports only primary bitmap fields 1-64");
            }
            int zeroBased = fieldNumber - 1;
            int byteIndex = zeroBased / 8;
            int bitIndex = zeroBased % 8;
            bitmap[byteIndex] |= (byte) (1 << (7 - bitIndex));
        }
        return bitmap;
    }
}
