package org.example.websocket;

import jakarta.websocket.Session;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

final class NotificationOutbox {

    static final String SESSION_KEY = NotificationOutbox.class.getName();

    private final Set<String> pending = new LinkedHashSet<>();
    private boolean sending;

    synchronized void enqueue(Session session, String message, Consumer<Throwable> onFailure) {
        pending.add(message);
        if (!sending) {
            sendNext(session, onFailure);
        }
    }

    private void sendNext(Session session, Consumer<Throwable> onFailure) {
        if (pending.isEmpty() || !session.isOpen()) {
            pending.clear();
            sending = false;
            return;
        }

        var messages = pending.iterator();
        String message = messages.next();
        messages.remove();
        sending = true;

        try {
            session.getAsyncRemote().sendText(message, result -> {
                synchronized (this) {
                    if (result.isOK()) {
                        sendNext(session, onFailure);
                    } else {
                        fail(result.getException(), onFailure);
                    }
                }
            });
        } catch (RuntimeException e) {
            fail(e, onFailure);
        }
    }

    private void fail(Throwable error, Consumer<Throwable> onFailure) {
        pending.clear();
        sending = false;
        onFailure.accept(error);
    }
}
