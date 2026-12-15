package com.lawnpulse.lawnpulse.exception;

/**
 * Custom unchecked exception thrown when a user attempts to create a resource that
 * violates a uniqueness constraint—for example, registering with an email address
 * or username that is already taken.
 * Caught by the global exception handler and translated into an HTTP 409 (Conflict) ErrorResponse.
 */
public class DuplicateResourceException extends RuntimeException {

    // Passes a clear conflict description up to RuntimeException so it can be returned to the frontend
    public DuplicateResourceException(String message) {
        super(message);
    }
}