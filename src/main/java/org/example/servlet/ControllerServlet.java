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
    public void init() {
        getServletContext().log("ControllerServlet initialized");
    }

    @Override
    protected void doGet(//TODO
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().println("GET request received");
    }

    @Override
    protected void doPost(//TODO
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().println("POST request received");
    }

    @Override
    public void destroy() {
        getServletContext().log("ControllerServlet destroyed");
    }
}