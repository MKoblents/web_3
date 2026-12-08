package org.example.listener;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionIdListener;
import jakarta.servlet.http.HttpSessionListener;

import org.example.websocket.WebSocketNotificationService;

@WebListener
public class SessionLifecycleListener implements HttpSessionListener, HttpSessionIdListener {

    @Inject
    private WebSocketNotificationService notificationService;

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        String sessionId = event.getSession().getId();

        notificationService.disconnectHttpSession(sessionId);
    }

    @Override
    public void sessionIdChanged(HttpSessionEvent event, String oldSessionId) {
        notificationService.disconnectHttpSession(oldSessionId);
    }
}
