package org.example.entity;

import jakarta.persistence.*;
import org.example.models.AreaTransform;

import java.time.Instant;

@Entity
@Table(name = "area_versions")
public class AreaVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_number", unique = true)
    private Long versionNumber;

    @Column(nullable = false)
    private double dx;

    @Column(nullable = false)
    private double dy;

    @Column(nullable = false)
    private double angle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AreaStatus status;

    @Version
    @Column(name = "lock_version", nullable = false)
    private long lockVersion;

    @Column(name = "published_at")
    private Instant publishedAt;

    protected AreaVersion() {
    }

    public AreaVersion(double dx, double dy, double angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = AreaTransform.normalizeAngle(angle);
        this.status = AreaStatus.DRAFT;
    }

    public void updateTransform(double dx, double dy, double angle) {
        ensureDraft();

        this.dx = dx;
        this.dy = dy;
        this.angle = AreaTransform.normalizeAngle(angle);
    }

    public void publish(long versionNumber) {
        ensureDraft();

        if (versionNumber <= 0) {
            throw new IllegalArgumentException("Invalid version number");
        }

        this.versionNumber = versionNumber;
        this.angle = AreaTransform.normalizeAngle(angle);
        this.status = AreaStatus.PUBLISHED;
        this.publishedAt = Instant.now();
    }

    private void ensureDraft() {
        if (status != AreaStatus.DRAFT) {
            throw new IllegalStateException("Published area cannot be modified");
        }
    }

    public AreaTransform toTransform() {
        return new AreaTransform(dx, dy, angle);
    }

    public Long getId() {
        return id;
    }

    public Long getVersionNumber() {
        return versionNumber;
    }

    public double getDx() {
        return dx;
    }

    public double getDy() {
        return dy;
    }

    public double getAngle() {
        return angle;
    }

    public AreaStatus getStatus() {
        return status;
    }

    public long getLockVersion() {
        return lockVersion;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}
