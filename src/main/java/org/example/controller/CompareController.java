package org.example.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.service.CsrfService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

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
        return "lab4/compare";
    }

    @PostMapping("/compare")
    public ResponseEntity<Void> compare() {
        return ResponseEntity.noContent().build();
    }
}
