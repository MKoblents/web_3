package org.example.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.dto.AreaVersionDto;
import org.example.dto.AuthenticatedUser;
import org.example.logic.AreaOutline;
import org.example.models.ComparisonForm;
import org.example.service.ComparisonReportCreator;
import org.example.service.CsrfService;
import org.example.service.PublishedAreaCatalog;
import org.example.service.SessionService;
import org.example.validation.CoordinateRules;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@Controller
public class CompareController {

    private static final String COMPARISON_VIEW = "lab4/compare";

    private final CsrfService csrfService;
    private final PublishedAreaCatalog publishedAreaCatalog;
    private final ComparisonReportCreator comparisonReportCreator;
    private final SessionService sessionService;

    public CompareController(CsrfService csrfService, PublishedAreaCatalog publishedAreaCatalog,
                             ComparisonReportCreator comparisonReportCreator, SessionService sessionService) {
        this.csrfService = csrfService;
        this.publishedAreaCatalog = publishedAreaCatalog;
        this.sessionService=sessionService;
        this.comparisonReportCreator=comparisonReportCreator;
    }

    @GetMapping("/compare")
    public String showCompare(Model model, HttpServletRequest request) {
        List<AreaVersionDto> publishedVersions = publishedAreaCatalog.getPublishedAreas();
        ComparisonForm form = new ComparisonForm();
        if (!publishedVersions.isEmpty()) {
            form.setAreaAId(publishedVersions.get(0).id());
        }
        if (publishedVersions.size() >= 2) {
            form.setAreaBId(publishedVersions.get(1).id());
        }
        form.setR(CoordinateRules.R_VALUES.get(0));
        model.addAttribute("comparisonForm", form);
        populateFormOptions(model, request, publishedVersions);
        return COMPARISON_VIEW;
    }

    @PostMapping("/compare")
    public ModelAndView compare(
            @Valid @ModelAttribute("comparisonForm") ComparisonForm form,
            BindingResult errors,
            Model model,
            HttpServletRequest request
    ) {
        List<AreaVersionDto> publishedVersions = publishedAreaCatalog.getPublishedAreas();
        validatePublishedVersion("areaAId", form.getAreaAId(), publishedVersions, errors);
        validatePublishedVersion("areaBId", form.getAreaBId(), publishedVersions, errors);

        if (!errors.hasFieldErrors("areaAId") && !errors.hasFieldErrors("areaBId")
                && form.getAreaAId().equals(form.getAreaBId())) {
            errors.rejectValue("areaBId", "sameVersion", "Выберите разные версии");
        }

        if (errors.hasErrors()) {
            populateFormOptions(model, request, publishedVersions);
            return new ModelAndView(COMPARISON_VIEW, model.asMap());
        }
        AuthenticatedUser user = sessionService.getCurrentUser(request)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется вход"));

        Long reportId = comparisonReportCreator.createReport(user.id(), form.getAreaAId(), form.getAreaBId(), form.getR());

        var view = new RedirectView("/lab4/reports/" + reportId, true);
        view.setStatusCode(HttpStatus.SEE_OTHER);
        view.setExposeModelAttributes(false);
        return new ModelAndView(view);
    }

    private void populateFormOptions(Model model, HttpServletRequest request, List<AreaVersionDto> publishedVersions) {
        model.addAttribute("pageTitle", "Сравнение версий");
        model.addAttribute("csrfToken", csrfService.getToken(request.getSession(false)));
        model.addAttribute("publishedVersions", publishedVersions);
        model.addAttribute("allowedRValues", CoordinateRules.R_VALUES);
        model.addAttribute("areaOutline", AreaOutline.UNIT_SVG_PATH);
    }

    private void validatePublishedVersion(
            String field, Long id, List<AreaVersionDto> publishedVersions, BindingResult errors
    ) {
        if (!errors.hasFieldErrors(field) && publishedVersions.stream().noneMatch(version -> version.id().equals(id))) {
            errors.rejectValue(field, "notPublished", "Выберите опубликованную версию");
        }
    }
}
