package com.middleware.payment.tcp;

import com.middleware.payment.config.TransactionLoggingProperties;
import com.middleware.payment.config.TcpServerProperties;
import com.middleware.payment.iso8583.AuthCodeGenerator;
import com.middleware.payment.iso8583.BitmapParser;
import com.middleware.payment.iso8583.FieldValueReader;
import com.middleware.payment.iso8583.FieldValueWriter;
import com.middleware.payment.iso8583.IsoFieldDefinitionRegistry;
import com.middleware.payment.iso8583.IsoParser;
import com.middleware.payment.iso8583.IsoResponseDispatcher;
import com.middleware.payment.iso8583.ResponseCodeService;
import com.middleware.payment.iso8583.RetrievalReferenceGenerator;
import com.middleware.payment.logging.TransactionLogService;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class PosTcpServer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PosTcpServer.class);

    private final TcpServerProperties properties;
    private final ExecutorService clientExecutor;
    private final AtomicBoolean running;
    private final IsoParser isoParser;
    private final IsoResponseDispatcher isoResponseDispatcher;
    private final TransactionLogService transactionLogService;

    private volatile ServerSocket serverSocket;
    private volatile Thread acceptThread;

    public PosTcpServer(TcpServerProperties properties, TransactionLoggingProperties transactionLoggingProperties) {
        this.properties = properties;
        this.clientExecutor = Executors.newFixedThreadPool(
                Math.max(4, Runtime.getRuntime().availableProcessors() * 2)
        );
        this.running = new AtomicBoolean(false);
        IsoFieldDefinitionRegistry registry = IsoFieldDefinitionRegistry.posLineDefaults();
        FieldValueWriter fieldValueWriter = new FieldValueWriter();
        this.isoParser = new IsoParser(
                registry,
                new BitmapParser(),
                new FieldValueReader()
        );
        this.isoResponseDispatcher = new IsoResponseDispatcher(
                registry,
                fieldValueWriter,
                new ResponseCodeService(),
                new AuthCodeGenerator(),
                new RetrievalReferenceGenerator()
        );
        this.transactionLogService = new TransactionLogService(registry, fieldValueWriter);
    }

    @Override
    public void run(ApplicationArguments args) {
        start();
    }

    public void start() {
        if (!running.compareAndSet(false, true)) {
            log.warn("POS TCP server is already running");
            return;
        }

        acceptThread = Thread.ofPlatform()
                .name("pos-tcp-acceptor")
                .start(this::acceptLoop);
    }

    private void acceptLoop() {
        try (ServerSocket localServerSocket = new ServerSocket(properties.port())) {
            this.serverSocket = localServerSocket;
            log.info("POS TCP server listening on port {}", properties.port());

            while (running.get()) {
                try {
                    Socket clientSocket = localServerSocket.accept();
                    clientExecutor.submit(new PosClientHandler(
                            clientSocket,
                            properties.bufferSize(),
                            isoParser,
                            isoResponseDispatcher,
                            transactionLogService
                    ));
                } catch (IOException exception) {
                    if (running.get()) {
                        log.error("Error accepting TCP client connection", exception);
                    }
                }
            }
        } catch (IOException exception) {
            running.set(false);
            throw new IllegalStateException(
                    "Failed to start POS TCP server on port " + properties.port(),
                    exception
            );
        } finally {
            serverSocket = null;
        }
    }

    @PreDestroy
    public void stop() {
        if (!running.compareAndSet(true, false)) {
            return;
        }

        closeServerSocket();
        interruptAcceptThread();
        shutdownExecutor();
        log.info("POS TCP server stopped");
    }

    private void closeServerSocket() {
        ServerSocket localServerSocket = serverSocket;
        if (localServerSocket == null || localServerSocket.isClosed()) {
            return;
        }

        try {
            localServerSocket.close();
        } catch (IOException exception) {
            log.warn("Error closing POS TCP server socket", exception);
        }
    }

    private void interruptAcceptThread() {
        Thread localAcceptThread = acceptThread;
        if (localAcceptThread != null) {
            localAcceptThread.interrupt();
        }
    }

    private void shutdownExecutor() {
        clientExecutor.shutdown();
        try {
            if (!clientExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                clientExecutor.shutdownNow();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            clientExecutor.shutdownNow();
        }
    }
}
