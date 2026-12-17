package com.eduflow.infra.shared.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint("/start-websocket/{name}")
@ApplicationScoped
public class StartWebSocket {
    private static final String SIMULATED_NOTIFICATION =
            "{\"event\":\"PAYMENT_PENDING\",\"simulated\":true,"
                    + "\"message\":\"Simulação: existe uma pendência financeira fictícia.\"}";

    @OnOpen
    public void onOpen(Session session, @PathParam("name") String name) {
        System.out.println("onOpen> " + name);
        session.getAsyncRemote().sendText(SIMULATED_NOTIFICATION);
    }

    @OnClose
    public void onClose(Session session, @PathParam("name") String name) {
        System.out.println("onClose> " + name);
    }

    @OnError
    public void onError(Session session, @PathParam("name") String name, Throwable throwable) {
        System.out.println("onError> " + name + ": " + throwable);
    }

    @OnMessage
    public void onMessage(String message, Session session, @PathParam("name") String name) {
        System.out.println("onMessage> " + name + ": " + message);
        if ("consultar".equalsIgnoreCase(message.trim())) {
            session.getAsyncRemote().sendText(SIMULATED_NOTIFICATION);
        }
    }
}
