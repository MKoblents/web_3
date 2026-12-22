package org.example.logic;

import org.example.models.Point;

import java.util.List;
import java.util.function.UnaryOperator;

public final class AreaOutline {

    public static final String UNIT_SVG_PATH = svgPath(1, 1, point -> new Point(point.x(), -point.y()));

    private AreaOutline() {
    }

    public static String svgPath(double r, double scale, UnaryOperator<Point> projection) {
        List<String> vertices = List.of(
                new Point(0, 0), new Point(-r, 0), new Point(0, -r),
                new Point(r, -r), new Point(r, 0), new Point(r / 2, 0), new Point(0, r / 2)
        ).stream().map(projection).map(point -> point.x() + " " + point.y()).toList();

        double radius = r * scale / 2;
        return "M " + vertices.get(0) + " L " + String.join(" ", vertices.subList(1, 6))
                + " A " + radius + " " + radius + " 0 0 0 " + vertices.get(6) + " Z";
    }
}
