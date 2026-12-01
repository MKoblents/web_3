package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.example.dto.HistoryFilter;
import org.example.dto.HistoryItem;
import org.example.entity.CheckResult;

import java.util.ArrayList;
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

    public List<HistoryItem> findExportBatch(Long userId, HistoryItem cursor, int limit) {
        String cursorCondition = cursor == null ? "" : """
                AND (c.checkedAt < :checkedAt OR (c.checkedAt = :checkedAt AND c.id < :id))
                """;

        TypedQuery<HistoryItem> query = entityManager.createQuery("""
                SELECT NEW org.example.dto.HistoryItem(
                    c.id, a.id, a.versionNumber, c.x, c.y, c.r, c.hit, c.checkedAt, c.executionTimeNs
                )
                FROM CheckResult c JOIN c.areaVersion a
                WHERE c.user.id = :userId
                """ + cursorCondition + "ORDER BY c.checkedAt DESC, c.id DESC", HistoryItem.class)
                .setParameter("userId", userId)
                .setMaxResults(limit);

        if (cursor != null) {
            query.setParameter("checkedAt", cursor.checkedAt());
            query.setParameter("id", cursor.id());
        }

        return query.getResultList();
    }

    public List<CheckResult> findFiltered(Long userId, HistoryFilter filter, int offset, int limit) {
        String jpql = "SELECT c FROM CheckResult c " +
                "JOIN FETCH c.areaVersion " +
                buildWhereClause(filter) +
                " ORDER BY " +
                filter.sortField().getExpression() + " " +
                filter.sortDirection().name() +
                ", c.id DESC";

        TypedQuery<CheckResult> query = entityManager.createQuery(jpql, CheckResult.class);

        bindFilterParameters(query, userId, filter);

        return query
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    public long countFiltered(Long userId, HistoryFilter filter) {
        String jpql = "SELECT COUNT(c) FROM CheckResult c " +
                buildWhereClause(filter);

        TypedQuery<Long> query = entityManager.createQuery(jpql, Long.class);

        bindFilterParameters(query, userId, filter);

        return query.getSingleResult();
    }

    private String buildWhereClause(HistoryFilter filter) {
        List<String> conditions = new ArrayList<>();

        conditions.add("c.user.id = :userId");

        if (filter.areaVersionId() != null) {
            conditions.add("c.areaVersion.id = :areaVersionId");
        }

        if (filter.hit() != null) {
            conditions.add("c.hit = :hit");
        }

        if (filter.from() != null) {
            conditions.add("c.checkedAt >= :from");
        }

        if (filter.to() != null) {
            conditions.add("c.checkedAt <= :to");
        }

        return "WHERE " + String.join(" AND ", conditions);
    }
    private void bindFilterParameters(
            TypedQuery<?> query,
            Long userId,
            HistoryFilter filter
    ) {
        query.setParameter("userId", userId);

        if (filter.areaVersionId() != null) {
            query.setParameter("areaVersionId", filter.areaVersionId());
        }

        if (filter.hit() != null) {
            query.setParameter("hit", filter.hit());
        }

        if (filter.from() != null) {
            query.setParameter("from", filter.from());
        }

        if (filter.to() != null) {
            query.setParameter("to", filter.to());
        }
    }
}