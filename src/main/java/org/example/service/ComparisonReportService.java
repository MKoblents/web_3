package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.entity.AreaStatus;
import org.example.entity.AreaVersion;
import org.example.entity.User;
import org.example.repository.AreaVersionRepository;
import org.example.repository.UserRepository;
import org.example.validation.CoordinateRules;

@ApplicationScoped
public class ComparisonReportService {

    @Inject
    private AreaVersionRepository areaVersionRepository;

    @Inject
    private UserRepository userRepository;

    private User requireUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private void validateComparisonParameters(Long areaAId, Long areaBId, Double r) {
        if (areaAId == null || areaBId == null) {
            throw new IllegalArgumentException("Both area version IDs are required");
        }
        if (areaAId.equals(areaBId)) {
            throw new IllegalArgumentException("Area versions must be different");
        }
        if (!CoordinateRules.isValidR(r)) {
            throw new IllegalArgumentException("Invalid R");
        }
    }

    private AreaVersion requirePublishedArea(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Area version ID is required");
        }
        AreaVersion area = areaVersionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Area not found"));
        if (area.getStatus() != AreaStatus.PUBLISHED) {
            throw new IllegalArgumentException("Area is not published");
        }
        return area;
    }
}
