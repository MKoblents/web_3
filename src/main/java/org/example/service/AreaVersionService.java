package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import org.example.dto.AreaVersionDto;
import org.example.entity.AreaStatus;
import org.example.entity.AreaVersion;
import org.example.entity.User;
import org.example.entity.UserRole;
import org.example.event.AreaPublishedEvent;
import org.example.event.DraftUpdatedEvent;
import org.example.exception.DraftConflictException;
import org.example.repository.AreaVersionRepository;
import org.example.repository.UserRepository;

import java.util.List;

@ApplicationScoped
public class AreaVersionService {

    @Inject
    private AreaVersionRepository areaVersionRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private Event<AreaPublishedEvent> areaPublishedEvent;
    @Inject
    private Event<DraftUpdatedEvent> draftUpdatedEvent;

    @Transactional
    public AreaVersionDto createDraft(Long userId) {
        requireAdmin(userId);

        AreaVersion current = areaVersionRepository.findLatestPublished()
                .orElseThrow(() -> new IllegalStateException("No published area"));

        AreaVersion draft = new AreaVersion(
                current.getDx(),
                current.getDy(),
                current.getAngle()
        );

        areaVersionRepository.save(draft);
        areaVersionRepository.flush();

        draftUpdatedEvent.fire(new DraftUpdatedEvent(draft.getId()));

        return toDto(draft);
    }

    @Transactional
    public AreaVersionDto updateDraft(
            Long userId,
            Long draftId,
            double dx,
            double dy,
            double angle,
            long expectedLockVersion
    ) {
        requireAdmin(userId);
        validateTransform(dx, dy, angle);

        try {
            AreaVersion draft = requireDraft(draftId);

            validateLockVersion(draft, expectedLockVersion);

            draft.updateTransform(dx, dy, angle);

            areaVersionRepository.flush();
            draft.updateTransform(dx, dy, angle);

            areaVersionRepository.flush();

            draftUpdatedEvent.fire(new DraftUpdatedEvent(draft.getId()));

            return toDto(draft);
        } catch (OptimisticLockException e) {
            throw new DraftConflictException(e);
        }
    }

    @Transactional
    public AreaVersionDto publish(Long userId, Long draftId, long expectedLockVersion) {
        requireAdmin(userId);

        try {
            areaVersionRepository.lockPublication();

            AreaVersion draft = requireDraft(draftId);

            AreaVersion latest = areaVersionRepository.findLatestPublished()
                .orElseThrow(() -> new IllegalStateException("No published area"));

            long nextVersion = Math.addExact(latest.getVersionNumber(), 1L);

            draft.publish(nextVersion);

            areaVersionRepository.flush();

            areaPublishedEvent.fire(new AreaPublishedEvent(draft.getId()));

            return toDto(draft);
        } catch (OptimisticLockException e) {
            throw new DraftConflictException(e);
        }
    }

    @Transactional
    public AreaVersionDto getCurrentArea() {
        AreaVersion area = areaVersionRepository.findLatestPublished()
                .orElseThrow(() -> new IllegalStateException("No published area"));

        return toDto(area);
    }

    @Transactional
    public List<AreaVersionDto> getPublishedAreas() {
        return areaVersionRepository.findAllPublished()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public List<AreaVersionDto> getDrafts(Long userId) {
        requireAdmin(userId);

        return areaVersionRepository.findAllDrafts()
                .stream()
                .map(this::toDto)
                .toList();
    }

    private AreaVersion requireDraft(Long draftId) {
        AreaVersion draft = areaVersionRepository.findById(draftId)
                .orElseThrow(() -> new IllegalArgumentException("Area not found"));

        if (draft.getStatus() != AreaStatus.DRAFT) {
            throw new DraftConflictException();
        }

        return draft;
    }

    private void requireAdmin(Long userId) {
        if (userId == null) {
            throw new SecurityException("Authentication required");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new SecurityException("User not found"));

        if (user.getRole() != UserRole.ADMIN) {
            throw new SecurityException("Administrator access required");
        }
    }

    private void validateTransform(double dx, double dy, double angle) {
        if (!Double.isFinite(dx) ||
                !Double.isFinite(dy) ||
                !Double.isFinite(angle)) {
            throw new IllegalArgumentException("Transform must contain finite numbers");
        }
    }

    private AreaVersionDto toDto(AreaVersion area) {
        return new AreaVersionDto(
                area.getId(),
                area.getVersionNumber(),
                area.getDx(),
                area.getDy(),
                area.getAngle(),
                area.getStatus(),
                area.getLockVersion(),
                area.getPublishedAt()
        );
    }
    @Transactional
    public AreaVersionDto getPublishedArea(Long areaId) {
        if (areaId == null) {
            throw new IllegalArgumentException("Area ID is required");
        }

        AreaVersion area = areaVersionRepository.findById(areaId)
                .orElseThrow(() -> new IllegalArgumentException("Area not found"));

        if (area.getStatus() != AreaStatus.PUBLISHED) {
            throw new IllegalArgumentException("Area is not published");
        }

        return toDto(area);
    }
    private void validateLockVersion(AreaVersion draft, long expectedLockVersion) {
        if (draft.getLockVersion() != expectedLockVersion) {
            throw new DraftConflictException();
        }
    }
}