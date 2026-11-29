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
    const button = document.querySelector(
        "#checkForm .radius-button.selected"
    );

    return button ? Number(button.value) : NaN;
}

function drawArea() {
    const r = getSelectedRadius();
    const rules = getCoordinateRules();

    if (!rules.rValues.includes(r)) {
        return;
    }

    const radius = r * SCALE / 2;

    const rectangle = document.getElementById("areaRectangle");
    const triangle = document.getElementById("areaTriangle");
    const circle = document.getElementById("areaCircle");

    rectangle.setAttribute("x", CENTER_X);
    rectangle.setAttribute("y", CENTER_Y - radius);
    rectangle.setAttribute("width", r * SCALE);
    rectangle.setAttribute("height", radius);

    triangle.setAttribute("points", [
        `${CENTER_X - radius},${CENTER_Y}`,
        `${CENTER_X},${CENTER_Y}`,
        `${CENTER_X},${CENTER_Y + radius}`
    ].join(" "));

    circle.setAttribute("d", [
        `M ${CENTER_X} ${CENTER_Y}`,
        `L ${CENTER_X + radius} ${CENTER_Y}`,
        `A ${radius} ${radius} 0 0 1 ${CENTER_X} ${CENTER_Y + radius}`,
        "Z"
    ].join(" "));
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
    const marker = document.getElementById("checkedPoint");
    const result = document.getElementById("graphResult");

    if (!result || result.dataset.available !== "true") {
        marker.setAttribute("visibility", "hidden");
        return;
    }

    const x = Number(result.dataset.x);
    const y = Number(result.dataset.y);
    const r = Number(result.dataset.r);

    if (r !== getSelectedRadius()) {
        marker.setAttribute("visibility", "hidden");
        return;
    }

    marker.setAttribute("cx", toSvgX(x));
    marker.setAttribute("cy", toSvgY(y));

    marker.setAttribute(
        "fill",
        result.dataset.hit === "true" ? "#16a34a" : "#dc2626"
    );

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
    const container = document.getElementById("historyPoints");
    const history = document.querySelectorAll(
        "#historyData .history-point"
    );

    const radius = getSelectedRadius();

    container.replaceChildren();

    for (const point of history) {
        const x = Number(point.dataset.x);
        const y = Number(point.dataset.y);
        const r = Number(point.dataset.r);

        if (r !== radius) {
            continue;
        }

        const marker = createSvgElement("circle", {
            cx: toSvgX(x),
            cy: toSvgY(y),
            r: 3,
            fill: point.dataset.hit === "true"
                ? "#16a34a"
                : "#dc2626",
            class: "history-marker"
        });

        container.appendChild(marker);
    }
}

document.addEventListener("DOMContentLoaded", initializeGraph);