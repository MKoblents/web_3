let ajaxBusy = false;
let historyRefreshPending = false;
let areaRefreshPending = false;
let notificationAjaxBusy = false;
let notificationRefreshTimer = null;

document.addEventListener("DOMContentLoaded", () => {
    const ajax = window.faces?.ajax ?? window.jsf?.ajax;
    ajax?.addOnEvent(({status}) => {
        if (status === "success") {
            formatLocalTimes();
            synchronizeXSelection();
        }
    });
});

function setCheckLoading(loading) {
    const indicator = document.getElementById("ajaxLoading");
    const button = document.getElementById("checkForm:submit");

    if (indicator) {
        indicator.hidden = !loading;
    }

    if (button) {
        button.disabled = loading;
    }
}

function setAjaxError(message) {
    const error = document.getElementById("ajaxError");

    if (error) {
        error.textContent = message;
    }
}

function handleCheckAjax(data) {
    switch (data.status) {
        case "begin":
            ajaxBusy = true;
            setAjaxError("");
            setCheckLoading(true);
            break;

        case "success":
            drawArea();
            drawHistoryPoints();
            drawCheckedPoint();

            ajaxBusy = false;
            setCheckLoading(false);
            break;
    }
}

function handleRadiusAjax(data) {
    switch (data.status) {
        case "begin":
            ajaxBusy = true;
            setAjaxError("");
            setCheckLoading(true);
            break;

        case "success":
            document.getElementById("rClientError").textContent = "";
            drawArea();
            drawHistoryPoints();
            drawCheckedPoint();

            ajaxBusy = false;
            setCheckLoading(false);
            break;
    }
}
function handleHistoryViewAjax(data) {
    if (data.status === "begin") {
        ajaxBusy = true;
        setAjaxError("");
        setCheckLoading(true);
    }

    if (data.status === "success") {
        try {
            drawArea();
            drawHistoryPoints();
            drawCheckedPoint();
        } finally {
            ajaxBusy = false;
            setCheckLoading(false);
        }
    }
}

function handleAjaxError(data) {
    ajaxBusy = false;
    setCheckLoading(false);

    setAjaxError("Не удалось выполнить запрос.");

    console.error("Status:", data.status);
    console.error("Error name:", data.errorName);
    console.error("Error message:", data.errorMessage);
    console.error("Response:", data.responseText);
}
function handleHistoryAjax(data) {
    if (data.status === "begin") {
        ajaxBusy = true;
        setAjaxError("");
        setCheckLoading(true);
    }

    if (data.status === "success") {
        try {
            drawHistoryPoints();
            drawCheckedPoint();
        } finally {
            ajaxBusy = false;
            setCheckLoading(false);
        }
    }
}
document.addEventListener("app:notification", event => {
    const message = event.detail;

    switch (message.type) {
        case "HISTORY_UPDATED":
            historyRefreshPending = true;
            break;

        case "AREA_UPDATED":
            areaRefreshPending = true;
            break;

        case "RESYNC_REQUIRED":
            historyRefreshPending = true;
            areaRefreshPending = true;
            break;

        default:
            return;
    }

    processPendingNotifications();
});
function processPendingNotifications() {
    if (!areaRefreshPending && !historyRefreshPending) {
        return;
    }

    if (ajaxBusy || notificationAjaxBusy) {
        scheduleNotificationRefresh();
        return;
    }

    if (areaRefreshPending) {
        const button = document.getElementById("notificationForm:refreshArea");

        if (button) {
            areaRefreshPending = false;
            notificationAjaxBusy = true;
            button.click();
            return;
        }
    }

    if (historyRefreshPending) {
        const button = document.getElementById("notificationForm:refreshHistory");

        if (button) {
            historyRefreshPending = false;
            notificationAjaxBusy = true;
            button.click();
        }
    }
}
function scheduleNotificationRefresh() {
    if (notificationRefreshTimer !== null) {
        return;
    }

    notificationRefreshTimer = setTimeout(() => {
        notificationRefreshTimer = null;
        processPendingNotifications();
    }, 100);
}
function handleNotificationAjax(data) {
    if (data.status === "begin") {
        ajaxBusy = true;
    }

    if (data.status === "success") {
        try {
            drawArea();
            drawHistoryPoints();
            drawCheckedPoint();
        } finally {
            ajaxBusy = false;
            notificationAjaxBusy = false;

            processPendingNotifications();
        }
    }
}
function handleNotificationAjaxError(data) {
    ajaxBusy = false;
    notificationAjaxBusy = false;

    console.error("Notification AJAX error:", data);

    setAjaxError("Не удалось автоматически обновить данные");

    processPendingNotifications();
}
