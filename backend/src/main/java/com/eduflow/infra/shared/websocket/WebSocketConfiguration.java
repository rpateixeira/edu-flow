package com.eduflow.infra.shared.websocket;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/** Registers the Jakarta WebSocket endpoints (@ServerEndpoint) in the embedded Tomcat. */
@Configuration
public class WebSocketConfiguration {
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        ServerEndpointExporter exporter = new ServerEndpointExporter();
        exporter.setAnnotatedEndpointClasses(StartWebSocket.class);
        return exporter;
    }
}
