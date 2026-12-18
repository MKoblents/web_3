package org.example.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

    public List<GridTick> ticks(int halfSize) {
        double minimumStep = Math.max(1, 30 / scale);
        double magnitude = Math.pow(10, Math.floor(Math.log10(minimumStep)));
        double ratio = minimumStep / magnitude;
        double step = magnitude * (ratio <= 1 ? 1 : ratio <= 2 ? 2 : ratio <= 5 ? 5 : 10);
        int count = (int) ((halfSize - 30) / (step * scale));
        List<GridTick> ticks = new ArrayList<>();
        for (int i = -count; i <= count; i++) {
            double coordinate = i * step;
            if (i != 0 && Double.isFinite(coordinate)) {
                String label = Math.abs(coordinate) < 100_000
                        ? Long.toString((long) coordinate)
                        : String.format(Locale.ROOT, "%.0e", coordinate);
                ticks.add(new GridTick(svgX(coordinate), label));
            }
        }
        return ticks;
    }

    public record GridTick(double position, String label) {
    }
}
