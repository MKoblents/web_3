package org.example.dto;

import org.example.entity.UserRole;

public record UserSummary(Long id, String username, UserRole role) {

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}
