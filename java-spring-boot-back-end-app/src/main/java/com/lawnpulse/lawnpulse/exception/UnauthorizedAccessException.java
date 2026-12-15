package com.lawnpulse.lawnpulse.exception;

/**
 * Custom unchecked exception thrown when an authentication or ownership check fails—
 * for example, when login credentials are invalid or a user attempts to access or modify
 * a garden item or care task that belongs to another user.
 * Caught by the global exception handler and translated into an HTTP 401/403 ErrorResponse.
 */
public class UnauthorizedAccessException extends RuntimeException {

    // Passes a descriptive reason message up to RuntimeException so it can be logged or returned to the client
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}