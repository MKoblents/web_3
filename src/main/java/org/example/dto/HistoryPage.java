package org.example.dto;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public record HistoryPage(
        List<HistoryItem> items,
        long totalItems,
        int page,
        int pageSize
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public HistoryPage {
        items = List.copyOf(items);
    }

    public long totalPages() {
        return totalItems / pageSize
                + (totalItems % pageSize == 0 ? 0 : 1);
    }

    public boolean hasNext() {
        return (long) page + 1 < totalPages();
    }

    public boolean hasPrevious() {
        return page > 0;
    }
}
