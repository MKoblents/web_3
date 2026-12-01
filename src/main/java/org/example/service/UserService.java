package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dto.UserSummary;
import org.example.entity.User;
import org.example.entity.UserRole;
import org.example.event.UserDeletedEvent;
import org.example.repository.UserRepository;

import java.util.List;
import java.util.regex.Pattern;

@ApplicationScoped
public class UserService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("[\\p{L}\\p{N}._-]{3,64}");

    @Inject
    private UserRepository userRepository;

    @Inject
    private PasswordService passwordService;

    @Inject
    private Event<UserDeletedEvent> userDeletedEvent;

    @Transactional
    public void ensureAdmin(String username, String password) {
        if (username == null || username.isBlank() || username.length() > 64) {
            throw new IllegalArgumentException("Invalid username");
        }

        var existing = userRepository.findByUsername(username);

        if (existing.isPresent()) {
            if (existing.get().getRole() != UserRole.ADMIN) {
                throw new IllegalStateException("User role conflict");
            }
            return;
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String passwordHash = passwordService.hash(password);
        User user = new User(username, passwordHash, UserRole.ADMIN);

        userRepository.save(user);
    }

    @Transactional
    public void register(String username, String password, String confirmation) {
        if (username == null || username.length() > 64 || !USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("Логин: от 3 до 64 букв, цифр или символов «.», «_», «-».");
        }

        if (password == null || password.isBlank() || password.length() < 8 || password.length() > 128) {
            throw new IllegalArgumentException("Пароль должен содержать от 8 до 128 символов и не состоять только из пробелов.");
        }

        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("Пароли не совпадают.");
        }

        if (!userRepository.insertRegisteredUser(username, passwordService.hash(password))) {
            throw new IllegalArgumentException("Этот логин уже занят.");
        }
    }

    @Transactional
    public List<UserSummary> getUsers(Long adminId) {
        requireAdmin(adminId);
        return userRepository.findAllSummaries();
    }

    @Transactional
    public void promoteToAdmin(Long adminId, Long userId) {
        requireAdmin(adminId);
        requireUser(userId).promoteToAdmin();
    }

    @Transactional
    public void delete(Long adminId, Long userId) {
        requireAdmin(adminId);
        User user = requireUser(userId);

        if (!canDelete(adminId, user.getId(), user.getUsername())) {
            throw new IllegalArgumentException("Нельзя удалить стартового администратора или собственный аккаунт.");
        }

        if (!userRepository.deleteById(userId)) {
            throw new IllegalArgumentException("Пользователь не найден.");
        }
        userDeletedEvent.fire(new UserDeletedEvent(userId));
    }

    public boolean canDelete(Long adminId, Long userId, String username) {
        return adminId != null && !adminId.equals(userId)
                && !username.equals(System.getenv("INITIAL_ADMIN_USERNAME"));
    }

    private User requireUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Пользователь не найден.");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден."));
    }

    private void requireAdmin(Long adminId) {
        if (adminId == null || userRepository.findById(adminId)
                .filter(user -> user.getRole() == UserRole.ADMIN)
                .isEmpty()) {
            throw new SecurityException("Administrator access required");
        }
    }
}
