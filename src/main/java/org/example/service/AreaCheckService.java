package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import org.example.dto.CheckRequest;
import org.example.dto.CheckResponse;
import org.example.dto.ValidationError;
import org.example.entity.AreaVersion;
import org.example.entity.CheckResult;
import org.example.entity.User;
import org.example.logic.AreaChecker;
import org.example.repository.AreaVersionRepository;
import org.example.repository.CheckResultRepository;
import org.example.repository.UserRepository;
import org.example.exception.PointValidationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class AreaCheckService {

    private static final int MAX_BATCH_SIZE = 500;

    @Inject
    private Validator validator;

    @Inject
    private AreaChecker areaChecker;

    @Inject
    private UserRepository userRepository;

    @Inject
    private AreaVersionRepository areaVersionRepository;

    @Inject
    private CheckResultRepository checkResultRepository;

    public CheckResponse check(CheckRequest request) {
        return checkBatch(Collections.singletonList(request)).get(0);
    }

    public List<CheckResponse> checkBatch(List<CheckRequest> requests) {
        validateBatch(requests);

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

    @Transactional(rollbackOn = Exception.class)
    public CheckResponse check(Long userId, CheckRequest request) {
        return checkBatch(userId, Collections.singletonList(request)).get(0);
    }

    @Transactional(rollbackOn = Exception.class)
    public List<CheckResponse> checkBatch(Long userId, List<CheckRequest> requests) {
        validateBatch(requests);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        AreaVersion areaVersion = areaVersionRepository.findLatestPublished()
                .orElseThrow(() -> new IllegalStateException("No published area"));

        List<CheckResponse> responses = new ArrayList<>();

        for (CheckRequest request : requests) {
            long start = System.nanoTime();

            boolean hit = areaChecker.isHit(
                    request.toPoint(),
                    request.r(),
                    areaVersion.toTransform()
            );

            long executionTime = System.nanoTime() - start;

            CheckResult result = new CheckResult(
                    user,
                    areaVersion,
                    request.x(),
                    request.y(),
                    request.r(),
                    hit,
                    executionTime
            );

            checkResultRepository.save(result);

            responses.add(new CheckResponse(
                    request.x(),
                    request.y(),
                    request.r(),
                    hit
            ));
        }

        return responses;
    }

    private void validateBatch(List<CheckRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Batch must not be empty");
        }

        if (requests.size() > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("Batch must not exceed 500 points");
        }

        validateAll(requests);
    }

    private void validateAll(List<CheckRequest> requests) {
        List<ValidationError> errors = new ArrayList<>();

        for (int i = 0; i < requests.size(); i++) {
            CheckRequest request = requests.get(i);

            if (request == null) {
                errors.add(new ValidationError(i, "point", "Point must not be null"));
                continue;
            }

            for (var violation : validator.validate(request)) {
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