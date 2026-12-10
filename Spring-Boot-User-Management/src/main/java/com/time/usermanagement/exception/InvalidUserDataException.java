package com.time.usermanagement.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thrown when incoming user input fails domain or field validation rules.
 */
public class InvalidUserDataException extends RuntimeException {

    private final Map<String, String> validationErrors;

    public InvalidUserDataException(String message, Map<String, String> validationErrors) {
        super(message);
        this.validationErrors = validationErrors == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(validationErrors));
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }
}
