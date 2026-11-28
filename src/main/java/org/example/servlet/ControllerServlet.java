package org.example.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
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
    ) throws ServletException, IOException {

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
    ) throws ServletException, IOException {

        if (!isMethodAllowed(request, response, "POST")) {
            return;
        }

        forward("AreaCheckServlet", request, response);
    }

    private void handleExport(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        if (!isMethodAllowed(request, response, "GET")) {
            return;
        }

        forward("HistoryExportServlet", request, response);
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

    private void forward(
            String servletName,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        RequestDispatcher dispatcher = getServletContext().getNamedDispatcher(servletName);

        if (dispatcher == null) {
            throw new ServletException(
                    "Servlet not found: " + servletName
            );
        }

        dispatcher.forward(request, response);
    }
}