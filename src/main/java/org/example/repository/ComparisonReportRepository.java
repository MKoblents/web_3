package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.dto.ComparisonReportTotals;
import org.example.entity.ComparisonChangedPoint;
import org.example.entity.ComparisonReport;
import org.example.entity.ComparisonReportCleanup;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ComparisonReportRepository {

    @PersistenceContext(unitName = "web3PU")
    private EntityManager entityManager;

    public void saveReport(ComparisonReport report){
        entityManager.persist(report);
    }
    public void saveChangedPoint(ComparisonChangedPoint point){
        entityManager.persist(point);
    }

    public int deleteByUserId(Long userId){
        return entityManager.createQuery(
                "DELETE FROM ComparisonReport cr WHERE cr.user.id = :userId"
        ).setParameter("userId", userId).executeUpdate();
    }

    public Optional<ComparisonReportCleanup> findCleanupByUserId(Long userId){
        return Optional.ofNullable(entityManager.find(ComparisonReportCleanup.class, userId));
    }
    public void saveCleanup(ComparisonReportCleanup cleanup){
        entityManager.persist(cleanup);
    }

    public List<ComparisonReport> findAllByUserId(Long userId){
        return entityManager.createQuery("""
            SELECT cr FROM ComparisonReport cr
            JOIN FETCH cr.areaA
            JOIN FETCH cr.areaB
            WHERE cr.user.id = :userId
            ORDER BY cr.createdAt DESC, cr.id DESC
            """, ComparisonReport.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public ComparisonReportTotals getTotalsByUserId(Long userId) {
        return entityManager.createQuery("""
                SELECT new org.example.dto.ComparisonReportTotals(
                    COALESCE(SUM(cr.bothHit), 0L) + COALESCE(SUM(cr.bothMiss), 0L)
                        + COALESCE(SUM(cr.gainedHits), 0L) + COALESCE(SUM(cr.lostHits), 0L),
                    COALESCE(SUM(cr.gainedHits), 0L),
                    COALESCE(SUM(cr.lostHits), 0L))
                FROM ComparisonReport cr
                WHERE cr.user.id = :userId
                """, ComparisonReportTotals.class)
                .setParameter("userId", userId)
                .getSingleResult();
    }

    public Optional<ComparisonReport> findByIdAndUserId(Long reportId, Long userId) {
        return entityManager.createQuery("""
                SELECT cr FROM ComparisonReport cr
                JOIN FETCH cr.areaA
                JOIN FETCH cr.areaB
                WHERE cr.id = :reportId AND cr.user.id = :userId
                """, ComparisonReport.class)
                .setParameter("reportId", reportId)
                .setParameter("userId", userId)
                .getResultList()
                .stream()
                .findFirst();
    }

    public List<ComparisonChangedPoint> findChangedPoints(Long reportId, Long userId) {
        return entityManager.createQuery("""
                SELECT p FROM ComparisonChangedPoint p
                WHERE p.report.id = :reportId AND p.report.user.id = :userId
                ORDER BY p.x, p.y
                """, ComparisonChangedPoint.class)
                .setParameter("reportId", reportId)
                .setParameter("userId", userId)
                .getResultList();
    }
}
