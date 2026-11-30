package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.entity.CheckResult;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CheckResultRepository {

    @PersistenceContext(unitName = "web3PU")
    private EntityManager entityManager;

    public void save(CheckResult result) {
        entityManager.persist(result);
    }

    public void saveAll(List<CheckResult> results) {
        for (CheckResult result : results) {
            entityManager.persist(result);
        }
    }

    public Optional<CheckResult> findByIdAndUserId(Long id, Long userId) {
        return entityManager.createQuery(
                        "SELECT r FROM CheckResult r JOIN FETCH r.areaVersion WHERE r.id = :id AND r.user.id = :userId",
                        CheckResult.class
                )
                .setParameter("id", id)
                .setParameter("userId", userId)
                .getResultList()
                .stream()
                .findFirst();
    }

    public List<CheckResult> findByUserId(Long userId, int offset, int limit) {
        return entityManager.createQuery(
                        "SELECT r FROM CheckResult r JOIN FETCH r.areaVersion WHERE r.user.id = :userId ORDER BY r.checkedAt DESC, r.id DESC",
                        CheckResult.class
                )
                .setParameter("userId", userId)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    public long countByUserId(Long userId) {
        return entityManager.createQuery(
                        "SELECT COUNT(r) FROM CheckResult r WHERE r.user.id = :userId",
                        Long.class
                )
                .setParameter("userId", userId)
                .getSingleResult();
    }
}