package com.lawnpulse.lawnpulse.dto;

/**
 * Data Transfer Object (DTO) sent back to the frontend whenever a lawn/garden care task
 * is retrieved, created, updated, or marked complete. Keeps the JSON payload clean and
 * decoupled from the internal JPA Task entity (preventing circular User <-> Task serialization).
 */
public class TaskResponse {

    private Long id;
    private Long userId;
    private String title;
    private String frequency;
    private String status;

    // Constructs an immutable task response payload populated from a saved Task entity
    public TaskResponse(Long id, Long userId, String title, String frequency, String status) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.frequency = frequency;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getStatus() {
        return status;
    }
}