package org.example.dto;

import org.example.models.AreaTransform;

public record ComparisonReportDetails(
        ComparisonReportListItem summary,
        AreaTransform transformA,
        AreaTransform transformB,
        ComparisonResult result,
        ComparisonPlot plot
) {
}
