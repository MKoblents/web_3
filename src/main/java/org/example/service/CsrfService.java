package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@ApplicationScoped
public class CsrfService {

    public static final String TOKEN_ATTRIBUTE = "csrfToken";
    public static final String TOKEN_HEADER = "X-CSRF-Token";

    private final SecureRandom random = new SecureRandom();

    public String generateToken(HttpSession session) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        session.setAttribute(TOKEN_ATTRIBUTE, token);

        return token;
    }

    public String getToken(HttpSession session) {
        if (session == null) {
            return null;
        }

        Object attribute = session.getAttribute(TOKEN_ATTRIBUTE);

        return attribute instanceof String token ? token : null;
    }

    public boolean verifyToken(HttpSession session, String providedToken) {
        String expectedToken = getToken(session);

        if (expectedToken == null || providedToken == null) {
            return false;
        }

        return MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8),
                providedToken.getBytes(StandardCharsets.UTF_8)
        );
    }
}