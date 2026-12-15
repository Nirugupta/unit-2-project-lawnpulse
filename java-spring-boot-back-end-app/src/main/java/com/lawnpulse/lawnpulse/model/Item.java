package com.lawnpulse.lawnpulse.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JPA Entity mapped to the "items" table in MySQL.
 * Represents a garden item, plant, or yard zone owned by a specific user.
 */
@Entity
@Table(name = "items")
public class Item {

    // Auto-incremented primary key in the "items" table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many garden items belong to one User; LAZY fetch avoids loading the User unless explicitly accessed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Required display name of the plant, lawn section, or garden feature (max 100 chars)
    @NotBlank(message = "Item name is required")
    @Size(max = 100, message = "Item name cannot exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    // Required grouping label such as "Lawn", "Flower Bed", "Vegetable", or "Shrub" (max 50 chars)
    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category cannot exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String category;

    // Optional physical area in the yard (e.g., "Front Yard", "Back Patio")
    @Size(max = 100, message = "Location cannot exceed 100 characters")
    @Column(length = 100)
    private String location;

    // Optional long-form care instructions or observations stored as a SQL TEXT column
    @Column(columnDefinition = "TEXT")
    private String notes;

    // Default no-arg constructor required by JPA/Hibernate for entity instantiation
    public Item() {
    }

    // Convenience constructor used when creating a new Item for a User in the service layer
    public Item(User user, String name, String category, String location, String notes) {
        this.user = user;
        this.name = name;
        this.category = category;
        this.location = location;
        this.notes = notes;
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