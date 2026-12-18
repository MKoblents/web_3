package org.example.repository;

@FunctionalInterface
public interface ComparisonReportCleaner {
    void clearReports(Long userId);
}
