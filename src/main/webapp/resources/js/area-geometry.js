const AREA_CENTER = 160;
const AREA_SCALE = 25;

function toSvgX(x) {
    return AREA_CENTER + x * AREA_SCALE;
}

function toSvgY(y) {
    return AREA_CENTER - y * AREA_SCALE;
}

function toMathX(x) {
    return (x - AREA_CENTER) / AREA_SCALE;
}

function toMathY(y) {
    return (AREA_CENTER - y) / AREA_SCALE;
}

function createSvgElement(tag, attributes = {}) {
    const element = document.createElementNS("http://www.w3.org/2000/svg", tag);

    for (const [name, value] of Object.entries(attributes)) {
        element.setAttribute(name, value);
    }

    return element;
}

function drawCoordinateGrid(grid, labels) {
    grid.replaceChildren();
    labels.replaceChildren();

    function label(text, x, y, anchor) {
        const element = createSvgElement("text", {x, y, "text-anchor": anchor});
        element.textContent = text;
        labels.append(element);
    }

    for (let i = -5; i <= 5; i++) {
        if (i === 0) {
            continue;
        }

        const x = toSvgX(i);
        const y = toSvgY(i);
        grid.append(
            createSvgElement("line", {x1: x, y1: 15, x2: x, y2: 305}),
            createSvgElement("line", {x1: 15, y1: y, x2: 305, y2: y})
        );
        label(i, x, AREA_CENTER + 15, "middle");
        label(i, AREA_CENTER - 9, y + 3, "end");
    }
    label("X", 305, 150, "start");
    label("Y", 170, 15, "start");
}

function setAreaShape(rectangle, triangle, circle, r) {
    const center = AREA_CENTER;
    const width = r * AREA_SCALE;
    const radius = width / 2;

    rectangle.setAttribute("x", center);
    rectangle.setAttribute("y", center - radius);
    rectangle.setAttribute("width", width);
    rectangle.setAttribute("height", radius);

    triangle.setAttribute("points", `${center - radius},${center} ${center},${center} ${center},${center + radius}`);
    circle.setAttribute("d", `M ${center} ${center} L ${center + radius} ${center} A ${radius} ${radius} 0 0 1 ${center} ${center + radius} Z`);
}

function setAreaTransform(group, dx, dy, angle) {
    const shiftX = dx * AREA_SCALE;
    const shiftY = -dy * AREA_SCALE;

    if (![shiftX, shiftY, angle].every(Number.isFinite)) {
        group.setAttribute("visibility", "hidden");
        return false;
    }

    group.setAttribute("transform", `translate(${shiftX} ${shiftY}) rotate(${-(angle % 360)} ${AREA_CENTER} ${AREA_CENTER})`);
    group.setAttribute("visibility", "visible");
    return true;
}
