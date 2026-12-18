package org.example.logic;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.dto.ComparisonPlot;
import org.example.models.AreaTransform;
import org.example.models.Point;
import org.example.validation.CoordinateRules;

import java.util.List;

@ApplicationScoped
public class ComparisonPlotBuilder {

    private static final int HALF_WIDTH = 210;
    private static final int HALF_HEIGHT = 210;
    private static final int PADDING = 32;

    @Inject
    private CoordinateTransformer transformer;

    public ComparisonPlot build(double r, AreaTransform areaA, AreaTransform areaB) {
        double radius = r / 2;
        double figureExtent = Math.hypot(r, radius);
        double extentX = Math.max(
                Math.max(-CoordinateRules.MIN_X, CoordinateRules.MAX_X),
                Math.max(Math.abs(areaA.dx()), Math.abs(areaB.dx())) + figureExtent
        );
        double extentY = Math.max(
                CoordinateRules.Y_VALUES.stream().mapToDouble(Math::abs).max().orElseThrow(),
                Math.max(Math.abs(areaA.dy()), Math.abs(areaB.dy())) + figureExtent
        );
        double scale = Math.min((HALF_WIDTH - PADDING) / extentX, (HALF_HEIGHT - PADDING) / extentY);

        List<Point> outline = List.of(
                new Point(0, 0), new Point(0, radius), new Point(r, radius), new Point(r, 0),
                new Point(radius, 0), new Point(0, -radius), new Point(-radius, 0)
        );
        return new ComparisonPlot(HALF_WIDTH, HALF_HEIGHT, scale,
                buildPath(outline, areaA, scale, radius), buildPath(outline, areaB, scale, radius));
    }

    private String buildPath(List<Point> outline, AreaTransform transform, double scale, double radius) {
        List<String> vertices = outline.stream()
                .map(point -> transformer.toWorld(point, transform))
                .map(point -> point.x() * scale + " " + -point.y() * scale)
                .toList();

        double svgRadius = radius * scale;
        return "M " + vertices.get(0) + " L " + String.join(" ", vertices.subList(1, 5))
                + " A " + svgRadius + " " + svgRadius + " 0 0 1 " + vertices.get(5)
                + " L " + vertices.get(6) + " Z";
    }
}
