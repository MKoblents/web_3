package org.example.dto;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

public record HistoryItem(
        Long id,
        Long areaVersionId,
        Long areaVersionNumber,
        double x,
        double y,
        double r,
        boolean hit,
        Instant checkedAt,
        long executionTimeNs
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}
