package com.lawnpulse.lawnpulse.repository;

import com.lawnpulse.lawnpulse.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the Task entity ("tasks" table).
 * Inherits standard CRUD operations (save, findById, deleteById, etc.) from JpaRepository
 * and defines custom derived queries scoped to a specific user.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Retrieves all care tasks belonging to the specified user (WHERE user_id = ?)
    List<Task> findByUserId(Long userId);

    // Filters a user's care tasks by completion status (e.g., "Due", "Completed"), ignoring letter case
    List<Task> findByUserIdAndStatusIgnoreCase(Long userId, String status);
}