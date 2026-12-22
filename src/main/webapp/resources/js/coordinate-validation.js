function getCoordinateRules() {
    const config = document.getElementById("coordinateRules");

    return {
        xValues: config.dataset.xValues.split(",").map(Number),
        minY: Number(config.dataset.minY),
        maxY: Number(config.dataset.maxY),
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

    if (type === "X" && !rules.xValues.includes(value)) {
        return "Выберите допустимое значение X";
    }

    if (type === "Y" && (value <= rules.minY || value >= rules.maxY)) {
        return `Y должен быть строго между ${rules.minY} и ${rules.maxY}`;
    }

    if (type === "R" && !rules.rValues.includes(value)) {
        return "Недопустимое значение R";
    }

    return "";
}

function validateCheckForm() {
    const rules = getCoordinateRules();
    const xField = document.getElementById("checkForm:x");
    const yField = document.getElementById("checkForm:y");
    const radius = document.querySelector("#checkForm .radius-options input:checked");

    const xMessage = validateCoordinate(xField.value, "X", rules);
    const yMessage = validateCoordinate(yField.value, "Y", rules);
    const rMessage = validateCoordinate(radius?.value ?? "", "R", rules);

    document.getElementById("xClientError").textContent = xMessage;
    document.getElementById("yClientError").textContent = yMessage;
    document.getElementById("rClientError").textContent = rMessage;
    document.getElementById("xOptions").setAttribute("aria-invalid", String(xMessage !== ""));
    yField.classList.toggle("invalid-input", yMessage !== "");
    yField.setAttribute("aria-invalid", String(yMessage !== ""));

    const valid = xMessage === "" && yMessage === "" && rMessage === "";

    if (!valid) {
        const result = document.getElementById("checkForm:result");

        if (result) {
            result.textContent = "";
        }
    }

    return valid;
}

function synchronizeXSelection() {
    const xField = document.getElementById("checkForm:x");
    for (const button of document.querySelectorAll("#xOptions .x-option")) {
        const selected = xField.value !== "" && Number(xField.value) === Number(button.value);
        button.setAttribute("aria-pressed", String(selected));
    }
}

function setSelectedX(value) {
    const xField = document.getElementById("checkForm:x");
    if (!xField) {
        return;
    }
    xField.value = value;
    document.getElementById("xClientError").textContent = "";
    document.getElementById("xOptions").removeAttribute("aria-invalid");
    synchronizeXSelection();
}

document.addEventListener("DOMContentLoaded", synchronizeXSelection);
