package org.example.models;

public record AreaTransform(
        double dx,
        double dy,
        double angle
) {
    public static final double MAX_SHIFT = 3.0;

    public AreaTransform {
        angle = normalizeAngle(angle);
    }

    public static double normalizeAngle(double angle) {
        double normalized = angle % 360;
        return normalized == 0 ? 0 : normalized;
    }
}
