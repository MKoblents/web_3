package org.example.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "check_results")
public class CheckResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_version_id", nullable = false, updatable = false)
    private AreaVersion areaVersion;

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

    public CheckResult(User user, AreaVersion areaVersion, double x, double y,
                       double r, boolean hit, long executionTimeNs) {
        this.user = user;
        this.areaVersion = areaVersion;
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

    public User getUser() {
        return user;
    }

    public AreaVersion getAreaVersion() {
        return areaVersion;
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