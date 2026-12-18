package org.example.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AuthenticatedUser;
import org.example.repository.ComparisonReportCleaner;
import org.example.service.ComparisonReportReader;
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
    private final ComparisonReportCleaner comparisonReportCleaner;
    private final ComparisonReportReader comparisonReportReader;

    public ReportController(SessionService sessionService, CsrfService csrfService,
                            ComparisonReportCleaner comparisonReportCleaner, ComparisonReportReader comparisonReportReader) {
        this.sessionService = sessionService;
        this.csrfService = csrfService;
        this.comparisonReportCleaner = comparisonReportCleaner;
        this.comparisonReportReader = comparisonReportReader;
    }

    @GetMapping("/reports")
    public String showReports(Model model, HttpServletRequest request) {
        AuthenticatedUser user = getUser(request);
        model.addAttribute("pageTitle", "Отчеты");
        model.addAttribute("user", user.username());
        model.addAttribute("reportsPage", comparisonReportReader.listReports(user.id()));
        model.addAttribute("csrfToken", csrfService.getToken(request.getSession(false)));
        return "lab4/reports";
    }

    @GetMapping("/reports/{id}")
    public String showReportById(@PathVariable("id") Long reportId, HttpServletRequest request, Model model) {
        var report = comparisonReportReader.findReport(reportId, getUser(request).id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("pageTitle", "Отчет о сравнении");
        model.addAttribute("report", report);
        return "lab4/compare";
    }

    @PostMapping("/reports/clear")
    public RedirectView clearReports(HttpServletRequest request) {
        comparisonReportCleaner.clearReports(getUser(request).id());
        var view = new RedirectView("/lab4/reports", true);
        view.setStatusCode(HttpStatus.SEE_OTHER);
        return view;
    }

    private AuthenticatedUser getUser(HttpServletRequest request) {
        return sessionService.getCurrentUser(request)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется вход"));
    }
}
