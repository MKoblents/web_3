package org.example.service;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dto.AuthenticatedUser;
import org.example.entity.User;
import org.example.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class AuthService {

    @Inject
    private UserRepository userRepository;

    @Inject
    private PasswordService passwordService;

    private String dummyHash;

    @PostConstruct
    public void initialize() {
        dummyHash = passwordService.hash(UUID.randomUUID().toString());
    }

    @Transactional
    public Optional<AuthenticatedUser> authenticate(String username, String password) {
        if (username == null || username.isBlank() || username.length() > 64) {
            return Optional.empty();
        }

        if (password == null || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> found = userRepository.findByUsername(username);

        if (found.isEmpty()) {
            passwordService.verify(password, dummyHash);
            return Optional.empty();
        }

        User user = found.get();

        if (!passwordService.verify(password, user.getPasswordHash())) {
            return Optional.empty();
        }

        return Optional.of(new AuthenticatedUser(user.getId(), user.getUsername(), user.getRole()));
    }
}