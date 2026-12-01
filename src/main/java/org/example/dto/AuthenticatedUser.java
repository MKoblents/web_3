package org.example.dto;

import org.example.entity.UserRole;

import java.io.Serial;
import java.io.Serializable;

public record AuthenticatedUser(
        Long id,
        String username,
        UserRole role
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}
