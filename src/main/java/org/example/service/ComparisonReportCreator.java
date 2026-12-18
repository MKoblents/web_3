package org.example.service;

@FunctionalInterface
public interface ComparisonReportCreator {
    Long createReport(Long userId, Long areaAId, Long areaBId, Double r);
}
