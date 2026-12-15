package com.lawnpulse.lawnpulse.repository;

import com.lawnpulse.lawnpulse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for the User entity ("users" table).
 * Inherits standard CRUD operations from JpaRepository and provides custom lookup
 * and existence-check methods used during login and registration.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user account by email during login; returns Optional.empty() if no account matches
    Optional<User> findByEmail(String email);

    // Checks whether an email address is already registered before creating a new account (WHERE email = ?)
    boolean existsByEmail(String email);

    // Checks whether a username is already taken before creating a new account (WHERE username = ?)
    boolean existsByUsername(String username);
}