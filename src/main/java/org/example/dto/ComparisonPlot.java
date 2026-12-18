package org.example.dto;

public record ComparisonPlot(
        int halfWidth,
        int halfHeight,
        double scale,
        String pathA,
        String pathB
) {
    public String viewBox() {
        return -halfWidth + " " + -halfHeight + " " + 2 * halfWidth + " " + 2 * halfHeight;
    }

    public double svgX(double x) {
        return x * scale;
    }

    public double svgY(double y) {
        return -y * scale;
    }
}
