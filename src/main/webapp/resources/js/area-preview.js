function drawPreviewShape(group, r) {
    const rectangle = createSvgElement("rect");
    const triangle = createSvgElement("polygon");
    const circle = createSvgElement("path");
    setAreaShape(rectangle, triangle, circle, r);
    group.replaceChildren(rectangle, triangle, circle);
}

function readPreviewNumber(id) {
    const value = document.getElementById(id)?.value.trim();
    return value ? Number(value) : NaN;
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
    const maxShift = Number(document.querySelector(".draft-preview").dataset.maxShift);

    if (!Number.isFinite(r) || r <= 0) {
        original.replaceChildren();
        transformed.replaceChildren();
        error.textContent = "Некорректное значение R";
        return;
    }

    drawPreviewShape(original, r);

    if (![dx, dy, angle].every(Number.isFinite) || Math.abs(dx) > maxShift || Math.abs(dy) > maxShift) {
        transformed.setAttribute("visibility", "hidden");
        error.textContent = `Введите конечные параметры. Смещение по каждой оси: от −${maxShift} до ${maxShift}.`;
        return;
    }

    drawPreviewShape(transformed, r);
    setAreaTransform(transformed, dx, dy, angle);
    error.textContent = "";
}

function initializeAreaPreview() {
    if (!document.getElementById("areaPreview")) {
        return;
    }

    drawCoordinateGrid(document.getElementById("previewGrid"), document.getElementById("previewLabels"));
    updateAreaPreview();
}

document.addEventListener("DOMContentLoaded", initializeAreaPreview);
