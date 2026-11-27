package org.example.models;

public record AreaTransform(
        double dx,
        double dy,
        double angle
) {
    public static final AreaTransform IDENTITY =
            new AreaTransform(0, 0, 0);
}