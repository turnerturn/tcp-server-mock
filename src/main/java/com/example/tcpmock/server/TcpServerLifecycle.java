package com.example.tcpmock.server;

import com.example.tcpmock.config.TcpMockProperties;
import com.example.tcpmock.service.MockResponseService;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.Charset;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
public class TcpServerLifecycle implements SmartLifecycle {

    private static final Logger LOGGER = LoggerFactory.getLogger(TcpServerLifecycle.class);

    private final TcpMockProperties properties;
    private final MockResponseService mockResponseService;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final ExecutorService acceptExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService clientExecutor = Executors.newCachedThreadPool();

    private ServerSocket serverSocket;

    public TcpServerLifecycle(TcpMockProperties properties, MockResponseService mockResponseService) {
        this.properties = properties;
        this.mockResponseService = mockResponseService;
    }

    @Override
    public void start() {
        if (running.get()) {
            return;
        }

        TcpMockProperties.Server server = properties.getServer();
        try {
            serverSocket = new ServerSocket();
            serverSocket.bind(new InetSocketAddress(server.getHost(), server.getPort()), server.getBacklog());
            running.set(true);
            acceptExecutor.submit(this::acceptLoop);
            LOGGER.info("TCP mock listening on {}:{}", server.getHost(), server.getPort());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start TCP mock server", e);
        }
    }

    @Override
    public void stop() {
        if (!running.compareAndSet(true, false)) {
            return;
        }

        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            LOGGER.warn("Error while closing server socket", e);
        }

        acceptExecutor.shutdownNow();
        clientExecutor.shutdownNow();
        LOGGER.info("TCP mock server stopped.");
    }

    @Override
    public boolean isRunning() {
        return running.get();
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }

    private void acceptLoop() {
        while (running.get()) {
            try {
                Socket client = serverSocket.accept();
                clientExecutor.submit(() -> handleClient(client));
            } catch (IOException e) {
                if (running.get()) {
                    LOGGER.error("Accept loop error", e);
                }
            }
        }
    }

    private void handleClient(Socket socket) {
        try (socket) {
            socket.setSoTimeout(properties.getServer().getReadTimeoutMs());

            Charset charset = Charset.forName(properties.getServer().getCharset());
            String request = readRequest(socket.getInputStream(), charset);
            String response = resolveResponse(request);

            if (!response.isEmpty()) {
                OutputStream outputStream = socket.getOutputStream();
                outputStream.write(response.getBytes(charset));
                outputStream.flush();
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to process client request", e);
        }
    }

    private String readRequest(InputStream inputStream, Charset charset) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[1024];
        boolean done = false;

        while (!done) {
            try {
                int read = inputStream.read(chunk);
                if (read == -1) {
                    done = true;
                } else {
                    buffer.write(chunk, 0, read);
                }
            } catch (SocketTimeoutException timeout) {
                done = buffer.size() > 0;
            }
        }

        return buffer.toString(charset);
    }

    private String resolveResponse(String request) {
        Optional<String> mockResponse = mockResponseService.resolve(request);
        if (mockResponse.isPresent()) {
            return mockResponse.get();
        }

        if (properties.getEcho().isEnabled()) {
            return request;
        }

        if (properties.getNoMatchTemplate() != null) {
            return mockResponseService.renderNoMatchTemplate(request);
        }

        return "";
    }
}
