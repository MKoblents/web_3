package org.example.exception;

import org.example.dto.ValidationError;

import java.util.List;

public class PointValidationException extends RuntimeException {

    private final List<ValidationError> errors;

    public PointValidationException(List<ValidationError> errors) {
        super("Validation failed");
        this.errors = List.copyOf(errors);
    }

    public List<ValidationError> getErrors() {
        return errors;
    }
}