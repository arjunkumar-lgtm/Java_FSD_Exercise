package com.time.usermanagement.dto;

import java.time.Instant;

/**
 * Standard envelope for successful API responses.
 */
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Instant timestamp
) {
    /**
     * Creates a successful response wrapper with the current UTC timestamp.
     */
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }
}
