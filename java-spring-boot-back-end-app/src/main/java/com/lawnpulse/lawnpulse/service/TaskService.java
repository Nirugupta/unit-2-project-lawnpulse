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

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    public List<TaskResponse> getTasksForUser(Long userId, String status) {
        userService.getUserEntityById(userId);
        List<Task> tasks;

        if (status != null && !status.isBlank()) {
            tasks = taskRepository.findByUserIdAndStatusIgnoreCase(userId, status.trim());
        } else {
            tasks = taskRepository.findByUserId(userId);
        }

        return tasks.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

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

    public TaskResponse updateTask(Long userId, Long taskId, TaskRequest request) {
        Task task = getOwnedTask(userId, taskId);
        task.setTitle(request.getTitle());
        task.setFrequency(request.getFrequency());
        task.setStatus(request.getStatus());
        return mapToResponse(taskRepository.save(task));
    }

    public TaskResponse markTaskComplete(Long userId, Long taskId) {
        Task task = getOwnedTask(userId, taskId);
        task.setStatus("Up to date");
        return mapToResponse(taskRepository.save(task));
    }

    public void deleteTask(Long userId, Long taskId) {
        Task task = getOwnedTask(userId, taskId);
        taskRepository.delete(task);
    }

    private Task getOwnedTask(Long userId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Care task not found with id: " + taskId));

        if (!task.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You do not have permission to modify this task.");
        }
        return task;
    }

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