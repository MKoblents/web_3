package org.example.websocket;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.example.dto.AuthenticatedUser;
import org.example.service.SessionService;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@ServerEndpoint(
        value = "/ws/notifications",
        configurator = WebSocketConfigurator.class
)
public class NotificationEndpoint {

    public static final String USER_KEY = "authenticatedUser";
    public static final String HTTP_SESSION_ID_KEY = "httpSessionId";
    public static final String SESSION_TOKEN_HASH_KEY = "sessionTokenHash";

    @Inject
    private SessionService sessionService;

    @Inject
    private WebSocketSessionRegistry sessionRegistry;

    private static final Logger LOGGER = Logger.getLogger(NotificationEndpoint.class.getName());

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) throws IOException {
        Object attribute = config.getUserProperties().get(WebSocketConfigurator.HTTP_SESSION_KEY);

        if (!(attribute instanceof HttpSession httpSession)) {
            closeUnauthorized(session);
            return;
        }

        String tokenHash = sessionService.getSessionTokenHash(httpSession);
        Optional<AuthenticatedUser> user = sessionService.findCurrentUser(tokenHash);

        if (user.isEmpty()) {
            closeUnauthorized(session);
            return;
        }

        session.getUserProperties().put(USER_KEY, user.get());
        session.getUserProperties().put(WebSocketConfigurator.HTTP_SESSION_KEY, httpSession);
        session.getUserProperties().put(HTTP_SESSION_ID_KEY, httpSession.getId());
        session.getUserProperties().put(SESSION_TOKEN_HASH_KEY, tokenHash);
        session.getUserProperties().put(NotificationOutbox.SESSION_KEY, new NotificationOutbox());
        session.getAsyncRemote().setSendTimeout(5000);
        sessionRegistry.register(session);

        LOGGER.log(Level.INFO, "WebSocket connected: userId={0}, active connections={1}",
                new Object[]{user.get().id(), sessionRegistry.getConnectionCount()});
    }

    private void closeUnauthorized(Session session) throws IOException {
        session.close(new CloseReason(
                CloseReason.CloseCodes.VIOLATED_POLICY,
                "Authentication required"
        ));
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        sessionRegistry.unregister(session);

        LOGGER.log(Level.INFO, "WebSocket closed: sessionId={0}, active connections={1}",
                new Object[]{session.getId(), sessionRegistry.getConnectionCount()});
    }

    @OnError
    public void onError(Session session, Throwable error) {
        sessionRegistry.unregister(session);

        LOGGER.log(Level.WARNING, "WebSocket error", error);

        if (session != null && session.isOpen()) {
            try {
                session.close(new CloseReason(
                        CloseReason.CloseCodes.UNEXPECTED_CONDITION,
                        "Internal error"
                ));
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Failed to close WebSocket", e);
            }
        }
    }
}
