package org.example.logic;

import org.example.models.AreaTransform;
import org.example.models.Point;

public class AreaChecker {

    private static final double EPS = 1e-9;

    private final CoordinateTransformer transformer =
            new CoordinateTransformer();

    public boolean isHit(Point point, double r) {
        return isHit(point, r, AreaTransform.IDENTITY);
    }

    public boolean isHit(
            Point point,
            double r,
            AreaTransform transform
    ) {
        Point local = transformer.toLocal(point, transform);

        double x = local.x();
        double y = local.y();

        return inRectangle(x, y, r)
                || inTriangle(x, y, r)
                || inCircle(x, y, r);
    }

    private boolean inRectangle(double x, double y, double r) {
        return x >= -EPS
                && x <= r + EPS
                && y >= -EPS
                && y <= r / 2 + EPS;
    }

    private boolean inTriangle(double x, double y, double r) {
        return x >= -r / 2 - EPS
                && x <= EPS
                && y <= EPS
                && y >= -x - r / 2 - EPS;
    }

    private boolean inCircle(double x, double y, double r) {
        double radius = r / 2 + EPS;

        return x >= -EPS
                && y <= EPS
                && x * x + y * y <= radius * radius;
    }
}