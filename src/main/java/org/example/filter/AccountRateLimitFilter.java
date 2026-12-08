package org.example.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

public class AccountRateLimitFilter implements Filter {

    private static final int MAX_ADDRESSES = 4096;
    private static final int MAX_ATTEMPTS = 20;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final Map<String, Window> attempts = new LinkedHashMap<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var httpRequest = (HttpServletRequest) request;
        if ("POST".equals(httpRequest.getMethod()) && !allow(httpRequest.getRemoteAddr())) {
            var httpResponse = (HttpServletResponse) response;
            httpResponse.setHeader("Retry-After", Long.toString(WINDOW.toSeconds()));
            httpResponse.sendError(429, "Too many login or registration attempts");
            return;
        }
        chain.doFilter(request, response);
    }

    private synchronized boolean allow(String address) {
        long now = System.nanoTime();
        var iterator = attempts.values().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().start() < WINDOW.toNanos()) {
                break;
            }
            iterator.remove();
        }

        Window window = attempts.get(address);
        if (window == null) {
            if (attempts.size() >= MAX_ADDRESSES) {
                return false;
            }
            attempts.put(address, new Window(now, 1));
        } else if (window.count() >= MAX_ATTEMPTS) {
            return false;
        } else {
            attempts.put(address, new Window(window.start(), window.count() + 1));
        }
        return true;
    }

    private record Window(long start, int count) {
    }
}
