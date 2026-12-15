package com.lawnpulse.lawnpulse.controller;

import com.lawnpulse.lawnpulse.dto.TaskRequest;
import com.lawnpulse.lawnpulse.dto.TaskResponse;
import com.lawnpulse.lawnpulse.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Exposes user-scoped REST endpoints for managing lawn and garden care tasks under /api/users/{userId}/tasks.
@RestController
@RequestMapping("/api/users/{userId}/tasks")
public class TaskController {

    private final TaskService taskService;

    // Constructor injection provides TaskService to handle task scheduling, status updates, and persistence.
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Retrieves all care tasks belonging to the specified user, optionally filtered by status
     * (for example, pending, due, overdue, or completed).
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getTasks(
            @PathVariable Long userId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(taskService.getTasksForUser(userId, status));
    }

    /**
     * Creates a new care task for the specified user (optionally linked to a garden item).
     * - @Valid enforces validation constraints on TaskRequest before saving.
     * - Returns HTTP 201 (Created) with the created task details.
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable Long userId,
            @Valid @RequestBody TaskRequest request) {
        TaskResponse createdTask = taskService.createTask(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    /**
     * Updates an existing care task's details (such as title, notes, due date, or linked item).
     * - Returns HTTP 200 (OK) with the updated task details.
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long userId,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(userId, taskId, request));
    }

    /**
     * Marks a specific care task as completed (and handles any recurring schedule advancement in the service layer).
     * - Uses PATCH because only the completion state/schedule is being updated rather than the full resource.
     */
    @PatchMapping("/{taskId}/complete")
    public ResponseEntity<TaskResponse> markTaskComplete(
            @PathVariable Long userId,
            @PathVariable Long taskId) {
        return ResponseEntity.ok(taskService.markTaskComplete(userId, taskId));
    }

    /**
     * Deletes a specific care task belonging to the user.
     * - Returns HTTP 204 (No Content) when deletion succeeds.
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long userId,
            @PathVariable Long taskId) {
        taskService.deleteTask(userId, taskId);
        return ResponseEntity.noContent().build();
    }
}