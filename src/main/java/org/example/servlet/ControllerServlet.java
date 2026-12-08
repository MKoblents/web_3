package org.example.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.json.JsonResponseWriter;

import java.io.IOException;
import java.util.List;

@WebServlet(
        name = "ControllerServlet",
        urlPatterns = "/api/*",
        loadOnStartup = 1
)
public class ControllerServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();

        if (path == null) {
            JsonResponseWriter.writeError(response, 404, "Not found");
            return;
        }

        switch (path) {
            case "/check" -> handleCheck(request, response);
            case "/history/export" -> handleExport(request, response);
            case "/history/points" -> {
                if (isMethodAllowed(request, response, List.of("GET"))) {
                    forward("HistoryPointsServlet", request, response);
                }
            }
            default -> JsonResponseWriter.writeError(response, 404, "Not found");
        }
    }

    private void handleCheck(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (isMethodAllowed(request, response, List.of("POST"))) {
            forward("AreaCheckServlet", request, response);
        }
    }

    private void handleExport(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (isMethodAllowed(request, response, List.of("GET", "HEAD"))) {
            forward("HistoryExportServlet", request, response);
        }
    }

    private boolean isMethodAllowed(HttpServletRequest request, HttpServletResponse response, List<String> methods) throws IOException {
        String allow = String.join(", ", methods) + ", OPTIONS";

        if ("OPTIONS".equals(request.getMethod())) {
            response.setHeader("Allow", allow);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return false;
        }

        if (!methods.contains(request.getMethod())) {
            response.setHeader("Allow", allow);
            JsonResponseWriter.writeError(response, 405, "Method not allowed");
            return false;
        }

        return true;
    }

    private void forward(String servletName, HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RequestDispatcher dispatcher = getServletContext().getNamedDispatcher(servletName);

        if (dispatcher == null) {
            throw new ServletException("Servlet not found: " + servletName);
        }

        dispatcher.forward(request, response);
    }
}
