package org.example.dto;

import org.example.entity.AreaStatus;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

public record AreaVersionDto(
        Long id,
        Long versionNumber,
        double dx,
        double dy,
        double angle,
        AreaStatus status,
        long lockVersion,
        Instant publishedAt
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}
