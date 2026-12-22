const PREVIEW_SVG_NS = "http://www.w3.org/2000/svg";
const PREVIEW_CENTER = 160;
const PREVIEW_SCALE = 25;

function createPreviewElement(tag, attributes = {}) {
    const element = document.createElementNS(PREVIEW_SVG_NS, tag);

    Object.entries(attributes).forEach(([name, value]) => {
        element.setAttribute(name, value);
    });

    return element;
}

function drawPreviewGrid() {
    const grid = document.getElementById("previewGrid");
    const labels = document.getElementById("previewLabels");

    if (!grid || !labels) {
        return;
    }

    grid.replaceChildren();
    labels.replaceChildren();

    for (let i = -5; i <= 5; i++) {
        const position = PREVIEW_CENTER + i * PREVIEW_SCALE;

        grid.appendChild(createPreviewElement("line", {
            x1: position,
            y1: 10,
            x2: position,
            y2: 310,
            class: "grid-line"
        }));

        grid.appendChild(createPreviewElement("line", {
            x1: 10,
            y1: position,
            x2: 310,
            y2: position,
            class: "grid-line"
        }));

        if (i === 0) {
            continue;
        }

        const xLabel = createPreviewElement("text", {
            x: position,
            y: PREVIEW_CENTER + 14,
            "text-anchor": "middle",
            class: "preview-label"
        });

        xLabel.textContent = i;
        labels.appendChild(xLabel);

        const yLabel = createPreviewElement("text", {
            x: PREVIEW_CENTER - 8,
            y: position + 4,
            "text-anchor": "end",
            class: "preview-label"
        });

        yLabel.textContent = -i;
        labels.appendChild(yLabel);
    }
}

function drawPreviewShape(group, r) {
    group.querySelector("path").setAttribute(
        "transform", `translate(${PREVIEW_CENTER} ${PREVIEW_CENTER}) scale(${r * PREVIEW_SCALE})`
    );
}

function readPreviewNumber(id) {
    const input = document.getElementById(id);

    if (!input || input.value.trim() === "") {
        return NaN;
    }

    return Number(input.value);
}

function updateAreaPreview() {
    const original = document.getElementById("previewOriginal");
    const transformed = document.getElementById("previewTransformed");
    const error = document.getElementById("previewError");

    if (!original || !transformed || !error) {
        return;
    }

    const dx = readPreviewNumber("editorForm:dx");
    const dy = readPreviewNumber("editorForm:dy");
    const angle = readPreviewNumber("editorForm:angle");
    const r = readPreviewNumber("previewRadius");

    if (!Number.isFinite(r) || r <= 0) {
        original.setAttribute("visibility", "hidden");
        transformed.setAttribute("visibility", "hidden");
        error.textContent = "Некорректное значение R";
        return;
    }

    drawPreviewShape(original, r);
    original.removeAttribute("visibility");

    if (![dx, dy, angle].every(Number.isFinite)) {
        transformed.setAttribute("visibility", "hidden");
        error.textContent = "Введите корректные параметры области";
        return;
    }

    const shiftX = dx * PREVIEW_SCALE;
    const shiftY = -dy * PREVIEW_SCALE;

    if (!Number.isFinite(shiftX) || !Number.isFinite(shiftY)) {
        transformed.setAttribute("visibility", "hidden");
        error.textContent = "Слишком большое смещение для предпросмотра";
        return;
    }

    const rotation = -(angle % 360);

    drawPreviewShape(transformed, r);

    transformed.setAttribute(
        "transform",
        `translate(${shiftX} ${shiftY}) rotate(${rotation} ${PREVIEW_CENTER} ${PREVIEW_CENTER})`
    );

    transformed.setAttribute("visibility", "visible");
    error.textContent = "";
}

function initializeAreaPreview() {
    if (!document.getElementById("areaPreview")) {
        return;
    }

    drawPreviewGrid();
    updateAreaPreview();
}


document.addEventListener("DOMContentLoaded", initializeAreaPreview);
