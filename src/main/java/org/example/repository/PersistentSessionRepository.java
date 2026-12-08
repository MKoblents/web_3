package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.example.dto.AuthenticatedUser;
import org.example.entity.PersistentSession;
import org.example.entity.User;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

@ApplicationScoped
public class PersistentSessionRepository {

    @PersistenceContext(unitName = "web3PU")
    private EntityManager entityManager;

    public Optional<AuthenticatedUser> findActiveUser(String tokenHash) {
        return entityManager.createQuery("""
                SELECT NEW org.example.dto.AuthenticatedUser(u.id, u.username, u.role)
                FROM PersistentSession s JOIN s.user u
                WHERE s.tokenHash = :tokenHash AND s.expiresAt > :now
                """, AuthenticatedUser.class)
                .setParameter("tokenHash", tokenHash)
                .setParameter("now", Instant.now())
                .getResultList().stream().findFirst();
    }

    @Transactional
    public void replace(String tokenHash, Long userId, Instant expiresAt, String sessionHash, String cookieHash) {
        revokeTokens(sessionHash, cookieHash);
        entityManager.createQuery("DELETE FROM PersistentSession s WHERE s.expiresAt <= :now")
                .setParameter("now", Instant.now())
                .executeUpdate();
        entityManager.persist(new PersistentSession(tokenHash, entityManager.getReference(User.class, userId), expiresAt));
    }

    @Transactional
    public void revoke(String sessionHash, String cookieHash) {
        revokeTokens(sessionHash, cookieHash);
    }

    private void revokeTokens(String sessionHash, String cookieHash) {
        deleteToken(sessionHash);
        if (!Objects.equals(sessionHash, cookieHash)) {
            deleteToken(cookieHash);
        }
    }

    private void deleteToken(String tokenHash) {
        if (tokenHash != null) {
            entityManager.createQuery("DELETE FROM PersistentSession s WHERE s.tokenHash = :tokenHash")
                    .setParameter("tokenHash", tokenHash)
                    .executeUpdate();
        }
    }
}
