package org.example.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CoordinateValidator
        implements ConstraintValidator<ValidCoordinate, Double> {

    private CoordinateType type;

    @Override
    public void initialize(ValidCoordinate annotation) {
        type = annotation.value();
    }

    @Override
    public boolean isValid(
            Double value,
            ConstraintValidatorContext context
    ) {
        if (value == null) {
            return true;
        }

        return switch (type) {
            case X -> CoordinateRules.isValidX(value);
            case Y -> CoordinateRules.isValidY(value);
            case R -> CoordinateRules.isValidR(value);
        };
    }
}