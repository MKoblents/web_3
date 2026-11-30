package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dto.HistoryItem;
import org.example.dto.HistoryPage;
import org.example.entity.CheckResult;
import org.example.repository.CheckResultRepository;

import java.util.List;

@ApplicationScoped
public class HistoryService {

    private static final int MAX_PAGE_SIZE = 100;

    @Inject
    private CheckResultRepository checkResultRepository;

    @Transactional
    public HistoryPage getHistory(Long userId, int page, int pageSize) {
        if (userId == null) {
            throw new SecurityException("Authentication required");
        }

        if (page < 0) {
            throw new IllegalArgumentException("Invalid page number");
        }

        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Invalid page size");
        }

        long totalItems = checkResultRepository.countByUserId(userId);
        long lastPage = totalItems == 0 ? 0 : (totalItems - 1) / pageSize;

        int actualPage = (int) Math.min(page, lastPage);
        int offset = Math.multiplyExact(actualPage, pageSize);

        List<HistoryItem> items = checkResultRepository
                .findByUserId(userId, offset, pageSize)
                .stream()
                .map(this::toHistoryItem)
                .toList();

        return new HistoryPage(items, totalItems, actualPage, pageSize);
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
    @Transactional
    public HistoryItem getHistoryItem(Long userId, Long resultId) {
        if (userId == null) {
            throw new SecurityException("Authentication required");
        }

        if (resultId == null) {
            throw new IllegalArgumentException("Result ID is required");
        }

        CheckResult result = checkResultRepository.findByIdAndUserId(resultId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Result not found"));

        return toHistoryItem(result);
    }
}