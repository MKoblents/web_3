let notificationSocket = null;
let reconnectTimer = null;
let reconnectDelay = 1000;
let notificationsStopped = false;

const INITIAL_RECONNECT_DELAY = 1000;
const MAX_RECONNECT_DELAY = 30000;

function connectNotifications() {
    const config = document.getElementById("notificationConfig");

    if (!config || notificationsStopped) {
        return;
    }

    if (notificationSocket &&
        (notificationSocket.readyState === WebSocket.OPEN ||
            notificationSocket.readyState === WebSocket.CONNECTING)) {
        return;
    }

    clearReconnectTimer();

    const protocol = location.protocol === "https:" ? "wss:" : "ws:";
    const contextPath = config.dataset.contextPath;
    const url = `${protocol}//${location.host}${contextPath}/ws/notifications`;

    const socket = new WebSocket(url);
    notificationSocket = socket;

    socket.onopen = () => {
        if (notificationSocket !== socket) {
            return;
        }

        console.log("WebSocket connected");

        reconnectDelay = INITIAL_RECONNECT_DELAY;

        dispatchNotification({
            type: "RESYNC_REQUIRED"
        });
    };

    socket.onmessage = event => {
        if (notificationSocket === socket) {
            handleNotification(event.data);
        }
    };

    socket.onclose = event => {
        if (notificationSocket !== socket) {
            return;
        }

        notificationSocket = null;

        console.log("WebSocket closed:", event.code, event.reason);

        if (event.code === 1008) {
            notificationsStopped = true;
            return;
        }

        scheduleReconnect();
    };

    socket.onerror = event => {
        console.error("WebSocket error:", event);
    };
}

function scheduleReconnect() {
    if (notificationsStopped || reconnectTimer !== null) {
        return;
    }

    const delay = reconnectDelay;

    reconnectDelay = Math.min(
        reconnectDelay * 2,
        MAX_RECONNECT_DELAY
    );

    console.log(`Reconnecting in ${delay} ms`);

    reconnectTimer = setTimeout(() => {
        reconnectTimer = null;
        connectNotifications();
    }, delay);
}

function clearReconnectTimer() {
    if (reconnectTimer !== null) {
        clearTimeout(reconnectTimer);
        reconnectTimer = null;
    }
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

    dispatchNotification(message);
}

function dispatchNotification(message) {
    document.dispatchEvent(new CustomEvent("app:notification", {
        detail: message
    }));
}

function disconnectNotifications() {
    notificationsStopped = true;

    clearReconnectTimer();

    if (notificationSocket) {
        const socket = notificationSocket;
        notificationSocket = null;
        socket.close();
    }
}

document.addEventListener("DOMContentLoaded", connectNotifications);

window.addEventListener("pagehide", disconnectNotifications);

window.addEventListener("pageshow", event => {
    if (event.persisted) {
        notificationsStopped = false;
    }

    connectNotifications();
});

window.addEventListener("online", () => {
    if (!notificationsStopped) {
        connectNotifications();
    }
});