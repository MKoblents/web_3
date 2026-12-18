package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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
}
