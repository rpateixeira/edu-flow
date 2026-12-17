package com.eduflow.infra.shared.websocket;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

@QuarkusTest
class StartWebSocketTest {
    @TestHTTPResource
    URI baseUri;

    @Test
    void sendsOnlySimulatedNotificationOnConnectAndRequest() throws Exception {
        BlockingQueue<String> messages = new LinkedBlockingQueue<>();
        WebSocket.Listener listener = new WebSocket.Listener() {
            private final StringBuilder text = new StringBuilder();

            @Override
            public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
                text.append(data);
                if (last) {
                    messages.add(text.toString());
                    text.setLength(0);
                }
                socket.request(1);
                return null;
            }
        };
        URI endpoint = URI.create("ws://" + baseUri.getAuthority() + "/start-websocket/demo");
        try (HttpClient client = HttpClient.newHttpClient()) {
            WebSocket socket = client.newWebSocketBuilder().buildAsync(endpoint, listener).get(5, TimeUnit.SECONDS);
            try {
                assertSimulated(messages.poll(5, TimeUnit.SECONDS));
                socket.sendText("consultar", true).get(5, TimeUnit.SECONDS);
                assertSimulated(messages.poll(5, TimeUnit.SECONDS));
            } finally {
                socket.sendClose(WebSocket.NORMAL_CLOSURE, "fim").get(5, TimeUnit.SECONDS);
            }
        }
    }

    private static void assertSimulated(String message) {
        assertNotNull(message);
        assertTrue(message.contains("\"event\":\"PAYMENT_PENDING\""));
        assertTrue(message.contains("\"simulated\":true"));
    }
}
