package org.example.dto;

public record CheckResponse(
        double x,
        double y,
        double r,
        boolean hit
) {
}