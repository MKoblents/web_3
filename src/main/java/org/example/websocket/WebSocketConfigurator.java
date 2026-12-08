package org.example.websocket;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;
import org.example.config.ApplicationOrigin;

public class WebSocketConfigurator extends ServerEndpointConfig.Configurator {

    public static final String HTTP_SESSION_KEY = "httpSession";

    @Override
    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
        config.getUserProperties().remove(HTTP_SESSION_KEY);

        if (request.getHttpSession() instanceof HttpSession session) {
            config.getUserProperties().put(HTTP_SESSION_KEY, session);
        }
    }
    @Override
    public boolean checkOrigin(String originHeaderValue) {
        return ApplicationOrigin.matches(originHeaderValue);
    }
}
