package com.lawnpulse.lawnpulse.controller;

import com.lawnpulse.lawnpulse.dto.LoginRequest;
import com.lawnpulse.lawnpulse.dto.RegisterRequest;
import com.lawnpulse.lawnpulse.dto.UserResponse;
import com.lawnpulse.lawnpulse.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Exposes RESTful JSON endpoints for user registration, login, and account lookup under /api/auth.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    // Constructor injection provides the UserService needed to handle account and authentication logic.
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Registers a new user account.
     * - @Valid triggers validation rules defined on RegisterRequest before running the method.
     * - Returns HTTP 201 (Created) along with safe user details (excluding the password).
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse createdUser = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    /**
     * Authenticates an existing user using their login credentials.
     * - Returns HTTP 200 (OK) with the authenticated user's profile details if credentials match.
     */
    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        UserResponse user = userService.authenticateUser(request);
        return ResponseEntity.ok(user);
    }

    /**
     * Retrieves a user's profile information by their unique user ID.
     * - Useful for fetching or refreshing logged-in user details on the frontend.
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }
}