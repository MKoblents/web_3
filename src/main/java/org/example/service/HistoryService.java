package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dto.GraphPoint;
import org.example.dto.HistoryFilter;
import org.example.dto.HistoryItem;
import org.example.dto.HistoryPage;
import org.example.entity.CheckResult;
import org.example.repository.CheckResultRepository;
import org.example.validation.CoordinateRules;

import java.util.List;

@ApplicationScoped
public class HistoryService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int EXPORT_BATCH_SIZE = 500;

    @Inject
    private CheckResultRepository checkResultRepository;

    @Transactional
    public HistoryPage getHistory(Long userId, int page, int pageSize) {
        return getHistory(
                userId,
                page,
                pageSize,
                HistoryFilter.defaults()
        );
    }

    @Transactional
    public HistoryPage getHistory(
            Long userId,
            int page,
            int pageSize,
            HistoryFilter filter
    ) {
        validateParameters(userId, page, pageSize, filter);

        long totalItems = checkResultRepository.countFiltered(
                userId,
                filter
        );

        long totalPages = totalItems == 0
                ? 0
                : (totalItems - 1) / pageSize + 1;

        int actualPage = totalPages == 0
                ? 0
                : (int) Math.min(page, totalPages - 1);

        int offset = Math.multiplyExact(actualPage, pageSize);

        List<HistoryItem> items = checkResultRepository.findFiltered(
                        userId,
                        filter,
                        offset,
                        pageSize
                )
                .stream()
                .map(this::toHistoryItem)
                .toList();

        return new HistoryPage(
                items,
                totalItems,
                actualPage,
                pageSize
        );
    }

    @Transactional
    public HistoryItem getHistoryItem(Long userId, Long resultId) {
        if (userId == null) {
            throw new SecurityException("Authentication required");
        }

        if (resultId == null) {
            throw new IllegalArgumentException("Result ID is required");
        }

        CheckResult result = checkResultRepository
                .findByIdAndUserId(resultId, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Результат проверки не найден"
                ));

        return toHistoryItem(result);
    }

    @Transactional
    public List<HistoryItem> getExportBatch(Long userId, HistoryItem cursor) {
        if (userId == null) {
            throw new SecurityException("Authentication required");
        }

        return checkResultRepository.findExportBatch(userId, cursor, EXPORT_BATCH_SIZE);
    }

    @Transactional
    public List<GraphPoint> getGraphPoints(Long userId, long areaVersionId, double radius) {
        if (userId == null) {
            throw new SecurityException("Authentication required");
        }
        if (areaVersionId <= 0 || !CoordinateRules.isValidR(radius)) {
            throw new IllegalArgumentException("Invalid area version or radius");
        }
        return checkResultRepository.findGraphPoints(userId, areaVersionId, radius);
    }

    private void validateParameters(
            Long userId,
            int page,
            int pageSize,
            HistoryFilter filter
    ) {
        if (userId == null) {
            throw new SecurityException("Authentication required");
        }

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must not be negative"
            );
        }

        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Invalid page size"
            );
        }

        if (filter == null) {
            throw new IllegalArgumentException(
                    "History filter is required"
            );
        }

        if (filter.areaVersionId() != null &&
                filter.areaVersionId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid area version ID"
            );
        }
    }

    private HistoryItem toHistoryItem(CheckResult result) {
        return new HistoryItem(
                result.getId(),
                result.getAreaVersion().getId(),
                result.getAreaVersion().getVersionNumber(),
                result.getX(),
                result.getY(),
                result.getR(),
                result.isHit(),
                result.getCheckedAt(),
                result.getExecutionTimeNs()
        );
    }
}
