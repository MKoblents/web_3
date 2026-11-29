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

    const fields = [
        ["X", "checkForm:x", "xClientError"],
        ["Y", "checkForm:y", "yClientError"]
    ];

    let valid = true;

    for (const [type, fieldId, errorId] of fields) {
        const field = document.getElementById(fieldId);
        const errorElement = document.getElementById(errorId);

        const message = validateCoordinate(field.value, type, rules);

        errorElement.textContent = message;
        field.classList.toggle("invalid-input", message !== "");
        field.setAttribute("aria-invalid", String(message !== ""));

        if (message !== "") {
            valid = false;
        }
    }

    if (!valid) {
        const result = document.getElementById("checkForm:result");

        if (result) {
            result.textContent = "";
        }
    }

    return valid;
}