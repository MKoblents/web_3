package org.example.filter;

import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.service.CsrfService;

import java.io.IOException;
import java.net.URI;
import java.util.Set;

public class CsrfFilter implements Filter {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    @Inject
    private CsrfService csrfService;

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        if (SAFE_METHODS.contains(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String path = httpRequest.getServletPath();
        boolean apiRequest = path.equals("/api") || path.startsWith("/api/");
        boolean lab4Request = path.equals("/lab4") || path.startsWith("/lab4/");

        if (apiRequest) {
            String token = httpRequest.getHeader(CsrfService.TOKEN_HEADER);

            if (!csrfService.verifyToken(httpRequest.getSession(false), token)) {
                reject(httpResponse, true);
                return;
            }
        } else if (lab4Request) {
            String token = httpRequest.getParameter(CsrfService.TOKEN_ATTRIBUTE);

            if (!csrfService.verifyToken(httpRequest.getSession(false), token)) {
                reject(httpResponse, false);
                return;
            }
        } else if (!isSameOrigin(httpRequest)) {
            reject(httpResponse, false);
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isSameOrigin(HttpServletRequest request) {
        String source = request.getHeader("Origin");

        if (source == null) {
            source = request.getHeader("Referer");
        }

        if (source == null) {
            return false;
        }

        try {
            URI uri = URI.create(source);

            int port = uri.getPort();

            if (port == -1) {
                port = "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
            }

            return request.getScheme().equalsIgnoreCase(uri.getScheme())
                    && request.getServerName().equalsIgnoreCase(uri.getHost())
                    && request.getServerPort() == port;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private void reject(HttpServletResponse response, boolean apiRequest) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        if (apiRequest) {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"error\":\"Invalid CSRF token\"}");
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}