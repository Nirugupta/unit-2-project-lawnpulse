package com.lawnpulse.lawnpulse.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized JSON structure returned by the API when an error or validation failure occurs.
 * - @JsonInclude(NON_NULL) omits null fields from the JSON response so clients receive either
 *   a single "message" OR a "messages" map of field errors, without cluttering the payload.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final String timestamp;
    private final int status;
    private final String error;
    private final String message;
    private final Map<String, String> messages;

    /**
     * Constructor used for general errors with a single explanation message
     * (e.g., 404 Not Found, 401 Unauthorized, or business rule violations).
     */
    public ErrorResponse(int status, String error, String message) {
        this.timestamp = LocalDateTime.now().toString();
        this.status = status;
        this.error = error;
        this.message = message;
        this.messages = null;
    }

    /**
     * Constructor used for request validation errors (e.g., @Valid failures on DTOs),
     * mapping each invalid field name to its corresponding validation error message.
     */
    public ErrorResponse(int status, String error, Map<String, String> messages) {
        this.timestamp = LocalDateTime.now().toString();
        this.status = status;
        this.error = error;
        this.message = null;
        this.messages = messages;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getMessages() {
        return messages;
    }
}