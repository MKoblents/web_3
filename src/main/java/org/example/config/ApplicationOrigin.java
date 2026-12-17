package org.example.config;

import java.net.URI;

public final class ApplicationOrigin {

    private static final URI CONFIGURED = parse(System.getenv("APP_ORIGIN"));

    private ApplicationOrigin() {
    }

    public static void requireConfigured() {
        if (CONFIGURED == null || CONFIGURED.getPort() > 65535 || CONFIGURED.getPort() == 0
                || !CONFIGURED.getRawPath().isEmpty() || CONFIGURED.getRawQuery() != null
                || CONFIGURED.getRawFragment() != null) {
            throw new IllegalStateException("APP_ORIGIN must be an HTTP(S) origin without path, query or fragment");
        }
    }

    public static boolean matches(String source) {
        URI candidate = parse(source);
        return CONFIGURED != null && candidate != null
                && CONFIGURED.getScheme().equalsIgnoreCase(candidate.getScheme())
                && CONFIGURED.getHost().equalsIgnoreCase(candidate.getHost())
                && port(CONFIGURED) == port(candidate);
    }

    public static boolean isSecure() {
        return CONFIGURED != null && "https".equalsIgnoreCase(CONFIGURED.getScheme());
    }

    private static URI parse(String value) {
        if (value == null) {
            return null;
        }
        try {
            URI uri = URI.create(value);
            String scheme = uri.getScheme();
            return ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))
                    && uri.getHost() != null && uri.getUserInfo() == null ? uri : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static int port(URI uri) {
        return uri.getPort() != -1 ? uri.getPort() : "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }
}
