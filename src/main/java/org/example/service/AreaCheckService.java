package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Validator;

import org.example.config.ApiLimits;
import org.example.dto.CheckRequest;
import org.example.dto.CheckResponse;
import org.example.dto.ValidationError;
import org.example.exception.PointValidationException;
import org.example.logic.AreaChecker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class AreaCheckService {

    @Inject
    private Validator validator;

    @Inject
    private AreaChecker areaChecker;

    public CheckResponse check(CheckRequest request) {
        return checkBatch(Collections.singletonList(request)).get(0);
    }

    public List<CheckResponse> checkBatch(List<CheckRequest> requests) {
        if (requests == null || requests.isEmpty() || requests.size() > ApiLimits.MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("Batch must contain between 1 and 500 points");
        }

        validateAll(requests);

        List<CheckResponse> results = new ArrayList<>();

        for (CheckRequest request : requests) {
            boolean hit = areaChecker.isHit(request.toPoint(), request.r());

            results.add(new CheckResponse(
                    request.x(),
                    request.y(),
                    request.r(),
                    hit
            ));
        }

        return results;
    }

    private void validateAll(List<CheckRequest> requests) {
        List<ValidationError> errors = new ArrayList<>();

        for (int i = 0; i < requests.size(); i++) {
            CheckRequest request = requests.get(i);

            if (request == null) {
                errors.add(new ValidationError(i, "point", "Point is required"));
                continue;
            }

            var violations = validator.validate(request);

            for (var violation : violations) {
                errors.add(new ValidationError(
                        i,
                        violation.getPropertyPath().toString(),
                        violation.getMessage()
                ));
            }
        }

        if (!errors.isEmpty()) {
            throw new PointValidationException(errors);
        }
    }
}