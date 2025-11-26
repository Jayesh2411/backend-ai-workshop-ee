package main.java.com.example.task.presentation.controller;

import main.java.com.example.task.application.dto.TaskRequest;
import main.java.com.example.task.application.dto.TaskResponse;
import main.java.com.example.task.domain.entity.Task;
import main.java.com.example.task.domain.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            Authentication authentication,
            @Valid @RequestBody TaskRequest request) {
        
        UUID userId = (UUID) authentication.getPrincipal();
        
        Task task = taskService.createTask(
                userId,
                request.getTitle(),
                request.getDescription(),
                request.getDueDate()
        );
        
        return new ResponseEntity<>(TaskResponse.fromEntity(task), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        
        List<TaskResponse> tasks = taskService.getAllTasksForUser(userId)
                .stream()
                .map(TaskResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            Authentication authentication,
            @PathVariable("id") UUID taskId) {
        
        UUID userId = (UUID) authentication.getPrincipal();
        Task task = taskService.getTaskById(taskId, userId);
        
        return ResponseEntity.ok(TaskResponse.fromEntity(task));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            Authentication authentication,
            @PathVariable("id") UUID taskId,
            @Valid @RequestBody TaskRequest request) {
        
        UUID userId = (UUID) authentication.getPrincipal();
        
        Task task = taskService.updateTask(
                taskId,
                userId,
                request.getTitle(),
                request.getDescription(),
                request.getDueDate(),
                request.getIsCompleted()
        );
        
        return ResponseEntity.ok(TaskResponse.fromEntity(task));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            Authentication authentication,
            @PathVariable("id") UUID taskId) {
        
        UUID userId = (UUID) authentication.getPrincipal();
        taskService.deleteTask(taskId, userId);
        
        return ResponseEntity.noContent().build();
    }
}