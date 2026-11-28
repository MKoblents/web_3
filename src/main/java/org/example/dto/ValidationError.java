package org.example.dto;

public record ValidationError(
        int index,
        String field,
        String message
) {
}