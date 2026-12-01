package org.example.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AreaVersionDto;
import org.example.exception.DraftConflictException;
import org.example.service.AreaVersionService;
import org.example.service.SessionService;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

@Named
@ViewScoped
public class AdminBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private boolean draftConflict;
    @Inject
    private AreaVersionService areaVersionService;

    @Inject
    private SessionService sessionService;

    private AreaVersionDto currentArea;
    private List<AreaVersionDto> drafts;
    private List<AreaVersionDto> publishedAreas;

    private Long selectedDraftId;
    private long lockVersion;

    private Double dx;
    private Double dy;
    private Double angle;

    private Double savedDx;
    private Double savedDy;
    private Double savedAngle;

    @PostConstruct
    public void init() {
        refresh();
    }

    public void refresh() {
        Long userId = getUserId();

        drafts = areaVersionService.getDrafts(userId);
        currentArea = areaVersionService.getCurrentArea();
        publishedAreas = areaVersionService.getPublishedAreas();
    }

    public void createDraft() {
        try {
            AreaVersionDto draft = areaVersionService.createDraft(getUserId());

            loadDraft(draft);
            refresh();

            addSuccess("Черновик создан");
        } catch (IllegalArgumentException | IllegalStateException e) {
            addError(e.getMessage());
        }
    }

    public void selectDraft(Long draftId) {
        try {
            AreaVersionDto draft = areaVersionService.getDrafts(getUserId())
                    .stream()
                    .filter(item -> item.id().equals(draftId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Черновик не найден"));

            loadDraft(draft);
        } catch (IllegalArgumentException | IllegalStateException e) {
            addError(e.getMessage());
        }
    }

    public void saveDraft() {
        if (draftConflict) {
            addError("Сначала загрузите актуальную версию черновика");
            return;
        }

        if (!validateForm()) {
            return;
        }

        try {
            AreaVersionDto saved = areaVersionService.updateDraft(getUserId(), selectedDraftId, dx, dy, angle, lockVersion);

            loadDraft(saved);
            refresh();

            addSuccess("Черновик сохранён");
        } catch (DraftConflictException e) {
            handleDraftConflict();
        } catch (IllegalArgumentException | IllegalStateException e) {
            addError(e.getMessage());
        }
    }

    public boolean isDraftConflict() {
        return draftConflict;
    }

    public void publishDraft() {
        if (draftConflict) {
            addError("Сначала загрузите актуальную версию черновика");
            return;
        }

        if (!validateForm()) {
            return;
        }

        if (isDirty()) {
            addError("Сначала сохраните изменения черновика");
            return;
        }

        try {
            AreaVersionDto published = areaVersionService.publish(getUserId(), selectedDraftId, lockVersion);

            clearSelection();
            refresh();

            addSuccess("Опубликована версия №" + published.versionNumber());
        } catch (DraftConflictException e) {
            handleDraftConflict();
        } catch (IllegalArgumentException | IllegalStateException e) {
            addError(e.getMessage());
        }
    }

    public void clearSelection() {
        selectedDraftId = null;
        lockVersion = 0;

        dx = null;
        dy = null;
        angle = null;

        savedDx = null;
        savedDy = null;
        savedAngle = null;

        draftConflict = false;
    }
    public void refreshFromNotification() {
        refresh();

        if (selectedDraftId == null) {
            return;
        }

        AreaVersionDto latest = drafts.stream()
                .filter(draft -> draft.id().equals(selectedDraftId))
                .findFirst()
                .orElse(null);

        if (latest == null || latest.lockVersion() != lockVersion) {
            draftConflict = true;
        }
    }

    private void handleDraftConflict() {
        draftConflict = true;
        refresh();
        addError("Черновик был изменён или опубликован в другой вкладке. Ваши изменения не сохранены.");
    }

    private void loadDraft(AreaVersionDto draft) {
        selectedDraftId = draft.id();
        lockVersion = draft.lockVersion();

        dx = draft.dx();
        dy = draft.dy();
        angle = draft.angle();

        savedDx = dx;
        savedDy = dy;
        savedAngle = angle;

        draftConflict = false;
    }

    public void reloadDraft() {
        if (selectedDraftId == null) {
            return;
        }
        refresh();
        AreaVersionDto latest = drafts.stream()
                .filter(draft -> draft.id().equals(selectedDraftId))
                .findFirst()
                .orElse(null);

        if (latest == null) {
            clearSelection();
            addError("Черновик больше недоступен для редактирования");
            return;
        }

        loadDraft(latest);

        addSuccess("Актуальная версия черновика загружена");
    }

    public boolean isDirty() {
        return !Objects.equals(dx, savedDx)
                || !Objects.equals(dy, savedDy)
                || !Objects.equals(angle, savedAngle);
    }

    private boolean validateForm() {
        if (selectedDraftId == null) {
            addError("Выберите черновик");
            return false;
        }

        if (dx == null || dy == null || angle == null) {
            addError("Заполните все поля");
            return false;
        }

        if (!Double.isFinite(dx) || !Double.isFinite(dy) || !Double.isFinite(angle)) {
            addError("Параметры должны быть конечными числами");
            return false;
        }

        return true;
    }

    private Long getUserId() {
        HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
                .getExternalContext().getRequest();

        return sessionService.requireUserId(request);
    }

    private void addSuccess(String message) {
        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, message, null)
        );
    }

    private void addError(String message) {
        FacesContext context = FacesContext.getCurrentInstance();

        context.addMessage(
                null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null)
        );

        context.validationFailed();
    }

    public AreaVersionDto getCurrentArea() {
        return currentArea;
    }

    public List<AreaVersionDto> getDrafts() {
        return drafts;
    }

    public List<AreaVersionDto> getPublishedAreas() {
        return publishedAreas;
    }

    public Long getSelectedDraftId() {
        return selectedDraftId;
    }

    public long getLockVersion() {
        return lockVersion;
    }

    public boolean isDraftSelected() {
        return selectedDraftId != null;
    }

    public Double getDx() {
        return dx;
    }

    public void setDx(Double dx) {
        this.dx = dx;
    }

    public Double getDy() {
        return dy;
    }

    public void setDy(Double dy) {
        this.dy = dy;
    }

    public Double getAngle() {
        return angle;
    }

    public void setAngle(Double angle) {
        this.angle = angle;
    }
}
