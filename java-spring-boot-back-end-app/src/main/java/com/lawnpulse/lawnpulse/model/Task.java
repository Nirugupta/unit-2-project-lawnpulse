package com.lawnpulse.lawnpulse.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JPA Entity mapped to the "tasks" table in MySQL.
 * Represents a recurring or one-time lawn/garden care task belonging to a specific user.
 */
@Entity
@Table(name = "tasks")
public class Task {

    // Auto-incremented primary key in the "tasks" table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many care tasks belong to one User; LAZY fetch avoids loading the User unless explicitly accessed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Required short description of the care task (e.g., "Mow Front Yard", "Water Tomatoes")
    @NotBlank(message = "Task title is required")
    @Size(max = 100, message = "Task title cannot exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String title;

    // Required schedule cadence for the task (e.g., "Daily", "Weekly", "Monthly", "One-time")
    @NotBlank(message = "Frequency is required")
    @Size(max = 50, message = "Frequency cannot exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String frequency;

    // Required current state of the task (e.g., "Pending", "Due", "Completed")
    @NotBlank(message = "Status is required")
    @Size(max = 50, message = "Status cannot exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String status;

    // Default no-arg constructor required by JPA/Hibernate for entity instantiation
    public Task() {
    }

    // Convenience constructor used when creating a new Task for a User in the service layer
    public Task(User user, String title, String frequency, String status) {
        this.user = user;
        this.title = title;
        this.frequency = frequency;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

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