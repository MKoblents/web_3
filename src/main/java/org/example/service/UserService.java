package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.entity.User;
import org.example.entity.UserRole;
import org.example.repository.UserRepository;

@ApplicationScoped
public class UserService {

    @Inject
    private UserRepository userRepository;

    @Inject
    private PasswordService passwordService;

    @Transactional
    public void ensureUser(String username, String password, UserRole role) {
        if (username == null || username.isBlank() || username.length() > 64) {
            throw new IllegalArgumentException("Invalid username");
        }

        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }

        var existing = userRepository.findByUsername(username);

        if (existing.isPresent()) {
            if (existing.get().getRole() != role) {
                throw new IllegalStateException("User role conflict");
            }
            return;
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String passwordHash = passwordService.hash(password);
        User user = new User(username, passwordHash, role);

        userRepository.save(user);
    }
}