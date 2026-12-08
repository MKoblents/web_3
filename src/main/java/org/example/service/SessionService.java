package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.config.ApplicationOrigin;
import org.example.dto.AuthenticatedUser;
import org.example.repository.PersistentSessionRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.regex.Pattern;

@ApplicationScoped
public class SessionService {

    @Inject
    private CsrfService csrfService;

    @Inject
    private PersistentSessionRepository persistentSessions;

    private static final String COOKIE_NAME = "WEB3_AUTH";
    private static final Pattern TOKEN_FORMAT = Pattern.compile("[A-Za-z0-9_-]{43}");
    private static final String SESSION_TOKEN_HASH = SessionService.class.getName() + ".tokenHash";
    private static final String VERIFIED_USER = SessionService.class.getName() + ".verifiedUser";
    private static final int SESSION_TIMEOUT = 30 * 60;
    private static final Duration PERSISTENT_LIFETIME = Duration.ofDays(30);

    private final SecureRandom random = new SecureRandom();

    public void login(HttpServletRequest request, HttpServletResponse response, AuthenticatedUser user) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        String tokenHash = hash(token);

        persistentSessions.replace(tokenHash, user.id(), Instant.now().plus(PERSISTENT_LIFETIME),
                getSessionTokenHash(request.getSession(false)), getCookieHash(request));
        bindSession(request, tokenHash, user);
        writeCookie(request, response, token, (int) PERSISTENT_LIFETIME.toSeconds());
    }

    public Optional<AuthenticatedUser> restore(HttpServletRequest request, HttpServletResponse response) {
        String tokenHash = getCookieHash(request);
        if (tokenHash == null) {
            return Optional.empty();
        }

        Optional<AuthenticatedUser> user = findCurrentUser(tokenHash);
        if (user.isPresent()) {
            bindSession(request, tokenHash, user.get());
        } else {
            writeCookie(request, response, "", 0);
        }
        return user;
    }

    public Long requireUserId(HttpServletRequest request) {
        return getCurrentUser(request)
                .map(AuthenticatedUser::id)
                .orElseThrow(() -> new SecurityException("Authentication required"));
    }

    public Optional<AuthenticatedUser> getCurrentUser(HttpServletRequest request) {
        String tokenHash = getSessionTokenHash(request.getSession(false));
        if (tokenHash == null) {
            return Optional.empty();
        }
        if (request.getAttribute(VERIFIED_USER) instanceof VerifiedUser cached && tokenHash.equals(cached.tokenHash())) {
            return Optional.of(cached.user());
        }
        Optional<AuthenticatedUser> user = findCurrentUser(tokenHash);
        user.ifPresent(principal -> request.setAttribute(VERIFIED_USER, new VerifiedUser(tokenHash, principal)));
        return user;
    }

    public Optional<AuthenticatedUser> findCurrentUser(String tokenHash) {
        return tokenHash == null ? Optional.empty() : persistentSessions.findActiveUser(tokenHash);
    }

    public String getSessionTokenHash(HttpSession session) {
        if (session == null) {
            return null;
        }

        try {
            return session.getAttribute(SESSION_TOKEN_HASH) instanceof String tokenHash ? tokenHash : null;
        } catch (IllegalStateException e) {
            return null;
        }
    }

    public boolean isAuthenticated(HttpServletRequest request) {
        return getCurrentUser(request).isPresent();
    }

    public boolean isAdmin(HttpServletRequest request) {
        return getCurrentUser(request)
                .map(AuthenticatedUser::isAdmin)
                .orElse(false);
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        persistentSessions.revoke(getSessionTokenHash(session), getCookieHash(request));

        if (session != null) {
            session.invalidate();
        }
        request.removeAttribute(VERIFIED_USER);
        writeCookie(request, response, "", 0);
    }

    private void bindSession(HttpServletRequest request, String tokenHash, AuthenticatedUser user) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(SESSION_TOKEN_HASH, tokenHash);
        session.setMaxInactiveInterval(SESSION_TIMEOUT);
        csrfService.generateToken(session);
        request.setAttribute(VERIFIED_USER, new VerifiedUser(tokenHash, user));
    }

    private String getCookieHash(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NAME.equals(cookie.getName()) && cookie.getValue() != null
                        && TOKEN_FORMAT.matcher(cookie.getValue()).matches()) {
                    return hash(cookie.getValue());
                }
            }
        }
        return null;
    }

    private void writeCookie(HttpServletRequest request, HttpServletResponse response, String token, int maxAge) {
        String path = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        String secure = request.isSecure() || ApplicationOrigin.isSecure() ? "; Secure" : "";
        response.addHeader("Set-Cookie", COOKIE_NAME + "=" + token + "; Path=" + path
                + "; Max-Age=" + maxAge + "; HttpOnly; SameSite=Lax" + secure);
    }

    private String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    private record VerifiedUser(String tokenHash, AuthenticatedUser user) {
    }
}
