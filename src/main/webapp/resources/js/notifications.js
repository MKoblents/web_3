let notificationSocket = null;

function connectNotifications() {
    const config = document.getElementById("notificationConfig");

    if (!config) {
        return;
    }

    if (notificationSocket &&
        (notificationSocket.readyState === WebSocket.OPEN ||
            notificationSocket.readyState === WebSocket.CONNECTING)) {
        return;
    }

    const protocol = location.protocol === "https:" ? "wss:" : "ws:";
    const contextPath = config.dataset.contextPath;
    const url = `${protocol}//${location.host}${contextPath}/ws/notifications`;

    const socket = new WebSocket(url);
    notificationSocket = socket;

    socket.onopen = () => {
        console.log("WebSocket connected");
    };

    socket.onmessage = event => {
        handleNotification(event.data);
    };

    socket.onclose = event => {
        console.log("WebSocket closed:", event.code, event.reason);

        if (notificationSocket === socket) {
            notificationSocket = null;
        }
    };

    socket.onerror = event => {
        console.error("WebSocket error:", event);
    };
}

function handleNotification(data) {
    let message;

    try {
        message = JSON.parse(data);
    } catch (error) {
        console.error("Invalid notification:", error);
        return;
    }

    if (!message || typeof message.type !== "string") {
        return;
    }

    console.log("Notification received:", message);

    document.dispatchEvent(new CustomEvent("app:notification", {
        detail: message
    }));
}

function disconnectNotifications() {
    if (notificationSocket) {
        notificationSocket.close();
        notificationSocket = null;
    }
}

document.addEventListener("DOMContentLoaded", connectNotifications);

window.addEventListener("pagehide", disconnectNotifications);

window.addEventListener("pageshow", connectNotifications);