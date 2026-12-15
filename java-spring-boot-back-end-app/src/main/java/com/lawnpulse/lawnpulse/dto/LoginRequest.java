package com.lawnpulse.lawnpulse.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object (DTO) representing the incoming JSON payload when a user submits
 * login credentials to POST /api/auth/login.
 */
public class LoginRequest {

    // User's registered email address (must not be blank and must follow a valid email format)
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    // Raw password entered at login; checked against the stored BCrypt hash in UserService
    @NotBlank(message = "Password is required")
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}