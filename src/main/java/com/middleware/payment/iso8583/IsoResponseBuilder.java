package com.middleware.payment.iso8583;

import com.middleware.payment.util.HexUtil;
import java.io.ByteArrayOutputStream;
import java.util.Map;

public class IsoResponseBuilder {

    private final IsoFieldDefinitionRegistry registry;
    private final FieldValueWriter fieldValueWriter;

    public IsoResponseBuilder(IsoFieldDefinitionRegistry registry, FieldValueWriter fieldValueWriter) {
        this.registry = registry;
        this.fieldValueWriter = fieldValueWriter;
    }

    public IsoMessage createMessage(String mti, Map<Integer, String> fields) {
        return IsoMessage.of(mti, IsoMessage.primaryBitmapFromFields(fields.keySet()), fields);
    }

    public byte[] encodeApplicationData(IsoMessage message) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        output.writeBytes(packMti(message.mti()));
        output.writeBytes(message.primaryBitmap());

        for (int fieldNumber : message.presentFields()) {
            IsoFieldDefinition definition = registry.getRequired(fieldNumber);
            output.writeBytes(fieldValueWriter.write(message.getFieldValue(fieldNumber), definition));
        }
        return output.toByteArray();
    }

    public byte[] buildTcpResponseFrame(IsoMessage response, byte[] requestTpdu) {
        byte[] applicationData = encodeApplicationData(response);
        byte[] responseTpdu = buildResponseTpdu(requestTpdu);

        ByteArrayOutputStream payload = new ByteArrayOutputStream();
        payload.writeBytes(responseTpdu);
        payload.writeBytes(applicationData);
        byte[] body = payload.toByteArray();

        ByteArrayOutputStream frame = new ByteArrayOutputStream();
        frame.writeBytes(HexUtil.encodeBcdInteger(body.length, 2));
        frame.writeBytes(body);
        return frame.toByteArray();
    }

    public String requireField(IsoMessage request, int fieldNumber) {
        String value = request.getFieldValue(fieldNumber);
        if (value == null) {
            throw new IllegalArgumentException("Request does not contain required field " + fieldNumber);
        }
        return value;
    }

    public void copyIfPresent(IsoMessage request, Map<Integer, String> responseFields, int fieldNumber) {
        String value = request.getFieldValue(fieldNumber);
        if (value != null) {
            responseFields.put(fieldNumber, value);
        }
    }

    private byte[] packMti(String mti) {
        if (mti.length() != 4) {
            throw new IllegalArgumentException("MTI must be 4 digits");
        }
        return new byte[] {
                (byte) Integer.parseInt(mti.substring(0, 2), 16),
                (byte) Integer.parseInt(mti.substring(2, 4), 16)
        };
    }

    private byte[] buildResponseTpdu(byte[] requestTpdu) {
        if (requestTpdu.length != 5) {
            throw new IllegalArgumentException("POSLine TPDU must be 5 bytes");
        }

        return new byte[] {
                requestTpdu[0],
                requestTpdu[3],
                requestTpdu[4],
                requestTpdu[1],
                requestTpdu[2]
        };
    }
}
