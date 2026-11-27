package org.example.dto;

import org.example.models.Point;

public record CheckRequest(double x, double y, double r) {

    public Point toPoint() {
        return new Point(x, y);
    }
}