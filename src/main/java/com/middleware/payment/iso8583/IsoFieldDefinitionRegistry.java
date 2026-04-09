package com.middleware.payment.iso8583;

import com.middleware.payment.iso8583.IsoFieldDefinition.DataFormat;
import com.middleware.payment.iso8583.IsoFieldDefinition.LengthType;
import com.middleware.payment.iso8583.IsoFieldDefinition.LengthUnit;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class IsoFieldDefinitionRegistry {

    private final Map<Integer, IsoFieldDefinition> definitions;

    public IsoFieldDefinitionRegistry(Map<Integer, IsoFieldDefinition> definitions) {
        this.definitions = Collections.unmodifiableMap(new LinkedHashMap<>(definitions));
    }

    public IsoFieldDefinition getRequired(int fieldNumber) {
        IsoFieldDefinition definition = definitions.get(fieldNumber);
        if (definition == null) {
            throw new IllegalArgumentException(
                    "No POSLine field definition is registered for field " + fieldNumber
            );
        }
        return definition;
    }

    public Map<Integer, IsoFieldDefinition> getDefinitions() {
        return definitions;
    }

    public static IsoFieldDefinitionRegistry posLineDefaults() {
        Map<Integer, IsoFieldDefinition> definitions = new LinkedHashMap<>();

        definitions.put(1, new IsoFieldDefinition(
                1,
                "Secondary bitmap (not supported by POSLine)",
                LengthType.FIXED,
                64,
                DataFormat.BINARY,
                LengthUnit.BITS,
                false
        ));
        definitions.put(2, new IsoFieldDefinition(2, "Primary Account Number", LengthType.LLVAR, 19, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(3, new IsoFieldDefinition(3, "Processing Code", LengthType.FIXED, 6, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(4, new IsoFieldDefinition(4, "Amount, Transaction", LengthType.FIXED, 12, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(11, new IsoFieldDefinition(11, "Systems Trace Audit Number", LengthType.FIXED, 6, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(12, new IsoFieldDefinition(12, "Time, Local Transaction", LengthType.FIXED, 6, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(13, new IsoFieldDefinition(13, "Date, Local Transaction", LengthType.FIXED, 4, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(14, new IsoFieldDefinition(14, "Date, Expiration", LengthType.FIXED, 4, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(22, new IsoFieldDefinition(22, "POS Entry Mode", LengthType.FIXED, 3, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(24, new IsoFieldDefinition(24, "Network International Identifier", LengthType.FIXED, 3, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(25, new IsoFieldDefinition(25, "POS Condition Code", LengthType.FIXED, 2, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(35, new IsoFieldDefinition(35, "Track 2 Data", LengthType.LLVAR, 37, DataFormat.TRACK2, LengthUnit.DIGITS, true));
        definitions.put(37, new IsoFieldDefinition(37, "Retrieval Reference Number", LengthType.FIXED, 12, DataFormat.ALPHANUMERIC, LengthUnit.BYTES, true));
        definitions.put(38, new IsoFieldDefinition(38, "Authorization Identification Response", LengthType.FIXED, 6, DataFormat.ALPHANUMERIC, LengthUnit.BYTES, true));
        definitions.put(39, new IsoFieldDefinition(39, "Response Code", LengthType.FIXED, 2, DataFormat.ALPHANUMERIC, LengthUnit.BYTES, true));
        definitions.put(41, new IsoFieldDefinition(41, "Card Acceptor Terminal ID", LengthType.FIXED, 8, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(42, new IsoFieldDefinition(42, "Card Acceptor Acquirer ID", LengthType.FIXED, 15, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(43, new IsoFieldDefinition(43, "Card Acceptor Name/Location", LengthType.FIXED, 40, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(45, new IsoFieldDefinition(45, "Track 1 Data", LengthType.LLVAR, 76, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(48, new IsoFieldDefinition(48, "Additional Data - Private", LengthType.LLLVAR, 999, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(52, new IsoFieldDefinition(52, "PIN Data", LengthType.FIXED, 64, DataFormat.BINARY, LengthUnit.BITS, true));
        definitions.put(53, new IsoFieldDefinition(53, "Security Related Control Information", LengthType.FIXED, 16, DataFormat.NUMERIC, LengthUnit.DIGITS, true));
        definitions.put(54, new IsoFieldDefinition(54, "Additional Amounts", LengthType.LLLVAR, 120, DataFormat.ALPHANUMERIC, LengthUnit.BYTES, true));
        definitions.put(55, new IsoFieldDefinition(55, "ICC Related Data", LengthType.LLLVAR, 255, DataFormat.BINARY, LengthUnit.BYTES, true));
        definitions.put(60, new IsoFieldDefinition(60, "Private Use", LengthType.LLLVAR, 999, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(61, new IsoFieldDefinition(61, "Private Use / Product Codes", LengthType.LLLVAR, 999, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(62, new IsoFieldDefinition(62, "Private Use / Invoice-ECR Reference", LengthType.LLLVAR, 999, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(63, new IsoFieldDefinition(63, "Private Use / Additional Data", LengthType.LLLVAR, 999, DataFormat.ALPHANUMERIC_SPECIAL, LengthUnit.BYTES, true));
        definitions.put(64, new IsoFieldDefinition(64, "Message Authentication Code", LengthType.FIXED, 64, DataFormat.BINARY, LengthUnit.BITS, true));

        return new IsoFieldDefinitionRegistry(definitions);
    }
}
