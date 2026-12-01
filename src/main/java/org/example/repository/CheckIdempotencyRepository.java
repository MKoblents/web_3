package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.exception.IdempotencyConflictException;

@ApplicationScoped
public class CheckIdempotencyRepository {

    @PersistenceContext(unitName = "web3PU")
    private EntityManager entityManager;

    public boolean claim(Long userId, String key, String requestHash) {
        return entityManager.createNativeQuery("""
                INSERT INTO check_idempotency (user_id, idempotency_key, request_hash)
                VALUES (:userId, :key, :requestHash)
                ON CONFLICT (user_id, idempotency_key) DO NOTHING
                """)
                .setParameter("userId", userId)
                .setParameter("key", key)
                .setParameter("requestHash", requestHash)
                .executeUpdate() == 1;
    }

    public String findResponse(Long userId, String key, String requestHash) {
        Object[] row = (Object[]) entityManager.createNativeQuery("""
                SELECT request_hash, response_body
                FROM check_idempotency
                WHERE user_id = :userId AND idempotency_key = :key
                """)
                .setParameter("userId", userId)
                .setParameter("key", key)
                .getSingleResult();

        if (!requestHash.equals(row[0])) {
            throw new IdempotencyConflictException();
        }
        if (row[1] == null) {
            throw new IllegalStateException("Missing response for a committed idempotency key");
        }

        return (String) row[1];
    }

    public void saveResponse(Long userId, String key, String response) {
        int updated = entityManager.createNativeQuery("""
                UPDATE check_idempotency
                SET response_body = :response
                WHERE user_id = :userId AND idempotency_key = :key
                """)
                .setParameter("userId", userId)
                .setParameter("key", key)
                .setParameter("response", response)
                .executeUpdate();

        if (updated != 1) {
            throw new IllegalStateException("Missing idempotency key for the response");
        }
    }
}
