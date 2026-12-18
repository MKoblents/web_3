package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.entity.ComparisonChangedPoint;
import org.example.entity.ComparisonReport;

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



}
