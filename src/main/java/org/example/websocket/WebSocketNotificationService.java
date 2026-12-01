package org.example.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.Session;

import org.example.dto.AuthenticatedUser;
import org.example.service.SessionService;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class WebSocketNotificationService {

    private static final Logger LOGGER = Logger.getLogger(WebSocketNotificationService.class.getName());
    private static final long SEND_TIMEOUT = 5000;

    @Inject
    private WebSocketSessionRegistry sessionRegistry;

    @Inject
    private SessionService sessionService;

    public void notifyUser(Long userId, NotificationMessage message) {
        broadcast(sessionRegistry.getUserSessions(userId), message);
    }

    public void notifyAll(NotificationMessage message) {
        broadcast(sessionRegistry.getAllSessions(), message);
    }

    public void notifyAdmins(NotificationMessage message) {
        broadcast(sessionRegistry.getAdminSessions(), message);
    }

    public void disconnectUser(Long userId) {
        for (Session session : sessionRegistry.getUserSessions(userId)) {
            closeSession(session, CloseReason.CloseCodes.VIOLATED_POLICY, "Account deleted");
        }
    }

    private void broadcast(List<Session> sessions, NotificationMessage message) {
        String json = message.toJson();

        for (Session session : sessions) {
            send(session, json);
        }
    }

    private void send(Session session, String json) {
        if (!session.isOpen()) {
            sessionRegistry.unregister(session);
            return;
        }

        if (!isAuthorized(session)) {
            closeSession(session, CloseReason.CloseCodes.VIOLATED_POLICY, "Authentication required");
            return;
        }

        try {
            session.getAsyncRemote().setSendTimeout(SEND_TIMEOUT);

            session.getAsyncRemote().sendText(json, result -> {
                if (!result.isOK()) {
                    LOGGER.log(Level.WARNING, "WebSocket send failed", result.getException());

                    closeSession(session, CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Send failed");
                }
            });
        } catch (RuntimeException e) {
            LOGGER.log(Level.WARNING, "WebSocket send failed", e);

            closeSession(session, CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Send failed");
        }
    }

    private boolean isAuthorized(Session session) {
        Object sessionAttribute = session.getUserProperties().get(WebSocketConfigurator.HTTP_SESSION_KEY);
        Object userAttribute = session.getUserProperties().get(NotificationEndpoint.USER_KEY);

        if (!(sessionAttribute instanceof HttpSession httpSession)) {
            return false;
        }

        if (!(userAttribute instanceof AuthenticatedUser connectedUser)) {
            return false;
        }

        return sessionService.getCurrentUser(httpSession)
                .map(connectedUser::equals)
                .orElse(false);
    }

    private void closeSession(Session session, CloseReason.CloseCode code, String reason) {
        sessionRegistry.unregister(session);

        try {
            if (session.isOpen()) {
                session.close(new CloseReason(code, reason));
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.log(Level.WARNING, "Failed to close WebSocket", e);
        }
    }
    public void disconnectHttpSession(String httpSessionId) {
        List<Session> sessions = sessionRegistry.getHttpSessionConnections(httpSessionId);

        for (Session session : sessions) {
            closeSession(
                    session,
                    CloseReason.CloseCodes.VIOLATED_POLICY,
                    "HTTP session expired"
            );
        }
    }
}
