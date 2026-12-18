package org.example.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AuthenticatedUser;
import org.example.service.CsrfService;
import org.example.service.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class ReportController {

    private final SessionService sessionService;
    private final CsrfService csrfService;

    public ReportController(SessionService sessionService, CsrfService csrfService) {
        this.sessionService = sessionService;
        this.csrfService = csrfService;
    }

    @GetMapping("/reports")
    public String showReports(Model model, HttpServletRequest request) {
        model.addAttribute("pageTitle", "reports");
        model.addAttribute("user", getUser(request).username());
        model.addAttribute("csrfToken", csrfService.getToken(request.getSession(false)));
        return "lab4/reports";
    }

    @GetMapping("/reports/{id}")
    public String showReportById(@PathVariable("id") Long reportId, HttpServletRequest request) {
        getUser(request);
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/reports/clear")
    public RedirectView clearReports() {
        var view = new RedirectView("/lab4/reports", true);
        view.setStatusCode(HttpStatus.SEE_OTHER);
        return view;
    }

    private AuthenticatedUser getUser(HttpServletRequest request) {
        return sessionService.getCurrentUser(request)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется вход"));
    }
}
