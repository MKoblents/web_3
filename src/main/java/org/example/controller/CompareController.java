package org.example.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.service.CsrfService;
import org.example.validation.CoordinateRules;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class CompareController {

    private final CsrfService csrfService;

    public CompareController(CsrfService csrfService) {
        this.csrfService = csrfService;
    }

    @GetMapping("/compare")
    public String showCompare(Model model, HttpServletRequest request) {
        model.addAttribute("pageTitle", "compare");
        model.addAttribute("csrfToken", csrfService.getToken(request.getSession(false)));
        model.addAttribute("R", CoordinateRules.R_VALUES);
        return "lab4/compare";
    }

    @PostMapping("/compare")
    public RedirectView compare() {
        var view = new RedirectView("/lab4/compare", true);
        view.setStatusCode(HttpStatus.SEE_OTHER);
        return view;
    }
}
