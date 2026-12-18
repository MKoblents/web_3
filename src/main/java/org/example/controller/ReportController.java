package org.example.controller;


import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AuthenticatedUser;
import org.example.service.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Controller
public class ReportController {

    final private SessionService sessionService;

    public ReportController(SessionService sessionService){
        this.sessionService = sessionService;
    }

    @GetMapping("/reports")
    public String showReports(Model model, HttpServletRequest httpServletRequest){
        AuthenticatedUser user = sessionService.getCurrentUser(httpServletRequest).orElseThrow((() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется вход")));
        model.addAttribute("pageTitle", "reports");
        model.addAttribute("user", user.username());
        return "lab4/reports";
    }
}
