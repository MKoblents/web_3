let checkActionBusy = false;

const checkRefresh = createRefreshCoordinator(
    () => checkActionBusy,
    job => job === "area" ? "notificationForm:refreshArea" : "notificationForm:refreshHistory",
    message => {
        document.getElementById("syncError").textContent = message;
    }
);

function isCheckBusy() {
    return checkActionBusy || checkRefresh.isBusy();
}

function setCheckLoading(loading) {
    document.getElementById("ajaxLoading").hidden = !loading;
    const button = document.getElementById("checkForm:submit");
    if (button) {
        button.disabled = loading;
    }
}

function redrawCheck(refreshPoints = false) {
    initializeYSelectors();
    refreshAreaOptions();
    drawArea();
    loadGraphPoints(refreshPoints);
    drawCheckedPoint();
}

function refreshAreaOptions() {
    const select = document.getElementById("historyFilterForm:areaVersion");
    const selected = select.value;
    const existing = new Set(Array.from(select.options, option => option.value));
    for (const marker of document.querySelectorAll("#historyData [data-filter-area-id]")) {
        const {filterAreaId, filterAreaVersion} = marker.dataset;
        if (!existing.has(filterAreaId)) {
            select.add(new Option(`Версия №${filterAreaVersion}`, filterAreaId), 1);
        }
    }
    select.value = selected;
}

function handleCheckAjax(data) {
    const singleCheck = data.source?.id === "checkForm:submit";
    if (data.status === "begin") {
        if (singleCheck) {
            const status = document.getElementById("batchUploadStatus");
            if (status.classList.contains("success-message")) {
                status.textContent = "";
                status.classList.remove("success-message");
            }
        }
        checkActionBusy = true;
        document.getElementById("ajaxError").textContent = "";
        setCheckLoading(true);
    } else if (data.status === "success") {
        try {
            redrawCheck(singleCheck);
        } finally {
            finishCheckAction();
        }
    }
}

function finishCheckAction() {
    checkActionBusy = false;
    setCheckLoading(false);
    checkRefresh.process();
}

function handleAjaxError() {
    document.getElementById("ajaxError").textContent = "Не удалось выполнить запрос.";
    finishCheckAction();
}

function handleNotificationAjax(data) {
    if (data.status === "success") {
        try {
            redrawCheck(data.source?.id === "notificationForm:refreshHistory");
        } finally {
            checkRefresh.succeed();
        }
    }
}

function handleNotificationAjaxError() {
    checkRefresh.fail();
}

document.addEventListener("app:notification", ({detail}) => {
    switch (detail.type) {
        case "HISTORY_UPDATED":
            checkRefresh.enqueue("history");
            break;
        case "AREA_UPDATED":
            checkRefresh.enqueue("area", "history");
            break;
        case "RESYNC_REQUIRED":
            checkRefresh.enqueue("area", "history");
            break;
    }
});
