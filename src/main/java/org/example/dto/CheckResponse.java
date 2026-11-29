package org.example.dto;

import java.io.Serial;
import java.io.Serializable;

public record CheckResponse(
        double x,
        double y,
        double r,
        boolean hit
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}