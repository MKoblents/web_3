package org.example.logic;

import org.example.models.Point;
import org.example.validation.CoordinateRules;

import java.util.ArrayList;
import java.util.List;

public class PointsGenerator {
    private static final int Y_SAMPLE_COUNT = 21;

    public static List<Point> generate() {
        List<Point> points = new ArrayList<>(CoordinateRules.X_VALUES.size() * Y_SAMPLE_COUNT);
        double step = (CoordinateRules.MAX_Y - CoordinateRules.MIN_Y) / (Y_SAMPLE_COUNT + 1);
        for (double x : CoordinateRules.X_VALUES) {
            for (int i = 1; i <= Y_SAMPLE_COUNT; i++) {
                double y = CoordinateRules.MIN_Y + i * step;
                points.add(new Point(x, y));
            }
        }
        return points;
    }
}
