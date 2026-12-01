package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.dto.AuthenticatedUser;
import org.example.repository.UserRepository;

import java.util.Optional;

@ApplicationScoped
public class SessionService {

    @Inject
    private CsrfService csrfService;

    @Inject
    private UserRepository userRepository;

    public static final String USER_ATTRIBUTE = "authenticatedUser";
    private static final String VERIFIED_USER_ID = SessionService.class.getName() + ".verifiedUserId";
    private static final int SESSION_TIMEOUT = 30 * 60;

    public void login(HttpServletRequest request, AuthenticatedUser user) {
        HttpSession session = request.getSession(true);

        request.changeSessionId();

        session.setAttribute(USER_ATTRIBUTE, user);
        session.setMaxInactiveInterval(SESSION_TIMEOUT);
        csrfService.generateToken(session);
    }

    public Long requireUserId(HttpServletRequest request) {
        return getCurrentUser(request)
                .map(AuthenticatedUser::id)
                .orElseThrow(() -> new SecurityException("Authentication required"));
    }

    public Optional<AuthenticatedUser> getCurrentUser(HttpServletRequest request) {
        return readSessionUser(request.getSession(false)).filter(user -> {
            if (user.id().equals(request.getAttribute(VERIFIED_USER_ID))) {
                return true;
            }
            if (!userRepository.existsById(user.id())) {
                return false;
            }
            request.setAttribute(VERIFIED_USER_ID, user.id());
            return true;
        });
    }

    public Optional<AuthenticatedUser> getCurrentUser(HttpSession session) {
        return readSessionUser(session).filter(user -> userRepository.existsById(user.id()));
    }

    private Optional<AuthenticatedUser> readSessionUser(HttpSession session) {
        if (session == null) {
            return Optional.empty();
        }

        try {
            Object attribute = session.getAttribute(USER_ATTRIBUTE);

            if (attribute instanceof AuthenticatedUser user) {
                return Optional.of(user);
            }
        } catch (IllegalStateException e) {
            return Optional.empty();
        }

        return Optional.empty();
    }

    public boolean isAuthenticated(HttpServletRequest request) {
        return getCurrentUser(request).isPresent();
    }

    public boolean isAdmin(HttpServletRequest request) {
        return getCurrentUser(request)
                .map(AuthenticatedUser::isAdmin)
                .orElse(false);
    }

    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }
    }
}
