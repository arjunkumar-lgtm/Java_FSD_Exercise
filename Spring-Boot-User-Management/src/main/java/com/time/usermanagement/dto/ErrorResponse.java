package com.time.usermanagement.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Standard payload returned when an API request fails.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        Map<String, String> validationErrors
) {
    /**
     * Creates an error response without field-level validation details.
     */
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(status, error, message, path, Instant.now(), Map.of());
    }

    /**
     * Creates an error response including field-level validation errors.
     */
    public static ErrorResponse of(int status, String error, String message, String path,
                                   Map<String, String> validationErrors) {
        return new ErrorResponse(
                status,
                error,
                message,
                path,
                Instant.now(),
                validationErrors == null ? Map.of() : Map.copyOf(validationErrors)
        );
    }
}
