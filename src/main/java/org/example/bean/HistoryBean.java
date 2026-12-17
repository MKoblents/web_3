package org.example.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AreaVersionDto;
import org.example.dto.HistoryFilter;
import org.example.dto.HistoryItem;
import org.example.dto.HistoryPage;
import org.example.dto.HistorySortField;
import org.example.dto.SortDirection;
import org.example.service.AreaVersionService;
import org.example.service.HistoryService;
import org.example.service.SessionService;

import java.io.Serial;
import java.io.Serializable;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

@Named
@ViewScoped
public class HistoryBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Inject
    private HistoryService historyService;

    @Inject
    private SessionService sessionService;

    @Inject
    private AreaVersionService areaVersionService;

    private int page = 0;
    private int pageSize = 10;

    private Long areaVersionId;
    private String hitFilter = "ALL";

    private String from;
    private String to;
    private String timeZone = "UTC";

    private HistorySortField sortField = HistorySortField.CHECKED_AT;
    private SortDirection sortDirection = SortDirection.DESC;

    private HistoryFilter activeFilter = HistoryFilter.defaults();

    private HistoryPage historyPage;
    private List<AreaVersionDto> areaVersions;

    @PostConstruct
    public void init() {
        refresh();
    }

    public void refresh() {
        Long userId = sessionService.requireUserId(getRequest());

        areaVersions = areaVersionService.getPublishedAreas();

        historyPage = historyService.getHistory(
                userId,
                page,
                pageSize,
                activeFilter
        );

        page = historyPage.page();
    }

    public void applyFilters() {
        try {
            ZoneId zone = ZoneId.of(timeZone);
            HistoryFilter filter = new HistoryFilter(
                    areaVersionId,
                    parseHitFilter(),
                    parseDateTime(from, zone, false),
                    parseDateTime(to, zone, true),
                    sortField,
                    sortDirection
            );

            activeFilter = filter;

            firstPage();
        } catch (IllegalArgumentException | DateTimeException e) {
            addError(
                    "Проверьте даты и часовой пояс. Указанное время должно существовать, " +
                            "а начало периода — быть не позже окончания."
            );
        }
    }

    public void resetFilters() {
        areaVersionId = null;
        hitFilter = "ALL";

        from = null;
        to = null;

        sortField = HistorySortField.CHECKED_AT;
        sortDirection = SortDirection.DESC;

        activeFilter = HistoryFilter.defaults();

        firstPage();
    }

    public void sortBy(String field) {
        HistorySortField selectedField;

        try {
            selectedField = HistorySortField.valueOf(field);
        } catch (IllegalArgumentException | NullPointerException e) {
            addError("Недопустимое поле сортировки");
            return;
        }

        if (sortField == selectedField) {
            sortDirection = sortDirection == SortDirection.ASC
                    ? SortDirection.DESC
                    : SortDirection.ASC;
        } else {
            sortField = selectedField;
            sortDirection = SortDirection.ASC;
        }

        activeFilter = new HistoryFilter(
                activeFilter.areaVersionId(),
                activeFilter.hit(),
                activeFilter.from(),
                activeFilter.to(),
                sortField,
                sortDirection
        );

        firstPage();
    }

    public String sortIndicator(String field) {
        if (!sortField.name().equals(field)) {
            return "";
        }

        return sortDirection == SortDirection.ASC
                ? " ↑"
                : " ↓";
    }

    public void nextPage() {
        if (historyPage.hasNext()) {
            page++;
            refresh();
        }
    }

    public void previousPage() {
        if (historyPage.hasPrevious()) {
            page--;
            refresh();
        }
    }

    public void firstPage() {
        page = 0;
        refresh();
    }

    public void changePageSize() {
        firstPage();
    }

    private Boolean parseHitFilter() {
        if (hitFilter == null || "ALL".equals(hitFilter)) {
            return null;
        }

        return switch (hitFilter) {
            case "HIT" -> true;
            case "MISS" -> false;
            default -> throw new IllegalArgumentException(
                    "Invalid hit filter"
            );
        };
    }

    private Instant parseDateTime(String value, ZoneId zone, boolean endOfRange) {
        if (value == null || value.isBlank()) {
            return null;
        }

        LocalDateTime localTime = LocalDateTime.parse(value);
        List<ZoneOffset> offsets = zone.getRules().getValidOffsets(localTime);
        if (offsets.isEmpty()) {
            throw new DateTimeException("Local time does not exist in the selected time zone");
        }

        return localTime.toInstant(offsets.get(endOfRange ? offsets.size() - 1 : 0));
    }

    private HttpServletRequest getRequest() {
        return (HttpServletRequest) FacesContext
                .getCurrentInstance()
                .getExternalContext()
                .getRequest();
    }

    private void addError(String message) {
        FacesContext context = FacesContext.getCurrentInstance();

        context.addMessage(
                null,
                new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        message,
                        null
                )
        );

        context.validationFailed();
    }

    public List<HistoryItem> getResults() {
        return historyPage.items();
    }

    public boolean isHistoryEmpty() {
        return historyPage.items().isEmpty();
    }

    public long getSize() {
        return historyPage.totalItems();
    }

    public int getCurrentPage() {
        return historyPage.totalItems() == 0
                ? 0
                : page + 1;
    }

    public long getTotalPages() {
        return historyPage.totalPages();
    }

    public boolean isHasNext() {
        return historyPage.hasNext();
    }

    public boolean isHasPrevious() {
        return historyPage.hasPrevious();
    }

    public List<AreaVersionDto> getAreaVersions() {
        return areaVersions;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public Long getAreaVersionId() {
        return areaVersionId;
    }

    public void setAreaVersionId(Long areaVersionId) {
        this.areaVersionId = areaVersionId;
    }

    public String getHitFilter() {
        return hitFilter;
    }

    public void setHitFilter(String hitFilter) {
        this.hitFilter = hitFilter;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone == null || timeZone.isBlank() ? "UTC" : timeZone;
    }

    public HistorySortField getSortField() {
        return sortField;
    }

    public SortDirection getSortDirection() {
        return sortDirection;
    }
}
