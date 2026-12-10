package com.time.usermanagement.exception;

/**
 * Thrown when attempting to register or update a user with an email already in use.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A user with email '" + email + "' already exists.");
    }
}
