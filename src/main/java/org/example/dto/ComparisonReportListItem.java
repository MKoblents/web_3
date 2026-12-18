package org.example.dto;

import java.time.Instant;

public record ComparisonReportListItem(
        Long id,
        Long versionA,
        Long versionB,
        double r,
        Instant createdAt
) {
}
