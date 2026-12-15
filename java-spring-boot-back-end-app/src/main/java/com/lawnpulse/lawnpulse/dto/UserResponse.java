package com.lawnpulse.lawnpulse.dto;

/**
 * Data Transfer Object (DTO) returned to the frontend after user registration, login,
 * or profile lookup. Intentionally excludes sensitive fields like the password hash
 * stored on the internal User entity.
 */
public class UserResponse {

    private Long id;
    private String username;
    private String email;

    // Constructs an immutable response payload populated from a User entity
    public UserResponse(Long id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }
}