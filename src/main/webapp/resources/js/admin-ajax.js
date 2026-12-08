let adminActionBusy = false;

const adminRefresh = createRefreshCoordinator(
    () => adminActionBusy,
    () => document.getElementById("editorForm")
        ? "adminNotificationForm:refreshEditor"
        : "adminNotificationForm:refresh",
    message => {
        document.getElementById("adminSyncError").textContent = message;
    }
);

function isAdminBusy() {
    return adminActionBusy || adminRefresh.isBusy();
}

document.addEventListener("app:notification", ({detail}) => {
    if (["DRAFT_UPDATED", "AREA_UPDATED", "RESYNC_REQUIRED"].includes(detail.type)) {
        adminRefresh.enqueue("areas");
    }
});

function handleAdminAjax(data) {
    if (data.status === "begin") {
        adminActionBusy = true;
        document.getElementById("adminAjaxError").textContent = "";
    } else if (data.status === "success") {
        try {
            initializeAreaPreview();
        } finally {
            finishAdminAction();
        }
    }
}

function finishAdminAction() {
    adminActionBusy = false;
    adminRefresh.process();
}

function handleAdminAjaxError() {
    document.getElementById("adminAjaxError").textContent = "Не удалось выполнить запрос.";
    finishAdminAction();
}

function handleAdminNotificationAjax(data) {
    if (data.status === "success") {
        adminRefresh.succeed();
    }
}

function handleAdminNotificationAjaxError() {
    adminRefresh.fail();
}
