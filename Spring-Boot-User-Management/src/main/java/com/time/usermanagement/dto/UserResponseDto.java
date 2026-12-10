package com.time.usermanagement.dto;

import com.time.usermanagement.model.User;
import com.time.usermanagement.model.UserRole;
import java.time.Instant;

/**
 * Response payload exposing sanitized user details.
 */
public record UserResponseDto(
        Long id,
        String fullName,
        String email,
        String phone,
        UserRole role,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * Converts a {@link User} entity into a {@link UserResponseDto}.
     */
    public static UserResponseDto fromEntity(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
