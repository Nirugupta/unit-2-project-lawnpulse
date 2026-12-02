package com.lawnpulse.lawnpulse.dto;

public class TaskResponse {

    private Long id;
    private Long userId;
    private String title;
    private String frequency;
    private String status;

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