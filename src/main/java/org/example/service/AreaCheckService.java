package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import org.example.config.ApiLimits;
import org.example.dto.CheckRequest;
import org.example.dto.CheckResponse;
import org.example.dto.ValidationError;
import org.example.entity.AreaVersion;
import org.example.entity.AreaStatus;
import org.example.entity.CheckResult;
import org.example.entity.User;
import org.example.event.HistoryUpdatedEvent;
import org.example.exception.InvalidCheckRequestException;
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

    @Inject
    private Validator validator;

    @Inject
    private Event<HistoryUpdatedEvent> historyUpdatedEvent;

    @Inject
    private AreaChecker areaChecker;

    @Inject
    private UserRepository userRepository;

    @Inject
    private AreaVersionRepository areaVersionRepository;

    @Inject
    private CheckResultRepository checkResultRepository;


    @Transactional(rollbackOn = Exception.class)
    public CheckResponse check(Long userId, CheckRequest request, Long displayedAreaId) {
        if (displayedAreaId == null) {
            throw new IllegalArgumentException("Не указана отображаемая версия области.");
        }
        return checkBatch(userId, Collections.singletonList(request), displayedAreaId).get(0);
    }

    @Transactional(rollbackOn = Exception.class)
    public List<CheckResponse> checkBatch(Long userId, List<CheckRequest> requests) {
        return checkBatch(userId, requests, null);
    }

    private List<CheckResponse> checkBatch(Long userId, List<CheckRequest> requests, Long displayedAreaId) {
        validateBatch(requests);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new SecurityException("User not found"));

        AreaVersion areaVersion = displayedAreaId == null
                ? areaVersionRepository.findLatestPublished()
                        .orElseThrow(() -> new IllegalStateException("No published area"))
                : areaVersionRepository.findById(displayedAreaId)
                        .filter(area -> area.getStatus() == AreaStatus.PUBLISHED)
                        .orElseThrow(() -> new IllegalArgumentException("Отображаемая версия области недоступна."));
        var transform = areaVersion.toTransform();

        List<CheckResponse> responses = new ArrayList<>();

        for (CheckRequest request : requests) {
            long start = System.nanoTime();

            boolean hit = areaChecker.isHit(
                    request.toPoint(),
                    request.r(),
                    transform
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
                    hit,
                    areaVersion.getId(),
                    areaVersion.getVersionNumber()
            ));
        }
        historyUpdatedEvent.fire(new HistoryUpdatedEvent(userId));
        return responses;
    }

    private void validateBatch(List<CheckRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new InvalidCheckRequestException("Batch must not be empty");
        }

        if (requests.size() > ApiLimits.MAX_BATCH_SIZE) {
            throw new InvalidCheckRequestException("Batch must not exceed " + ApiLimits.MAX_BATCH_SIZE + " points");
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
