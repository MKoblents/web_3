const SVG_NS = "http://www.w3.org/2000/svg";

const CENTER_X = 160;
const CENTER_Y = 160;
const SCALE = 25;

function toSvgX(x) {
    return CENTER_X + x * SCALE;
}

function toSvgY(y) {
    return CENTER_Y - y * SCALE;
}

function toMathX(x) {
    return (x - CENTER_X) / SCALE;
}

function toMathY(y) {
    return (CENTER_Y - y) / SCALE;
}

function createSvgElement(tag, attributes) {
    const element = document.createElementNS(SVG_NS, tag);

    for (const [name, value] of Object.entries(attributes)) {
        element.setAttribute(name, value);
    }

    return element;
}

function drawGrid() {
    const grid = document.getElementById("graphGrid");
    const labels = document.getElementById("graphLabels");

    grid.replaceChildren();
    labels.replaceChildren();

    for (let i = -5; i <= 5; i++) {
        if (i === 0) {
            continue;
        }

        const x = toSvgX(i);
        const y = toSvgY(i);

        grid.appendChild(createSvgElement("line", {
            x1: x,
            y1: 15,
            x2: x,
            y2: 305
        }));

        grid.appendChild(createSvgElement("line", {
            x1: 15,
            y1: y,
            x2: 305,
            y2: y
        }));

        const xLabel = createSvgElement("text", {
            x: x,
            y: CENTER_Y + 15,
            "text-anchor": "middle"
        });

        xLabel.textContent = i;

        const yLabel = createSvgElement("text", {
            x: CENTER_X - 9,
            y: y + 3,
            "text-anchor": "end"
        });

        yLabel.textContent = i;

        labels.appendChild(xLabel);
        labels.appendChild(yLabel);
    }

    const xAxis = createSvgElement("text", {
        x: 305,
        y: 150
    });

    xAxis.textContent = "X";

    const yAxis = createSvgElement("text", {
        x: 170,
        y: 15
    });

    yAxis.textContent = "Y";

    labels.appendChild(xAxis);
    labels.appendChild(yAxis);
}

function getSelectedRadius() {
    const radio = document.querySelector("#checkForm .radius-options input:checked");
    return radio ? Number(radio.value) : NaN;
}

function drawArea() {
    const r = getDisplayedRadius();
    const rules = getCoordinateRules();
    const outline = document.getElementById("areaOutline");

    if (!rules.rValues.includes(r)) {
        outline.setAttribute("visibility", "hidden");
        return;
    }

    outline.removeAttribute("visibility");
    outline.setAttribute("transform", `translate(${CENTER_X} ${CENTER_Y}) scale(${r * SCALE})`);
    applyAreaTransform();
}

function nearestAllowedX(x, values) {
    return values.reduce((nearest, current) => {
        return Math.abs(current - x) < Math.abs(nearest - x)
            ? current
            : nearest;
    });
}

function handleGraphClick(event) {
    if (isHistoryMode()) {
        return;
    }
    const error = document.getElementById("graphError");
    const submit = document.getElementById("checkForm:submit");

    error.textContent = "";

    if (ajaxBusy || submit.disabled) {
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

    if (rawY <= rules.minY || rawY >= rules.maxY) {
        error.textContent = `Y должен быть строго между ${rules.minY} и ${rules.maxY}`;
        return;
    }

    const x = nearestAllowedX(rawX, rules.xValues);
    const roundedY = Number(rawY.toFixed(6));
    setSelectedX(x);
    document.getElementById("checkForm:y").value =
        roundedY > rules.minY && roundedY < rules.maxY ? roundedY : rawY;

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
    const radius = getSelectedRadius();

    if (!transform || !Number.isFinite(radius)) {
        return;
    }

    if (result.dataset.areaId !== transform.id) {
        return;
    }

    if (Number(result.dataset.r) !== radius) {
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

    drawGrid();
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
    const r = getSelectedRadius();

    if (!transform || !Number.isFinite(r)) {
        return;
    }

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

    const shiftX = transform.dx * SCALE;
    const shiftY = -transform.dy * SCALE;
    const rotation = -(transform.angle % 360);

    if (!Number.isFinite(shiftX) || !Number.isFinite(shiftY)) {
        shapes.setAttribute("visibility", "hidden");
        return;
    }

    shapes.setAttribute(
        "transform",
        `translate(${shiftX} ${shiftY}) rotate(${rotation} ${CENTER_X} ${CENTER_Y})`
    );

    shapes.setAttribute("visibility", "visible");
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

    return getSelectedRadius();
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
