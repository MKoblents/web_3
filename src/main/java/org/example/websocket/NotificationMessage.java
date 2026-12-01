package org.example.websocket;

import jakarta.json.Json;

public record NotificationMessage(NotificationType type) {

    public String toJson() {
        return Json.createObjectBuilder()
                .add("type", type.name())
                .build()
                .toString();
    }
}