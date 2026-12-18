let adminAjaxBusy = false;
let adminRefreshPending = false;
let adminRefreshTimer = null;

document.addEventListener("app:notification", event => {
    const type = event.detail.type;

    if (type === "DRAFT_UPDATED" ||
        type === "AREA_UPDATED" ||
        type === "RESYNC_REQUIRED") {

        adminRefreshPending = true;

        processAdminRefresh();
    }
});

function processAdminRefresh() {
    if (!adminRefreshPending) {
        return;
    }

    if (adminAjaxBusy) {
        scheduleAdminRefresh();
        return;
    }

    const editor = document.getElementById("editorForm");

    const buttonId = editor
        ? "adminNotificationForm:refreshEditor"
        : "adminNotificationForm:refresh";

    const button = document.getElementById(buttonId);

    if (!button) {
        return;
    }

    adminRefreshPending = false;
    adminAjaxBusy = true;

    button.click();
}

function scheduleAdminRefresh() {
    if (adminRefreshTimer !== null) {
        return;
    }

    adminRefreshTimer = setTimeout(() => {
        adminRefreshTimer = null;
        processAdminRefresh();
    }, 100);
}

function handleAdminAjax(data) {
    if (data.status === "begin") {
        adminAjaxBusy = true;
    }

    if (data.status === "success") {
        try {
            initializeAreaPreview();
            formatLocalTimes();
        } finally {
            adminAjaxBusy = false;
            processAdminRefresh();
        }
    }
}

function handleAdminNotificationAjax(data) {
    if (data.status === "success") {
        formatLocalTimes();
        adminAjaxBusy = false;
        processAdminRefresh();
    }
}

function handleAdminAjaxError(data) {
    console.error("Admin AJAX error:", data);

    adminAjaxBusy = false;

    processAdminRefresh();
}
