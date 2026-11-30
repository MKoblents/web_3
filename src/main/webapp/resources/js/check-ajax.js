let ajaxBusy = false;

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
            initializeYSelectors();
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
            initializeYSelectors();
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