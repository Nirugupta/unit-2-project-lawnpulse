package com.lawnpulse.lawnpulse.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JPA Entity mapped to the "users" table in MySQL.
 * Represents a registered LawnPulse user account and serves as the parent owner
 * for garden items and care tasks.
 */
@Entity
@Table(name = "users")
public class User {

    // Auto-incremented primary key in the "users" table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Display name shown on the user's dashboard (required, 2–50 characters)
    @NotBlank(message = "Username is required")
    @Size(min = 2, max = 50, message = "Username must be between 2 and 50 characters")
    @Column(nullable = false, length = 50)
    private String username;

    // Unique email address used for login; enforced at both validation and database column levels
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // BCrypt-hashed password; @JsonIgnore ensures it is never serialized if a User object is returned
    @JsonIgnore
    @NotBlank(message = "Password is required")
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // Default no-arg constructor required by JPA/Hibernate for entity instantiation
    public User() {
    }

    // Convenience constructor used when registering a new User in UserService
    public User(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}