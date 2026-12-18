package org.example.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "comparison_reports")
public class ComparisonReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_a_id", nullable = false, updatable = false)
    private AreaVersion areaA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_b_id", nullable = false, updatable = false)
    private AreaVersion areaB;

    @Column(nullable = false)
    private double r;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "both_hit", nullable = false)
    private int bothHit;

    @Column(name = "both_miss", nullable = false)
    private int bothMiss;

    @Column(name = "gained_hits", nullable = false)
    private int gainedHits;

    @Column(name = "lost_hits", nullable = false)
    private int lostHits;

    protected ComparisonReport(){}

    public ComparisonReport(User user, AreaVersion areaA, AreaVersion areaB, double r,
                            Instant createdAt, int bothHit, int bothMiss,int gainedHits, int lostHits ){
        this.user=user;
        this.areaA=areaA;
        this.areaB = areaB;
        this.r = r;
        this.createdAt = createdAt;
        this.bothHit = bothHit;
        this.bothMiss = bothMiss;
        this.gainedHits=gainedHits;
        this.lostHits=lostHits;
    }

    public AreaVersion getAreaA() {
        return areaA;
    }

    public AreaVersion getAreaB() {
        return areaB;
    }

    public double getR() {
        return r;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getId() {
        return id;
    }

    public int getBothHit() {
        return bothHit;
    }

    public User getUser() {
        return user;
    }

    public int getBothMiss() {
        return bothMiss;
    }

    public int getGainedHits() {
        return gainedHits;
    }

    public int getLostHits() {
        return lostHits;
    }
}
