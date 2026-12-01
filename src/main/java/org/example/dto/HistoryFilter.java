package org.example.dto;

import java.io.Serializable;
import java.time.Instant;

public record HistoryFilter(
        Long areaVersionId,
        Boolean hit,
        Instant from,
        Instant to,
        HistorySortField sortField,
        SortDirection sortDirection
) implements Serializable {

    public HistoryFilter {
        if (sortField == null) {
            sortField = HistorySortField.CHECKED_AT;
        }

        if (sortDirection == null) {
            sortDirection = SortDirection.DESC;
        }

        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Начало периода не может быть позже окончания"
            );
        }
    }

    public static HistoryFilter defaults() {
        return new HistoryFilter(
                null,
                null,
                null,
                null,
                HistorySortField.CHECKED_AT,
                SortDirection.DESC
        );
    }
}