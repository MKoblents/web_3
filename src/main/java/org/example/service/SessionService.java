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

    private static final String USER_ATTRIBUTE = "authenticatedUserId";
    private static final String VERIFIED_USER = SessionService.class.getName() + ".verifiedUser";
    private static final int SESSION_TIMEOUT = 30 * 60;

    public void login(HttpServletRequest request, AuthenticatedUser user) {
        HttpSession session = request.getSession(true);

        request.changeSessionId();

        session.setAttribute(USER_ATTRIBUTE, user.id());
        request.setAttribute(VERIFIED_USER, user);
        session.setMaxInactiveInterval(SESSION_TIMEOUT);
        csrfService.generateToken(session);
    }

    public Long requireUserId(HttpServletRequest request) {
        return getCurrentUser(request)
                .map(AuthenticatedUser::id)
                .orElseThrow(() -> new SecurityException("Authentication required"));
    }

    public Optional<AuthenticatedUser> getCurrentUser(HttpServletRequest request) {
        Long id = getSessionUserId(request.getSession(false));
        if (id == null) {
            return Optional.empty();
        }
        if (request.getAttribute(VERIFIED_USER) instanceof AuthenticatedUser user && id.equals(user.id())) {
            return Optional.of(user);
        }
        Optional<AuthenticatedUser> user = userRepository.findPrincipal(id);
        user.ifPresent(principal -> request.setAttribute(VERIFIED_USER, principal));
        return user;
    }

    public Optional<AuthenticatedUser> getCurrentUser(HttpSession session) {
        return findCurrentUser(getSessionUserId(session));
    }

    public Optional<AuthenticatedUser> findCurrentUser(Long id) {
        return id == null ? Optional.empty() : userRepository.findPrincipal(id);
    }

    public Long getSessionUserId(HttpSession session) {
        if (session == null) {
            return null;
        }

        try {
            Object attribute = session.getAttribute(USER_ATTRIBUTE);

            if (attribute instanceof Long id) {
                return id;
            }
        } catch (IllegalStateException e) {
            return null;
        }

        return null;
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
