package com.lawnpulse.lawnpulse.service;

import com.lawnpulse.lawnpulse.dto.TaskRequest;
import com.lawnpulse.lawnpulse.dto.TaskResponse;
import com.lawnpulse.lawnpulse.exception.ResourceNotFoundException;
import com.lawnpulse.lawnpulse.exception.UnauthorizedAccessException;
import com.lawnpulse.lawnpulse.model.Task;
import com.lawnpulse.lawnpulse.model.User;
import com.lawnpulse.lawnpulse.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer containing business logic for managing a user's lawn and garden care tasks.
 * Handles status filtering, marking tasks complete, ownership verification, and entity-to-DTO mapping.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    // Constructor-based dependency injection of TaskRepository and UserService
    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    /**
     * Retrieves all care tasks for a user, optionally filtered by status (e.g., "Due", "Up to date"),
     * and converts the matching entities into TaskResponse DTOs.
     */
    public List<TaskResponse> getTasksForUser(Long userId, String status) {
        // Confirm the user exists before querying tasks (throws ResourceNotFoundException if invalid)
        userService.getUserEntityById(userId);
        List<Task> tasks;

        if (status != null && !status.isBlank()) {
            // Case-insensitive status filter scoped to this user
            tasks = taskRepository.findByUserIdAndStatusIgnoreCase(userId, status.trim());
        } else {
            // Default: return every care task belonging to the user
            tasks = taskRepository.findByUserId(userId);
        }

        return tasks.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Creates and persists a new care task linked to the specified user.
     */
    public TaskResponse createTask(Long userId, TaskRequest request) {
        User user = userService.getUserEntityById(userId);
        Task task = new Task(
                user,
                request.getTitle(),
                request.getFrequency(),
                request.getStatus()
        );
        return mapToResponse(taskRepository.save(task));
    }

    /**
     * Updates an existing care task's title, frequency, and status after verifying user ownership.
     */
    public TaskResponse updateTask(Long userId, Long taskId, TaskRequest request) {
        Task task = getOwnedTask(userId, taskId);
        task.setTitle(request.getTitle());
        task.setFrequency(request.getFrequency());
        task.setStatus(request.getStatus());
        return mapToResponse(taskRepository.save(task));
    }

    /**
     * Quick-action helper that marks a care task as completed by setting its status to "Up to date"
     * after verifying user ownership.
     */
    public TaskResponse markTaskComplete(Long userId, Long taskId) {
        Task task = getOwnedTask(userId, taskId);
        task.setStatus("Up to date");
        return mapToResponse(taskRepository.save(task));
    }

    /**
     * Deletes a care task after verifying it exists and belongs to the requesting user.
     */
    public void deleteTask(Long userId, Long taskId) {
        Task task = getOwnedTask(userId, taskId);
        taskRepository.delete(task);
    }

    /**
     * Helper that fetches a Task by ID (throwing 404 if missing) and verifies that its owner
     * matches userId (throwing 401 Unauthorized if another user owns it).
     */
    private Task getOwnedTask(Long userId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Care task not found with id: " + taskId));

        if (!task.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You do not have permission to modify this task.");
        }
        return task;
    }

    // Converts an internal Task JPA entity into a clean, outbound TaskResponse DTO
    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getUser().getId(),
                task.getTitle(),
                task.getFrequency(),
                task.getStatus()
        );
    }
}