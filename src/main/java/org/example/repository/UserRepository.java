package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.example.dto.AuthenticatedUser;
import org.example.dto.UserSummary;
import org.example.entity.User;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UserRepository {

    @PersistenceContext(unitName = "web3PU")
    private EntityManager entityManager;

    public void save(User user) {
        entityManager.persist(user);
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(entityManager.find(User.class, id));
    }

    public Optional<User> findByIdForUpdate(Long id) {
        return Optional.ofNullable(entityManager.find(User.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public Optional<AuthenticatedUser> findPrincipal(Long id) {
        return entityManager.createQuery("""
                SELECT NEW org.example.dto.AuthenticatedUser(u.id, u.username, u.role)
                FROM User u WHERE u.id = :id
                """, AuthenticatedUser.class)
                .setParameter("id", id)
                .getResultList().stream()
                .findFirst();
    }

    public Optional<User> findByUsername(String username) {
        return entityManager.createQuery(
                        "SELECT u FROM User u WHERE u.username = :username",
                        User.class
                )
                .setParameter("username", username)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Transactional
    public boolean insertRegisteredUser(String username, String passwordHash) {
        return entityManager.createNativeQuery("""
                INSERT INTO users (username, password_hash, role)
                VALUES (:username, :passwordHash, 'USER')
                ON CONFLICT (username) DO NOTHING
                """)
                .setParameter("username", username)
                .setParameter("passwordHash", passwordHash)
                .executeUpdate() == 1;
    }

    public List<UserSummary> findAllSummaries() {
        return entityManager.createQuery("""
                SELECT NEW org.example.dto.UserSummary(u.id, u.username, u.role)
                FROM User u
                ORDER BY u.username, u.id
                """, UserSummary.class)
                .getResultList();
    }

    public boolean deleteById(Long id) {
        return entityManager.createQuery("DELETE FROM User u WHERE u.id = :id")
                .setParameter("id", id)
                .executeUpdate() == 1;
    }
}
