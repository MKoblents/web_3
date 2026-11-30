package org.example.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AreaVersionDto;
import org.example.dto.CheckRequest;
import org.example.dto.CheckResponse;
import org.example.dto.ValidationError;
import org.example.exception.PointValidationException;
import org.example.service.AreaCheckService;
import org.example.service.AreaVersionService;
import org.example.service.SessionService;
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
    private AreaVersionService areaVersionService;
    private AreaVersionDto currentArea;

    @Inject
    private HistoryBean historyBean;

    private Double x;
    private Double y;
    private Double r;

    private CheckResponse result;

    @PostConstruct
    public void init() {
        r = 1.0;
        currentArea = areaVersionService.getCurrentArea();
    }
    public AreaVersionDto getCurrentArea() {
        return currentArea;
    }
    @Inject
    private SessionService sessionService;

    public void selectRadius(Double radius) {
        if (CoordinateRules.isValidR(radius)) {
            r = radius;
        }
    }

    public void check() {
        result = null;

        FacesContext context = FacesContext.getCurrentInstance();
        HttpServletRequest httpRequest = (HttpServletRequest) context.getExternalContext().getRequest();

        try {
            Long userId = sessionService.requireUserId(httpRequest);
            CheckRequest request = new CheckRequest(x, y, r);
            result = areaCheckService.check(userId, request);
            currentArea = areaVersionService.getPublishedArea(result.areaVersionId());
            historyBean.firstPage();

        } catch (PointValidationException e) {
            for (ValidationError error : e.getErrors()) {
                context.addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        error.field() + ": " + error.message(),
                        null
                ));
            }

            context.validationFailed();

        } catch (SecurityException e) {
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Необходимо войти в систему",
                    null
            ));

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