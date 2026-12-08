package org.example.servlet;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.service.SessionService;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Inject
    private SessionService sessionService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) {
        sessionService.logout(request, response);
        response.setHeader("Location", request.getContextPath() + "/login.xhtml");
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
    }
}
