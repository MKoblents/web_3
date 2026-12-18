package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "comparison_changed_points")
public class ComparisonChangedPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false, updatable = false)
    private ComparisonReport report;

    @Column(nullable = false)
    private double x;

    @Column(nullable = false)
    private double y;

    @Column(name = "hit_a", nullable = false)
    private boolean hitA;

    @Column(name = "hit_b", nullable = false)
    private boolean hitB;

    protected ComparisonChangedPoint() {
    }

    public ComparisonChangedPoint(ComparisonReport report, double x, double y, boolean hitA, boolean hitB) {
        this.report = report;
        this.x = x;
        this.y = y;
        this.hitA = hitA;
        this.hitB = hitB;
    }

    public Long getId() {
        return id;
    }

    public ComparisonReport getReport() {
        return report;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean isHitA() {
        return hitA;
    }

    public boolean isHitB() {
        return hitB;
    }
}
