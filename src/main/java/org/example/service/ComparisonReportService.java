package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dto.ComparisonReportDetails;
import org.example.dto.ComparisonReportListItem;
import org.example.dto.ComparisonReportsPage;
import org.example.dto.ComparisonResult;
import org.example.dto.TwiceCheckedPoint;
import org.example.entity.*;
import org.example.logic.ComparisonPlotBuilder;
import org.example.models.AreaTransform;
import org.example.models.Point;
import org.example.repository.AreaVersionRepository;
import org.example.repository.ComparisonReportRepository;
import org.example.repository.UserRepository;
import org.example.validation.CoordinateRules;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ComparisonReportService {

    @Inject
    private AreaVersionRepository areaVersionRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private TwiceCheckService twiceCheckService;

    @Inject
    private ComparisonReportRepository comparisonReportRepository;

    @Inject
    private ComparisonPlotBuilder comparisonPlotBuilder;

    @Transactional
    public Long createReport(Long userId, Long areaAId, Long areaBId, Double r) {
        validateComparisonParameters(areaAId, areaBId, r);
        User user = requireUser(userId);
        AreaVersion areaA = requirePublishedArea(areaAId);
        AreaVersion areaB = requirePublishedArea(areaBId);

        Instant createdAt = Instant.now();
        ComparisonResult result = twiceCheckService.compare(areaA.toTransform(), areaB.toTransform(), r);
        ComparisonReport report = new ComparisonReport(
                user, areaA, areaB, r, createdAt,
                result.bothHit(), result.bothMiss(), result.gainedHits(), result.lostHits()
        );
        comparisonReportRepository.saveReport(report);

        for (TwiceCheckedPoint point : result.changedPoints()) {
            comparisonReportRepository.saveChangedPoint(new ComparisonChangedPoint(
                    report, point.point().x(), point.point().y(), point.hitA(), point.hitB()
            ));
        }

        return report.getId();
    }

    @Transactional
    public ComparisonReportsPage listReports(Long userId) {
        List<ComparisonReportListItem> reports = comparisonReportRepository.findAllByUserId(userId)
                .stream()
                .map(this::toListItem)
                .toList();
        return new ComparisonReportsPage(
                reports,
                comparisonReportRepository.getTotalsByUserId(userId),
                comparisonReportRepository.findCleanupByUserId(userId)
                        .map(ComparisonReportCleanup::getLastClearedAt)
                        .orElse(null)
        );
    }

    @Transactional
    public Optional<ComparisonReportDetails> findReport(Long reportId, Long userId) {
        return comparisonReportRepository.findByIdAndUserId(reportId, userId).map(report -> {
            List<TwiceCheckedPoint> changedPoints = comparisonReportRepository.findChangedPoints(reportId, userId)
                    .stream()
                    .map(point -> new TwiceCheckedPoint(
                            new Point(point.getX(), point.getY()), point.isHitA(), point.isHitB()
                    ))
                    .toList();
            ComparisonResult result = new ComparisonResult(
                    report.getBothHit(), report.getBothMiss(), report.getGainedHits(), report.getLostHits(), changedPoints
            );
            AreaTransform areaA = report.getAreaA().toTransform();
            AreaTransform areaB = report.getAreaB().toTransform();
            return new ComparisonReportDetails(toListItem(report), areaA, areaB, result,
                    comparisonPlotBuilder.build(report.getR(), areaA, areaB));
        });
    }

    private ComparisonReportListItem toListItem(ComparisonReport report) {
        return new ComparisonReportListItem(
                report.getId(), report.getAreaA().getVersionNumber(), report.getAreaB().getVersionNumber(),
                report.getR(), report.getCreatedAt()
        );
    }

    private User requireUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private void validateComparisonParameters(Long areaAId, Long areaBId, Double r) {
        if (areaAId == null || areaBId == null) {
            throw new IllegalArgumentException("Both area version IDs are required");
        }
        if (areaAId.equals(areaBId)) {
            throw new IllegalArgumentException("Area versions must be different");
        }
        if (!CoordinateRules.isValidR(r)) {
            throw new IllegalArgumentException("Invalid R");
        }
    }

    private AreaVersion requirePublishedArea(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Area version ID is required");
        }
        AreaVersion area = areaVersionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Area not found"));
        if (area.getStatus() != AreaStatus.PUBLISHED) {
            throw new IllegalArgumentException("Area is not published");
        }
        return area;
    }

    @Transactional
    public void clearReports(Long userId) {
        if (userId == null){
            throw new IllegalArgumentException("User not found");
        }
        userRepository.findByIdForUpdate(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        comparisonReportRepository.deleteByUserId(userId);

        Instant clearedAt = Instant.now();
        comparisonReportRepository.findCleanupByUserId(userId)
                .ifPresentOrElse(
                        cleanup -> cleanup.markClearedAt(clearedAt),
                        () -> comparisonReportRepository.saveCleanup(
                                new ComparisonReportCleanup(userId, clearedAt)
                        )
                );
    }
}
