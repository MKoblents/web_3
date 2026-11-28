package org.example.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(
        name = "ControllerServlet",
        urlPatterns = "/api/*",
        loadOnStartup = 1
)
public class ControllerServlet extends HttpServlet {

    @Override
    protected void service(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        String path = request.getPathInfo();

        if (path == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (path) {
            case "/check" -> handleCheck(request, response);
            case "/history/export" -> handleExport(request, response);
            default -> response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
            );
        }
    }

    private void handleCheck(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        if (!isMethodAllowed(request, response, "POST")) {
            return;
        }

        writeResponse(response, "AreaCheckServlet route");
    }

    private void handleExport(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        if (!isMethodAllowed(request, response, "GET")) {
            return;
        }

        writeResponse(response, "HistoryExportServlet route");
    }

    private boolean isMethodAllowed(
            HttpServletRequest request,
            HttpServletResponse response,
            String allowedMethod
    ) throws IOException {

        response.setHeader("Allow", allowedMethod + ", OPTIONS");

        if ("OPTIONS".equals(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return false;
        }

        if (!allowedMethod.equals(request.getMethod())) {
            response.sendError(
                    HttpServletResponse.SC_METHOD_NOT_ALLOWED
            );
            return false;
        }

        return true;
    }

    private void writeResponse(
            HttpServletResponse response,
            String message
    ) throws IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().println(message);
    }
}