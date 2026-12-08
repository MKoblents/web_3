function getCoordinateRules() {
    const config = document.getElementById("coordinateRules");

    return {
        minX: Number(config.dataset.minX),
        maxX: Number(config.dataset.maxX),
        yValues: config.dataset.yValues.split(",").map(Number),
        rValues: config.dataset.rValues.split(",").map(Number)
    };
}

function validateCoordinate(raw, type, rules) {
    const text = raw.trim();

    if (text === "") {
        return `Введите ${type}`;
    }

    const numberPattern = /^[+-]?(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?$/;

    if (!numberPattern.test(text)) {
        return `${type} должен быть числом`;
    }

    const value = Number(text);

    if (!Number.isFinite(value)) {
        return `${type} должен быть конечным числом`;
    }

    if (type === "X" && (value < rules.minX || value > rules.maxX)) {
        return `X должен быть от ${rules.minX} до ${rules.maxX}`;
    }

    if (type === "Y" && !rules.yValues.includes(value)) {
        return "Недопустимое значение Y";
    }

    if (type === "R" && !rules.rValues.includes(value)) {
        return "Недопустимое значение R";
    }

    return "";
}

function validateCheckForm() {
    const rules = getCoordinateRules();

    const xField = document.getElementById("checkForm:x");
    const xError = document.getElementById("xClientError");

    const ySelector = document.querySelector("#checkForm .y-selector");
    const yField = ySelector.querySelector('input[type="hidden"]');
    const yError = ySelector.querySelector(".y-client-error");
    const radius = document.querySelector("#checkForm .radius-button.selected");
    const radiusError = document.getElementById("radiusClientError");

    const xMessage = validateCoordinate(xField.value, "X", rules);
    const yMessage = validateCoordinate(yField.value, "Y", rules);
    const radiusMessage = validateCoordinate(radius?.value ?? "", "R", rules);

    xError.textContent = xMessage;
    yError.textContent = yMessage;
    radiusError.textContent = radiusMessage;

    xField.classList.toggle("invalid-input", xMessage !== "");
    ySelector.classList.toggle("invalid-input", yMessage !== "");

    xField.setAttribute("aria-invalid", String(xMessage !== ""));
    ySelector.setAttribute("aria-invalid", String(yMessage !== ""));

    return xMessage === "" && yMessage === "" && radiusMessage === "";
}
