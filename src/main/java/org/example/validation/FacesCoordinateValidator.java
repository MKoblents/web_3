package org.example.validation;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator(value = "coordinateValidator", managed = true)
public class FacesCoordinateValidator implements Validator<Double> {

    @Override
    public void validate(FacesContext context, UIComponent component, Double value) {
        if (value == null) {
            return;
        }

        String type = (String) component.getAttributes().get("coordinateType");

        if (type == null) {
            throw new IllegalStateException("Coordinate type is not configured");
        }

        boolean valid = switch (type) {
            case "X" -> CoordinateRules.isValidX(value);
            case "Y" -> CoordinateRules.isValidY(value);
            case "R" -> CoordinateRules.isValidR(value);
            default -> throw new IllegalStateException("Unknown coordinate type: " + type);
        };

        if (!valid) {
            String message = switch (type) {
                case "X" -> "Выберите допустимое значение X";
                case "Y" -> "Y должен быть строго между -5 и 3";
                case "R" -> "Недопустимое значение R";
                default -> "Недопустимая координата";
            };

            throw new ValidatorException(new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    message,
                    null
            ));
        }
    }
}
