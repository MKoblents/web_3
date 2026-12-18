package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "comparison_report_cleanup")
public class ComparisonReportCleanup {

    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "last_cleared_at", nullable = false)
    private Instant lastClearedAt;

    protected ComparisonReportCleanup() {
    }

    public ComparisonReportCleanup(Long userId, Instant lastClearedAt) {
        this.userId = userId;
        this.lastClearedAt = lastClearedAt;
    }

    public Long getUserId() {
        return userId;
    }

    public Instant getLastClearedAt() {
        return lastClearedAt;
    }

    public void markClearedAt(Instant lastClearedAt) {
        this.lastClearedAt = lastClearedAt;
    }
}
