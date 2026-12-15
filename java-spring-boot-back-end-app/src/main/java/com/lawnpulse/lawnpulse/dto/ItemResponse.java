package com.lawnpulse.lawnpulse.dto;

public class ItemResponse {

    private Long id;
    private Long userId;
    private String name;
    private String category;
    private String location;
    private String notes;

    public ItemResponse(Long id, Long userId, String name, String category, String location, String notes) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.category = category;
        this.location = location;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getNotes() {
        return notes;
    }
}