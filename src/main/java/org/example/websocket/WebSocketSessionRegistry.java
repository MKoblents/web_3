package org.example.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.Session;

import org.example.dto.AuthenticatedUser;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class WebSocketSessionRegistry {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public void register(Session session) {
        sessions.put(session.getId(), session);
    }

    public void unregister(Session session) {
        if (session != null) {
            sessions.remove(session.getId(), session);
        }
    }

    public List<Session> getUserSessions(Long userId) {
        return sessions.values().stream()
                .filter(Session::isOpen)
                .filter(session -> {
                    AuthenticatedUser user = getUser(session);
                    return user != null && user.id().equals(userId);
                })
                .toList();
    }

    public List<Session> getAdminSessions() {
        return sessions.values().stream()
                .filter(Session::isOpen)
                .filter(session -> {
                    AuthenticatedUser user = getUser(session);
                    return user != null && user.isAdmin();
                })
                .toList();
    }

    public List<Session> getAllSessions() {
        return sessions.values().stream()
                .filter(Session::isOpen)
                .toList();
    }

    public int getConnectionCount() {
        return sessions.size();
    }

    private AuthenticatedUser getUser(Session session) {
        Object attribute = session.getUserProperties().get(NotificationEndpoint.USER_KEY);

        if (attribute instanceof AuthenticatedUser user) {
            return user;
        }

        return null;
    }
    public List<Session> getHttpSessionConnections(String httpSessionId) {
        return sessions.values().stream()
                .filter(Session::isOpen)
                .filter(session -> httpSessionId.equals(
                        session.getUserProperties().get(NotificationEndpoint.HTTP_SESSION_ID_KEY)))
                .toList();
    }
}