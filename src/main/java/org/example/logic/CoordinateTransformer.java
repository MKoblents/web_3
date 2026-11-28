package org.example.logic;

import jakarta.enterprise.context.ApplicationScoped;

import org.example.models.AreaTransform;
import org.example.models.Point;

@ApplicationScoped
public class CoordinateTransformer {

    public Point toWorld(Point point, AreaTransform transform) {
        double radians = Math.toRadians(transform.angle());
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        double x = point.x() * cos - point.y() * sin + transform.dx();
        double y = point.x() * sin + point.y() * cos + transform.dy();

        return new Point(x, y);
    }

    public Point toLocal(Point point, AreaTransform transform) {
        double radians = Math.toRadians(transform.angle());
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);

        double u = point.x() - transform.dx();
        double v = point.y() - transform.dy();

        double x = u * cos + v * sin;
        double y = -u * sin + v * cos;

        return new Point(x, y);
    }
}