package org.example.dto;

import jakarta.validation.constraints.NotNull;
import org.example.models.Point;
import org.example.validation.CoordinateType;
import org.example.validation.ValidCoordinate;

public record CheckRequest(

        @NotNull(message = "X is required")
        @ValidCoordinate(
                value = CoordinateType.X,
                message = "X must be between -3 and 3"
        )
        Double x,

        @NotNull(message = "Y is required")
        @ValidCoordinate(
                value = CoordinateType.Y,
                message = "Invalid Y value"
        )
        Double y,

        @NotNull(message = "R is required")
        @ValidCoordinate(
                value = CoordinateType.R,
                message = "Invalid R value"
        )
        Double r

) {
    public Point toPoint() {
        return new Point(x, y);
    }
}