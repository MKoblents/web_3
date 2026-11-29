package org.example.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "check_results")
public class CheckResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private double x;

    @Column(nullable = false)
    private double y;

    @Column(nullable = false)
    private double r;

    @Column(nullable = false)
    private boolean hit;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt;

    @Column(name = "execution_time_ns", nullable = false)
    private long executionTimeNs;

    protected CheckResult() {
    }

    public CheckResult(double x, double y, double r, boolean hit, long executionTimeNs) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.executionTimeNs = executionTimeNs;
        this.checkedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }

    public long getExecutionTimeNs() {
        return executionTimeNs;
    }
}