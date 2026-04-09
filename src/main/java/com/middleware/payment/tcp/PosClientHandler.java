package com.middleware.payment.tcp;

import com.middleware.payment.iso8583.IsoMessage;
import com.middleware.payment.iso8583.IsoParser;
import com.middleware.payment.iso8583.IsoResponseDispatcher;
import com.middleware.payment.logging.TransactionLogContext;
import com.middleware.payment.logging.TransactionLogService;
import com.middleware.payment.util.HexUtil;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PosClientHandler implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(PosClientHandler.class);
    private static final byte[] MOCK_RESPONSE_BYTES = "MOCK-RESPONSE-OK".getBytes(StandardCharsets.UTF_8);

    private final Socket clientSocket;
    private final int bufferSize;
    private final IsoParser isoParser;
    private final IsoResponseDispatcher isoResponseDispatcher;
    private final TransactionLogService transactionLogService;

    public PosClientHandler(
            Socket clientSocket,
            int bufferSize,
            IsoParser isoParser,
            IsoResponseDispatcher isoResponseDispatcher,
            TransactionLogService transactionLogService
    ) {
        this.clientSocket = clientSocket;
        this.bufferSize = bufferSize;
        this.isoParser = isoParser;
        this.isoResponseDispatcher = isoResponseDispatcher;
        this.transactionLogService = transactionLogService;
    }

    @Override
    public void run() {
        String clientIp = clientSocket.getInetAddress().getHostAddress();
        TransactionLogContext transactionContext = transactionLogService.start(clientIp);

        try (Socket socket = clientSocket;
             InputStream inputStream = socket.getInputStream();
             OutputStream outputStream = socket.getOutputStream()) {
            log.info("Accepted TCP client connection from clientIp={}", clientIp);

            byte[] buffer = new byte[bufferSize];
            int bytesRead = inputStream.read(buffer);

            if (bytesRead < 0) {
                log.info("Client {} disconnected without sending data", clientIp);
                return;
            }

            byte[] payload = new byte[bytesRead];
            System.arraycopy(buffer, 0, payload, 0, bytesRead);
            ResponseBuildResult responseBuildResult = buildResponsePayload(payload, transactionContext);
            byte[] responsePayload = responseBuildResult.payload();
            outputStream.write(responsePayload);
            outputStream.flush();

            if (responseBuildResult.isoResponse()) {
                transactionLogService.responseSent(transactionContext, responsePayload);
                transactionLogService.completed(transactionContext);
            }
            log.info("Completed TCP client connection for clientIp={}", clientIp);
        } catch (IOException exception) {
            transactionLogService.failed(transactionContext, "socket_io_error");
            log.error("Error handling client connection for {}", clientIp, exception);
        }
    }

    private ResponseBuildResult buildResponsePayload(byte[] payload, TransactionLogContext transactionContext) {
        String clientIp = transactionContext.clientIp();
        try {
            byte[] normalizedPayload = normalizePayload(payload, clientIp);
            transactionLogService.inboundRequestReceived(transactionContext, normalizedPayload);

            if (normalizedPayload.length < 7) {
                transactionLogService.failed(transactionContext, "payload_too_short");
                return ResponseBuildResult.mock();
            }

            int declaredLength = HexUtil.decodeBcdInteger(normalizedPayload, 0, 2);
            if (declaredLength != normalizedPayload.length - 2) {
                log.warn(
                        "TCP payload length mismatch for clientIp={}, declaredLength={}, actualBodyLength={}",
                        clientIp,
                        declaredLength,
                        normalizedPayload.length - 2
                );
                transactionLogService.failed(transactionContext, "length_mismatch");
                return ResponseBuildResult.mock();
            }

            byte[] requestTpdu = Arrays.copyOfRange(normalizedPayload, 2, 7);
            byte[] applicationData = Arrays.copyOfRange(normalizedPayload, 7, normalizedPayload.length);
            IsoMessage request = isoParser.parse(applicationData);
            transactionLogService.requestParsed(transactionContext, request);

            if (!isoResponseDispatcher.supports(request.mti())) {
                log.info("No ISO8583 response mapping configured for MTI {} from clientIp={}", request.mti(), clientIp);
                transactionLogService.failed(transactionContext, "unsupported_mti");
                return ResponseBuildResult.mock();
            }

            IsoMessage response = isoResponseDispatcher.buildResponse(request);
            byte[] responseFrame = isoResponseDispatcher.buildTcpResponseFrame(response, requestTpdu);
            transactionLogService.responseBuilt(transactionContext, response);
            return ResponseBuildResult.iso(responseFrame);
        } catch (RuntimeException exception) {
            transactionLogService.failed(transactionContext, "parse_build_failure");
            log.warn("Falling back to mock response for clientIp={} due to parse/build failure", clientIp, exception);
            return ResponseBuildResult.mock();
        }
    }

    byte[] normalizePayload(byte[] payload, String clientIp) {
        if (!HexUtil.isAsciiHex(payload)) {
            return payload;
        }

        String asciiHex = new String(payload, StandardCharsets.US_ASCII);
        byte[] decodedPayload = HexUtil.fromHex(asciiHex);
        log.info(
                "Detected ASCII-hex TCP payload for clientIp={}, decodedHexLength={}, decodedByteLength={}",
                clientIp,
                asciiHex.length(),
                decodedPayload.length
        );
        return decodedPayload;
    }

    private record ResponseBuildResult(byte[] payload, boolean isoResponse) {

        private static ResponseBuildResult mock() {
            return new ResponseBuildResult(MOCK_RESPONSE_BYTES, false);
        }

        private static ResponseBuildResult iso(byte[] payload) {
            return new ResponseBuildResult(payload, true);
        }
    }
}
