package com.example.tcpmock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestPropertySource(properties = {
    "tcp-mock.server.host=127.0.0.1",
    "tcp-mock.server.port=16021",
    "tcp-mock.server.read-timeout-ms=100",
    "tcp-mock.echo.enabled=true",
    "tcp-mock.mocks[0].name=ping",
    "tcp-mock.mocks[0].request-pattern=^PING$",
    "tcp-mock.mocks[0].response-template=PONG"
})
class TcpMockIntegrationTest {

    @Test
    void returnsConfiguredResponseWhenMockMatches() throws IOException {
        String response = sendAndReceive("PING");
        assertEquals("PONG", response);
    }

    @Test
    void echoesRequestWhenNoMockMatches() throws IOException {
        String response = sendAndReceive("HELLO-UNKNOWN");
        assertEquals("HELLO-UNKNOWN", response);
    }

    private String sendAndReceive(String payload) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", 16021)) {
            OutputStream outputStream = socket.getOutputStream();
            outputStream.write(payload.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
            socket.shutdownOutput();

            return readFully(socket.getInputStream());
        }
    }

    private String readFully(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[256];
        int read;
        while ((read = inputStream.read(chunk)) != -1) {
            buffer.write(chunk, 0, read);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
