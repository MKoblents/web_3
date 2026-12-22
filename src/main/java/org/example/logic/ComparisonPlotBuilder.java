package org.example.logic;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.dto.ComparisonPlot;
import org.example.models.AreaTransform;
import org.example.models.Point;
import org.example.validation.CoordinateRules;

@ApplicationScoped
public class ComparisonPlotBuilder {

    private static final int HALF_WIDTH = 210;
    private static final int HALF_HEIGHT = 210;
    private static final int PADDING = 32;

    @Inject
    private CoordinateTransformer transformer;

    public ComparisonPlot build(double r, AreaTransform areaA, AreaTransform areaB) {
        double figureExtent = Math.hypot(r, r);
        double extentX = Math.max(
                CoordinateRules.X_VALUES.stream().mapToDouble(Math::abs).max().orElseThrow(),
                Math.max(Math.abs(areaA.dx()), Math.abs(areaB.dx())) + figureExtent
        );
        double extentY = Math.max(
                Math.max(Math.abs(CoordinateRules.MIN_Y), Math.abs(CoordinateRules.MAX_Y)),
                Math.max(Math.abs(areaA.dy()), Math.abs(areaB.dy())) + figureExtent
        );
        double scale = Math.min((HALF_WIDTH - PADDING) / extentX, (HALF_HEIGHT - PADDING) / extentY);

        return new ComparisonPlot(HALF_WIDTH, HALF_HEIGHT, scale,
                buildPath(r, areaA, scale), buildPath(r, areaB, scale));
    }

    private String buildPath(double r, AreaTransform transform, double scale) {
        return AreaOutline.svgPath(r, scale, point -> {
            Point world = transformer.toWorld(point, transform);
            return new Point(world.x() * scale, -world.y() * scale);
        });
    }
}
