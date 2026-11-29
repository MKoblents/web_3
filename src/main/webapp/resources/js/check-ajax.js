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
            setAjaxError("");
            setCheckLoading(true);
            break;

        case "success":
            initializeYSelectors();
            setCheckLoading(false);
            break;
    }
}

function handleRadiusAjax(data) {
    if (data.status === "begin") {
        setAjaxError("");
    }

    if (data.status === "success") {
        setAjaxError("");
    }
}

function handleAjaxError(data) {
    setCheckLoading(false);

    setAjaxError(
        "Не удалось выполнить запрос. Попробуйте ещё раз."
    );

    console.error("Faces AJAX error:", data);
}