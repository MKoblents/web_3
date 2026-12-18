{
    const form = document.getElementById("comparisonForm");
    const radiusInput = form?.querySelector("#r");
    const previews = [...(form?.querySelectorAll("[data-version-preview]") ?? [])].map((panel) => ({
        select: panel.querySelector("select"),
        svg: panel.querySelector("svg"),
        grid: panel.querySelector("[data-preview-grid]"),
        labels: panel.querySelector("[data-preview-labels]"),
        shape: panel.querySelector("[data-preview-shape]")
    }));

    function svgElement(tag, attributes) {
        const element = document.createElementNS("http://www.w3.org/2000/svg", tag);
        for (const [name, value] of Object.entries(attributes)) {
            element.setAttribute(name, value);
        }
        return element;
    }

    function drawGrid({grid, labels, svg}, scale) {
        const halfSize = svg.viewBox.baseVal.width / 2;
        const edge = halfSize - 18;
        const minimumStep = Math.max(1, 30 / scale);
        const magnitude = 10 ** Math.floor(Math.log10(minimumStep));
        const step = magnitude * [1, 2, 5, 10].find((factor) => factor >= minimumStep / magnitude);
        const tickCount = Math.floor((halfSize - 30) / (step * scale));
        const lines = [];
        const texts = [];

        for (let i = -tickCount; i <= tickCount; i++) {
            const value = i * step;
            if (i === 0 || !Number.isFinite(value)) {
                continue;
            }
            const position = value * scale;
            lines.push(svgElement("line", {x1: position, x2: position, y1: -edge, y2: edge}));
            lines.push(svgElement("line", {x1: -edge, x2: edge, y1: -position, y2: -position}));

            const xLabel = svgElement("text", {x: position, y: 16, "text-anchor": "middle"});
            const yLabel = svgElement("text", {x: -9, y: 4 - position, "text-anchor": "end"});
            const label = Math.abs(value) < 100_000 ? String(value) : value.toExponential(0);
            xLabel.textContent = label;
            yLabel.textContent = label;
            texts.push(xLabel, yLabel);
        }

        grid.replaceChildren(...lines);
        labels.replaceChildren(...texts);
    }

    function renderPreviews() {
        const radius = Number(radiusInput.value);
        const transforms = previews.map(({select}) => {
            const option = select.selectedOptions[0];
            if (!option?.value) {
                return null;
            }
            const {dx, dy, angle} = option.dataset;
            return {dx: Number(dx), dy: Number(dy), angle: Number(angle)};
        });
        const figureExtent = Math.hypot(radius, radius / 2);
        const extent = Math.max(5, ...transforms.filter(Boolean).map(({dx, dy}) =>
            Math.max(Math.abs(dx), Math.abs(dy)) + figureExtent
        ));

        for (const [index, preview] of previews.entries()) {
            const scale = (preview.svg.viewBox.baseVal.width / 2 - 32) / extent;
            drawGrid(preview, scale);
            const transform = transforms[index];
            if (!transform || radius <= 0) {
                preview.shape.setAttribute("visibility", "hidden");
                continue;
            }
            const {dx, dy, angle} = transform;
            preview.shape.setAttribute(
                "transform",
                `translate(${dx * scale} ${-dy * scale}) rotate(${-angle % 360}) scale(${radius * scale})`
            );
            preview.shape.removeAttribute("visibility");
        }
    }

    if (radiusInput && previews.length) {
        form.addEventListener("change", renderPreviews);
        renderPreviews();
    }
}

{
    const table = document.getElementById("comparisonPoints");
    let selected = null;

    table?.addEventListener("click", (event) => {
        const row = event.target.closest("tr[data-point-id]");
        if (!row || row === selected?.row) {
            return;
        }

        const marker = document.getElementById(row.dataset.pointId);
        const button = row.querySelector(".comparison-point-button");
        if (!marker || !button) {
            return;
        }

        if (selected) {
            selected.row.classList.remove("is-selected");
            selected.marker.classList.remove("is-selected");
            selected.button.setAttribute("aria-pressed", "false");
        }

        row.classList.add("is-selected");
        marker.classList.add("is-selected");
        marker.parentElement.append(marker);
        button.setAttribute("aria-pressed", "true");
        selected = {row, marker, button};
    });
}
