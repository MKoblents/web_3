function getSelectedRadius() {
    const button = document.querySelector(
        "#checkForm .radius-button.selected"
    );

    return button ? Number(button.value) : NaN;
}

function drawArea() {
    const r = getDisplayedRadius();
    const rules = getCoordinateRules();

    if (!rules.rValues.includes(r)) {
        return;
    }

    setAreaShape(document.getElementById("areaRectangle"),
        document.getElementById("areaTriangle"), document.getElementById("areaCircle"), r);
    applyAreaTransform();
}

function nearestAllowedY(y, values) {
    return values.reduce((nearest, current) => {
        return Math.abs(current - y) < Math.abs(nearest - y)
            ? current
            : nearest;
    });
}

function setSelectedY(y) {
    const selector = document.querySelector("#checkForm .y-selector");
    const checkboxes = selector.querySelectorAll(".y-checkbox");

    for (const checkbox of checkboxes) {
        if (Number(checkbox.value) === y) {
            checkbox.checked = true;
            selectY(checkbox);
            return;
        }
    }
}

function handleGraphClick(event) {
    if (isHistoryMode()) {
        return;
    }
    const error = document.getElementById("graphError");
    const submit = document.getElementById("checkForm:submit");

    error.textContent = "";

    if (isCheckBusy() || submit.disabled) {
        return;
    }

    const rules = getCoordinateRules();
    const r = getSelectedRadius();

    if (!rules.rValues.includes(r)) {
        error.textContent = "Выберите допустимый R";
        return;
    }

    const svg = document.getElementById("areaGraph");
    const matrix = svg.getScreenCTM();

    if (!matrix) {
        return;
    }

    const point = svg.createSVGPoint();

    point.x = event.clientX;
    point.y = event.clientY;

    const local = point.matrixTransform(matrix.inverse());

    const rawX = toMathX(local.x);
    const rawY = toMathY(local.y);

    if (rawX < rules.minX || rawX > rules.maxX) {
        error.textContent = "X находится вне допустимого диапазона";
        return;
    }

    const x = Number(rawX.toFixed(3));
    const y = nearestAllowedY(rawY, rules.yValues);

    document.getElementById("checkForm:x").value = x;

    setSelectedY(y);

    submit.click();
}

function drawCheckedPoint() {
    if (isHistoryMode()) {
        drawHistoricalPoint();
        return;
    }
    const marker = document.getElementById("checkedPoint");
    const result = document.getElementById("graphResult");

    if (!marker) {
        return;
    }

    marker.setAttribute("visibility", "hidden");

    if (!result || result.dataset.available !== "true") {
        return;
    }

    const transform = getCurrentAreaTransform();
    const radiusButton = document.querySelector(
        "#checkForm .radius-button.selected"
    );

    if (!transform || !radiusButton) {
        return;
    }

    if (result.dataset.areaId !== transform.id) {
        return;
    }

    if (Number(result.dataset.r) !== Number(radiusButton.value)) {
        return;
    }

    const x = Number(result.dataset.x);
    const y = Number(result.dataset.y);
    const hit = result.dataset.hit === "true";

    marker.setAttribute("cx", toSvgX(x));
    marker.setAttribute("cy", toSvgY(y));
    marker.setAttribute("fill", hit ? "#16a34a" : "#dc2626");
    marker.setAttribute("visibility", "visible");
}
function initializeGraph() {
    const svg = document.getElementById("areaGraph");

    if (!svg) {
        return;
    }

    drawCoordinateGrid(document.getElementById("graphGrid"), document.getElementById("graphLabels"));
    drawArea();
    drawHistoryPoints();
    drawCheckedPoint();

    svg.addEventListener("click", handleGraphClick);
}
function drawHistoryPoints() {
    const group = document.getElementById("historyPoints");

    if (!group) {
        return;
    }

    group.replaceChildren();
    if (isHistoryMode()) {
        return;
    }

    const transform = getCurrentAreaTransform();
    const radiusButton = document.querySelector(
        "#checkForm .radius-button.selected"
    );

    if (!transform || !radiusButton) {
        return;
    }

    const r = Number(radiusButton.value);

    const points = document.querySelectorAll(
        "#historyData .history-point"
    );

    points.forEach(point => {
        if (point.dataset.areaId !== transform.id) {
            return;
        }

        if (Number(point.dataset.r) !== r) {
            return;
        }

        const x = Number(point.dataset.x);
        const y = Number(point.dataset.y);
        const hit = point.dataset.hit === "true";

        const marker = createSvgElement("circle", {
            cx: toSvgX(x),
            cy: toSvgY(y),
            r: 3,
            fill: hit ? "#16a34a" : "#dc2626"
        });

        group.appendChild(marker);
    });
}
function getCurrentAreaTransform() {
    const element = document.getElementById("currentAreaData");

    if (!element) {
        return null;
    }

    const dx = Number(element.dataset.dx);
    const dy = Number(element.dataset.dy);
    const angle = Number(element.dataset.angle);

    if (![dx, dy, angle].every(Number.isFinite)) {
        return null;
    }

    return {
        id: element.dataset.id,
        version: element.dataset.version,
        dx: dx,
        dy: dy,
        angle: angle
    };
}
function applyAreaTransform() {
    const shapes = document.getElementById("areaShapes");

    if (!shapes) {
        return;
    }

    const transform = getCurrentAreaTransform();

    if (!transform) {
        shapes.setAttribute("visibility", "hidden");
        return;
    }

    setAreaTransform(shapes, transform.dx, transform.dy, transform.angle);
}
function isHistoryMode() {
    const element = document.getElementById("currentAreaData");

    return element?.dataset.historyMode === "true";
}
function getDisplayedRadius() {
    if (isHistoryMode()) {
        const element = document.getElementById("currentAreaData");

        return Number(element.dataset.r);
    }

    const button = document.querySelector(
        "#checkForm .radius-button.selected"
    );

    return button ? Number(button.value) : NaN;
}
function drawHistoricalPoint() {
    const marker = document.getElementById("checkedPoint");
    const result = document.getElementById("historicalResultData");

    if (!marker) {
        return;
    }

    marker.setAttribute("visibility", "hidden");

    if (!result) {
        return;
    }

    const x = Number(result.dataset.x);
    const y = Number(result.dataset.y);
    const hit = result.dataset.hit === "true";

    marker.setAttribute("cx", toSvgX(x));
    marker.setAttribute("cy", toSvgY(y));
    marker.setAttribute("fill", hit ? "#16a34a" : "#dc2626");
    marker.setAttribute("visibility", "visible");
}
document.addEventListener("DOMContentLoaded", initializeGraph);
