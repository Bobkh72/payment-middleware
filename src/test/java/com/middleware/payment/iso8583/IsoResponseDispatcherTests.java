package com.middleware.payment.iso8583;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.middleware.payment.util.HexUtil;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class IsoResponseDispatcherTests {

    private final IsoFieldDefinitionRegistry registry = IsoFieldDefinitionRegistry.posLineDefaults();
    private final IsoParser parser = new IsoParser(registry, new BitmapParser(), new FieldValueReader());
    private final IsoResponseBuilder responseBuilder = new IsoResponseBuilder(registry, new FieldValueWriter());
    private final IsoResponseDispatcher dispatcher = new IsoResponseDispatcher(
            responseBuilder,
            new ResponseCodeService(),
            new FixedAuthCodeGenerator(),
            new RetrievalReferenceGenerator(Clock.fixed(Instant.parse("2026-03-29T10:00:00Z"), ZoneOffset.UTC)),
            Clock.fixed(Instant.parse("2026-03-29T10:00:00Z"), ZoneOffset.UTC)
    );

    @Test
    void mapsSupportedRequestMtisToResponseMtis() {
        assertEquals("0110", dispatcher.responseMtiFor("0100"));
        assertEquals("0210", dispatcher.responseMtiFor("0200"));
        assertEquals("0230", dispatcher.responseMtiFor("0220"));
        assertEquals("0330", dispatcher.responseMtiFor("0320"));
        assertEquals("0410", dispatcher.responseMtiFor("0400"));
        assertEquals("0510", dispatcher.responseMtiFor("0500"));
        assertEquals("0810", dispatcher.responseMtiFor("0800"));
        assertFalse(dispatcher.supports("0300"));
    }

    @Test
    void builds0210FromRealSample0200() throws Exception {
        String sampleHex = Files.readString(Path.of("docs/0200.txt")).trim().replace('X', '0');
        byte[] requestFrame = hexToBytes(sampleHex);
        byte[] requestTpdu = java.util.Arrays.copyOfRange(requestFrame, 2, 7);
        byte[] requestApplicationData = java.util.Arrays.copyOfRange(requestFrame, 7, requestFrame.length);

        IsoMessage request = parser.parse(requestApplicationData);
        IsoMessage response = dispatcher.buildResponse(request);
        IsoMessage reparsed = parser.parse(responseBuilder.encodeApplicationData(response));
        byte[] responseFrame = dispatcher.buildTcpResponseFrame(response, requestTpdu);

        assertEquals("0210", reparsed.mti());
        assertEquals("00", reparsed.getFieldValue(39));
        assertTrue(reparsed.hasField(37));
        assertTrue(reparsed.hasField(38));
        assertEquals("ABC123", reparsed.getFieldValue(38));
        assertEquals(request.getFieldValue(3), reparsed.getFieldValue(3));
        assertEquals(request.getFieldValue(11), reparsed.getFieldValue(11));
        assertEquals(request.getFieldValue(41), reparsed.getFieldValue(41));
        assertEquals(responseFrame.length - 2, HexUtil.decodeBcdInteger(responseFrame, 0, 2));
        assertEquals(requestTpdu[3], responseFrame[3]);
        assertEquals(requestTpdu[4], responseFrame[4]);
        assertEquals(requestTpdu[1], responseFrame[5]);
        assertEquals(requestTpdu[2], responseFrame[6]);
    }

    @Test
    void builds0110ForAuthorizationRequest() {
        IsoMessage request = requestMessage(
                "0100",
                mapOf(
                        3, "000000",
                        11, "123456",
                        12, "101530",
                        13, "0329",
                        24, "016",
                        41, "TERM0001",
                        62, "AUTH0001"
                )
        );

        IsoMessage response = dispatcher.buildResponse(request);

        assertEquals("0110", response.mti());
        assertEquals("00", response.getFieldValue(39));
        assertTrue(response.hasField(37));
        assertTrue(response.hasField(38));
        assertEquals("ABC123", response.getFieldValue(38));
        assertEquals("TERM0001", response.getFieldValue(41));
        assertEquals("AUTH0001", response.getFieldValue(62));
    }

    @Test
    void builds0410ForReversalRequest() {
        IsoMessage request = requestMessage(
                "0400",
                mapOf(
                        3, "000000",
                        11, "654321",
                        12, "101531",
                        13, "0329",
                        24, "016",
                        41, "TERM0002",
                        62, "REV00001"
                )
        );

        IsoMessage response = dispatcher.buildResponse(request);

        assertEquals("0410", response.mti());
        assertEquals("00", response.getFieldValue(39));
        assertTrue(response.hasField(37));
        assertTrue(response.hasField(38));
        assertEquals("ABC123", response.getFieldValue(38));
        assertEquals("TERM0002", response.getFieldValue(41));
    }

    @Test
    void builds0810ForNetworkManagementRequestWithoutResponseCode() {
        IsoMessage request = requestMessage(
                "0800",
                mapOf(
                        3, "990001",
                        24, "016",
                        41, "TERM0003"
                )
        );

        IsoMessage response = dispatcher.buildResponse(request);

        assertEquals("0810", response.mti());
        assertTrue(response.hasField(12));
        assertTrue(response.hasField(13));
        assertFalse(response.hasField(37));
        assertFalse(response.hasField(38));
        assertFalse(response.hasField(39));
    }

    private IsoMessage requestMessage(String mti, Map<Integer, String> fields) {
        return IsoMessage.of(mti, IsoMessage.primaryBitmapFromFields(fields.keySet()), fields);
    }

    private Map<Integer, String> mapOf(Object... values) {
        Map<Integer, String> map = new LinkedHashMap<>();
        for (int index = 0; index < values.length; index += 2) {
            map.put((Integer) values[index], (String) values[index + 1]);
        }
        return map;
    }

    private byte[] hexToBytes(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int index = 0; index < bytes.length; index++) {
            bytes[index] = (byte) Integer.parseInt(hex.substring(index * 2, index * 2 + 2), 16);
        }
        return bytes;
    }

    private static final class FixedAuthCodeGenerator extends AuthCodeGenerator {

        @Override
        public String generate() {
            return "ABC123";
        }
    }
}
