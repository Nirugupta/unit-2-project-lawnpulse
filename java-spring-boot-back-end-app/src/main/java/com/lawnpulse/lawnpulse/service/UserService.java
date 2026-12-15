package com.lawnpulse.lawnpulse.service;

import com.lawnpulse.lawnpulse.dto.LoginRequest;
import com.lawnpulse.lawnpulse.dto.RegisterRequest;
import com.lawnpulse.lawnpulse.dto.UserResponse;
import com.lawnpulse.lawnpulse.exception.DuplicateResourceException;
import com.lawnpulse.lawnpulse.exception.ResourceNotFoundException;
import com.lawnpulse.lawnpulse.exception.UnauthorizedAccessException;
import com.lawnpulse.lawnpulse.model.User;
import com.lawnpulse.lawnpulse.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service layer containing business logic for user registration, login authentication,
 * and user lookups across the LawnPulse backend.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor-based dependency injection of UserRepository and BCrypt PasswordEncoder
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user after verifying that neither the email nor the username is already taken.
     * Hashes the raw password before saving to the database and returns a safe UserResponse DTO.
     */
    public UserResponse registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("This username is already taken.");
        }

        User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword())
        );
        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    /**
     * Validates login credentials by looking up the email and comparing the raw password
     * against the stored BCrypt hash. Throws the same generic error message for either failure
     * to avoid revealing whether an email address is registered.
     */
    public UserResponse authenticateUser(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedAccessException("Invalid email or password."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedAccessException("Invalid email or password.");
        }

        return mapToResponse(user);
    }

    /**
     * Retrieves the raw User JPA entity by ID for internal use by other services (such as
     * ItemService and TaskService when linking new records to an owner).
     */
    public User getUserEntityById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    /**
     * Retrieves a user by ID and converts it into a safe UserResponse DTO for controller endpoints.
     */
    public UserResponse getUserById(Long userId) {
        return mapToResponse(getUserEntityById(userId));
    }

    // Converts an internal User JPA entity into an outbound UserResponse DTO (excluding passwordHash)
    private UserResponse mapToResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }
}