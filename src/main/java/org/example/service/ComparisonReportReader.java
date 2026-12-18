package org.example.service;

import org.example.dto.ComparisonReportDetails;
import org.example.dto.ComparisonReportsPage;

import java.util.Optional;

public interface ComparisonReportReader {

    ComparisonReportsPage listReports(Long userId);

    Optional<ComparisonReportDetails> findReport(Long reportId, Long userId);
}
