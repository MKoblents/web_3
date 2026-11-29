package org.example.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.example.dto.CheckRequest;
import org.example.dto.CheckResponse;
import org.example.exception.PointValidationException;
import org.example.service.AreaCheckService;
import org.example.validation.CoordinateRules;

import java.io.Serial;
import java.io.Serializable;

@Named
@ViewScoped
public class CheckBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Inject
    private AreaCheckService areaCheckService;

    @Inject
    private HistoryBean historyBean;

    private Double x;
    private Double y;
    private Double r;

    private CheckResponse result;

    @PostConstruct
    public void init() {
        r = 1.0;
    }

    public void selectRadius(Double radius) {
        if (CoordinateRules.isValidR(radius)) {
            r = radius;
        }
    }

    public void check() {
        result = null;

        try {
            CheckRequest request = new CheckRequest(x, y, r);
            result = areaCheckService.check(request);
            historyBean.add(result);

        } catch (PointValidationException e) {
            FacesContext context = FacesContext.getCurrentInstance();

            for (var error : e.getErrors()) {
                context.addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        error.field() + ": " + error.message(),
                        null
                ));
            }

            context.validationFailed();
        }
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getR() {
        return r;
    }

    public void setR(Double r) {
        this.r = r;
    }

    public CheckResponse getResult() {
        return result;
    }

    public boolean isHasResult() {
        return result != null;
    }

    public String getResultText() {
        if (result == null) {
            return "";
        }

        return result.hit() ? "Попадание" : "Промах";
    }
}