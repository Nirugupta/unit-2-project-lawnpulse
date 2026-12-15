package com.lawnpulse.lawnpulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object (DTO) representing the incoming JSON payload when creating or updating
 * a garden item or yard zone via POST / PUT endpoints.
 */
public class ItemRequest {

    // Display name of the plant, lawn section, or garden feature (required, max 100 chars)
    @NotBlank(message = "Item name is required")
    @Size(max = 100, message = "Item name cannot exceed 100 characters")
    private String name;

    // Grouping label such as "Lawn", "Flower Bed", "Vegetable", or "Shrub" (required, max 50 chars)
    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category cannot exceed 50 characters")
    private String category;

    // Optional physical area in the yard (e.g., "Front Yard", "Back Patio", max 100 chars)
    @Size(max = 100, message = "Location cannot exceed 100 characters")
    private String location;

    // Optional free-form care details or observations for this garden item
    private String notes;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}