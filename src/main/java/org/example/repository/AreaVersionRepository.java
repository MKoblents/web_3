package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.example.entity.AreaStatus;
import org.example.entity.AreaVersion;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class AreaVersionRepository {

    @PersistenceContext(unitName = "web3PU")
    private EntityManager entityManager;

    public void save(AreaVersion areaVersion) {
        entityManager.persist(areaVersion);
    }

    public Optional<AreaVersion> findById(Long id) {
        return Optional.ofNullable(entityManager.find(AreaVersion.class, id));
    }

    public Optional<AreaVersion> findByVersionNumber(long versionNumber) {
        return entityManager.createQuery(
                        "SELECT a FROM AreaVersion a WHERE a.versionNumber = :versionNumber",
                        AreaVersion.class
                )
                .setParameter("versionNumber", versionNumber)
                .getResultList()
                .stream()
                .findFirst();
    }

    public Optional<AreaVersion> findLatestPublished() {
        return entityManager.createQuery(
                        "SELECT a FROM AreaVersion a WHERE a.status = :status ORDER BY a.versionNumber DESC",
                        AreaVersion.class
                )
                .setParameter("status", AreaStatus.PUBLISHED)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
    }

    public List<AreaVersion> findAllPublished() {
        return entityManager.createQuery(
                        "SELECT a FROM AreaVersion a WHERE a.status = :status ORDER BY a.versionNumber DESC",
                        AreaVersion.class
                )
                .setParameter("status", AreaStatus.PUBLISHED)
                .getResultList();
    }

    public List<AreaVersion> findAllDrafts() {
        return entityManager.createQuery(
                        "SELECT a FROM AreaVersion a WHERE a.status = :status ORDER BY a.id DESC",
                        AreaVersion.class
                )
                .setParameter("status", AreaStatus.DRAFT)
                .getResultList();
    }
    public void lockPublication() {
        entityManager.createQuery("""
            SELECT a FROM AreaVersion a
            WHERE a.versionNumber = 1
            """, AreaVersion.class)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getSingleResult();
    }

    public void flush() {
        entityManager.flush();
    }
}