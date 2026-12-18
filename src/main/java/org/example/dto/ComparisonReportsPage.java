package org.example.dto;

import java.time.Instant;
import java.util.List;

public record ComparisonReportsPage(
        List<ComparisonReportListItem> reports,
        ComparisonReportTotals totals,
        Instant lastClearedAt
) {
}
