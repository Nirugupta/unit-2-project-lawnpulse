package com.lawnpulse.lawnpulse.exception;

/**
 * Custom unchecked exception thrown when a requested record cannot be found in the database—
 * for example, when looking up a user ID, garden item ID, or care task ID that does not exist.
 * Caught by GlobalExceptionHandler and translated into an HTTP 404 (Not Found) ErrorResponse.
 */
public class ResourceNotFoundException extends RuntimeException {

    // Passes a specific "not found" message (e.g., "User not found with id: 5") up to RuntimeException
    public ResourceNotFoundException(String message) {
        super(message);
    }
}