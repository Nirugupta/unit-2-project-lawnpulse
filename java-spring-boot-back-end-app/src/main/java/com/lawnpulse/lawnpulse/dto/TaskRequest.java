package com.lawnpulse.lawnpulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object (DTO) representing the incoming JSON payload when creating or updating
 * a lawn/garden care task via POST / PUT endpoints.
 */
public class TaskRequest {

    // Short description of the care task (e.g., "Water Front Lawn", "Fertilize Roses")
    @NotBlank(message = "Task title is required")
    @Size(max = 100, message = "Task title cannot exceed 100 characters")
    private String title;

    // How often the task repeats (e.g., "Daily", "Weekly", "Monthly", "One-time")
    @NotBlank(message = "Frequency is required")
    @Size(max = 50, message = "Frequency cannot exceed 50 characters")
    private String frequency;

    // Current completion state of the task (e.g., "Pending", "Due", "Completed")
    @NotBlank(message = "Status is required")
    @Size(max = 50, message = "Status cannot exceed 50 characters")
    private String status;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}