package org.example.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import org.example.dto.CheckResponse;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@SessionScoped
public class HistoryBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final int MAX_RESULTS = 500;

    private final List<CheckResponse> results = new ArrayList<>();

    public synchronized void add(CheckResponse result) {
        results.add(0, result);

        if (results.size() > MAX_RESULTS) {
            results.remove(results.size() - 1);
        }
    }

    public synchronized List<CheckResponse> getResults() {
        return List.copyOf(results);
    }

    public synchronized boolean isHistoryEmpty() {
        return results.isEmpty();
    }

    public synchronized int getSize() {
        return results.size();
    }
}