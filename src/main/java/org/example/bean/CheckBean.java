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
import org.example.dto.HistoryItem;
import org.example.dto.ValidationError;
import org.example.exception.PointValidationException;
import org.example.service.AreaCheckService;
import org.example.service.AreaVersionService;
import org.example.service.HistoryService;
import org.example.service.SessionService;
import org.example.validation.CoordinateRules;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Named
@ViewScoped
public class CheckBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Inject
    private HistoryService historyService;
    private HistoryItem historicalResult;
    private AreaVersionDto historicalArea;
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
    private Long submittedAreaId;
    private Double submittedRadius;

    private CheckResponse result;

    @PostConstruct
    public void init() {
        r = 3.0;
        currentArea = areaVersionService.getCurrentArea();
    }
    public AreaVersionDto getCurrentArea() {
        return currentArea;
    }
    @Inject
    private SessionService sessionService;

    public void selectRadius(Double radius) {
        if (!isHistoryMode() && CoordinateRules.isValidR(radius) && !Objects.equals(r, radius)) {
            r = radius;
            result = null;
        }
    }
    public void viewHistoricalResult(Long resultId) {
        FacesContext context = FacesContext.getCurrentInstance();

        HttpServletRequest request = (HttpServletRequest) context
                .getExternalContext().getRequest();

        try {
            Long userId = sessionService.requireUserId(request);

            HistoryItem item = historyService.getHistoryItem(userId, resultId);
            AreaVersionDto area = areaVersionService.getPublishedArea(item.areaVersionId());

            historicalResult = item;
            historicalArea = area;

        } catch (IllegalArgumentException | SecurityException e) {
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Не удалось загрузить результат проверки",
                    null
            ));

            context.validationFailed();
        }
    }
    public boolean isHistoryMode() {
        return historicalResult != null;
    }

    public HistoryItem getHistoricalResult() {
        return historicalResult;
    }

    public AreaVersionDto getDisplayedArea() {
        return isHistoryMode() ? historicalArea : currentArea;
    }

    public Double getDisplayedRadius() {
        return isHistoryMode() ? historicalResult.r() : r;
    }

    public void exitHistoryMode() {
        currentArea = areaVersionService.getCurrentArea();

        historicalResult = null;
        historicalArea = null;
        result = null;
    }

    public void check() {
        if (isHistoryMode()) {
            FacesContext context = FacesContext.getCurrentInstance();

            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Сначала вернитесь к актуальной области",
                    null
            ));

            context.validationFailed();
            return;
        }
        result = null;

        FacesContext context = FacesContext.getCurrentInstance();
        HttpServletRequest httpRequest = (HttpServletRequest) context.getExternalContext().getRequest();

        try {
            Long userId = sessionService.requireUserId(httpRequest);
            CheckRequest request = new CheckRequest(x, y, submittedRadius);
            result = areaCheckService.check(userId, request, submittedAreaId);
            if (!currentArea.id().equals(result.areaVersionId())) {
                currentArea = areaVersionService.getPublishedArea(result.areaVersionId());
            }
            r = result.r();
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

        } catch (IllegalArgumentException e) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            context.validationFailed();
        } catch (SecurityException e) {
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Необходимо войти в систему",
                    null
            ));

            context.validationFailed();
        } finally {
            submittedAreaId = null;
            submittedRadius = null;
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

    public Long getSubmittedAreaId() {
        return getDisplayedArea().id();
    }

    public void setSubmittedAreaId(Long submittedAreaId) {
        this.submittedAreaId = submittedAreaId;
    }

    public Double getSubmittedRadius() {
        return r;
    }

    public void setSubmittedRadius(Double submittedRadius) {
        this.submittedRadius = submittedRadius;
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

        return "%s · X: %s · Y: %s · R: %s · версия №%s".formatted(
                result.hit() ? "Попадание" : "Промах",
                result.x(), result.y(), result.r(), result.areaVersionNumber());
    }
    public void refreshArea() {
        AreaVersionDto latestArea = areaVersionService.getCurrentArea();

        if (!Objects.equals(currentArea.id(), latestArea.id())) {
            currentArea = latestArea;
            result = null;
        }
    }
}
