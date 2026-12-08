package org.example.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import jakarta.websocket.CloseReason;
import jakarta.websocket.Session;

import org.example.dto.AuthenticatedUser;
import org.example.service.SessionService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class WebSocketNotificationService {

    private static final Logger LOGGER = Logger.getLogger(WebSocketNotificationService.class.getName());

    @Inject
    private WebSocketSessionRegistry sessionRegistry;

    @Inject
    private SessionService sessionService;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void notifyUser(Long userId, NotificationMessage message) {
        broadcast(sessionRegistry.getUserSessions(userId), message, false);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void notifyAll(NotificationMessage message) {
        broadcast(sessionRegistry.getAllSessions(), message, false);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void notifyAdmins(NotificationMessage message) {
        broadcast(sessionRegistry.getAllSessions(), message, true);
    }

    public void disconnectUser(Long userId) {
        for (Session session : sessionRegistry.getUserSessions(userId)) {
            closeSession(session, CloseReason.CloseCodes.VIOLATED_POLICY, "Account deleted");
        }
    }

    private void broadcast(List<Session> sessions, NotificationMessage message, boolean adminOnly) {
        String json = message.toJson();
        Map<Long, Optional<AuthenticatedUser>> principals = new HashMap<>();

        for (Session session : sessions) {
            if (!session.isOpen()) {
                sessionRegistry.unregister(session);
                continue;
            }
            Long userId = getConnectedUserId(session);
            Optional<AuthenticatedUser> principal = userId == null ? Optional.empty()
                    : principals.computeIfAbsent(userId, sessionService::findCurrentUser);
            if (principal.isEmpty()) {
                closeSession(session, CloseReason.CloseCodes.VIOLATED_POLICY, "Authentication required");
            } else if (!adminOnly || principal.get().isAdmin()) {
                send(session, json);
            }
        }
    }

    private void send(Session session, String json) {
        var outbox = (NotificationOutbox) session.getUserProperties().get(NotificationOutbox.SESSION_KEY);
        outbox.enqueue(session, json, error -> {
            LOGGER.log(Level.WARNING, "WebSocket send failed", error);
            closeSession(session, CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Send failed");
        });
    }

    private Long getConnectedUserId(Session session) {
        Object sessionAttribute = session.getUserProperties().get(WebSocketConfigurator.HTTP_SESSION_KEY);
        Object userAttribute = session.getUserProperties().get(NotificationEndpoint.USER_KEY);

        if (!(sessionAttribute instanceof HttpSession httpSession)) {
            return null;
        }

        if (!(userAttribute instanceof AuthenticatedUser connectedUser)) {
            return null;
        }

        return connectedUser.id().equals(sessionService.getSessionUserId(httpSession)) ? connectedUser.id() : null;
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
