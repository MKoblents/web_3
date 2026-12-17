package org.example.filter;

import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.config.ApplicationOrigin;
import org.example.json.JsonResponseWriter;
import org.example.service.CsrfService;

import java.io.IOException;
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

        if (apiRequest) {
            String token = httpRequest.getHeader(CsrfService.TOKEN_HEADER);

            if (!csrfService.verifyToken(httpRequest.getSession(false), token)) {
                reject(httpResponse, true);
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

        return ApplicationOrigin.matches(source);
    }

    private void reject(HttpServletResponse response, boolean apiRequest) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        if (apiRequest) {
            JsonResponseWriter.writeError(response, HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
