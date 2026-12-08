package org.example.filter;

import jakarta.inject.Inject;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dto.AuthenticatedUser;
import org.example.json.JsonResponseWriter;
import org.example.service.SessionService;

import java.io.IOException;
import java.util.Optional;

public class AuthenticationFilter implements Filter {

    @Inject
    private SessionService sessionService;

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = getPath(httpRequest);

        if (path.equals("/health") || path.startsWith("/jakarta.faces.resource/")) {
            chain.doFilter(request, response);
            return;
        }

        Optional<AuthenticatedUser> user = sessionService.getCurrentUser(httpRequest);

        httpResponse.setHeader("Cache-Control", "no-store");

        if (user.isEmpty() && canRestore(httpRequest, path)) {
            user = sessionService.restore(httpRequest, httpResponse);
        }

        if (isPublicPath(path) || path.equals("/logout")) {
            chain.doFilter(request, response);
            return;
        }

        if (user.isEmpty()) {
            handleUnauthenticated(httpRequest, httpResponse, path);
            return;
        }

        if (isAdminPath(path) && !user.get().isAdmin()) {
            handleForbidden(httpResponse, path);
            return;
        }

        chain.doFilter(request, response);
    }

    private String getPath(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        String pathInfo = request.getPathInfo();

        return servletPath + (pathInfo == null ? "" : pathInfo);
    }

    private boolean isPublicPath(String path) {
        return path.isEmpty()
                || path.equals("/")
                || path.equals("/index.xhtml")
                || path.equals("/login.xhtml")
                || path.equals("/register.xhtml");
    }

    private boolean canRestore(HttpServletRequest request, String path) {
        return request.getDispatcherType() == DispatcherType.REQUEST && !path.equals("/logout")
                && ("GET".equals(request.getMethod()) || "HEAD".equals(request.getMethod())
                    || ("POST".equals(request.getMethod()) && path.endsWith(".xhtml")));
    }

    private boolean isApiPath(String path) {
        return path.equals("/api") || path.startsWith("/api/");
    }

    private boolean isAdminPath(String path) {
        return path.equals("/admin.xhtml")
                || path.equals("/users.xhtml")
                || path.equals("/admin")
                || path.startsWith("/admin/")
                || path.equals("/api/admin")
                || path.startsWith("/api/admin/");
    }

    private void handleUnauthenticated(
            HttpServletRequest request,
            HttpServletResponse response,
            String path
    ) throws IOException {

        if (isApiPath(path)) {
            JsonResponseWriter.writeError(response, 401, "Authentication required");
            return;
        }

        String loginUrl = request.getContextPath() + "/login.xhtml";

        if ("partial/ajax".equals(request.getHeader("Faces-Request"))) {
            response.setContentType("text/xml");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                            + "<partial-response><redirect url=\""
                            + loginUrl
                            + "\"/></partial-response>"
            );

            return;
        }

        response.sendRedirect(loginUrl);
    }

    private void handleForbidden(
            HttpServletResponse response,
            String path
    ) throws IOException {

        if (isApiPath(path)) {
            JsonResponseWriter.writeError(response, 403, "Access denied");
            return;
        }

        response.sendError(HttpServletResponse.SC_FORBIDDEN);
    }

}
