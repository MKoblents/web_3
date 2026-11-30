package org.example.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.HistoryItem;
import org.example.dto.HistoryPage;
import org.example.service.HistoryService;
import org.example.service.SessionService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class HistoryBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private HistoryService historyService;

    @Inject
    private SessionService sessionService;

    private int page = 0;
    private int pageSize = 10;

    private HistoryPage historyPage;

    @PostConstruct
    public void init() {
        refresh();
    }

    public void refresh() {
        Long userId = sessionService.requireUserId(getRequest());

        historyPage = historyService.getHistory(userId, page, pageSize);
        page = historyPage.page();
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

    private HttpServletRequest getRequest() {
        return (HttpServletRequest) FacesContext.getCurrentInstance()
                .getExternalContext().getRequest();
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
        return historyPage.totalItems() == 0 ? 0 : page + 1;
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

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}