package main.java.com.example.task.application.service;

import main.java.com.example.task.domain.entity.Task;
import main.java.com.example.task.domain.exception.TaskNotFoundException;
import main.java.com.example.task.domain.exception.UnauthorizedTaskAccessException;
import main.java.com.example.task.domain.repository.TaskRepository;
import main.java.com.example.task.domain.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Override
    @Transactional
    public Task createTask(UUID userId, String title, String description, LocalDateTime dueDate) {
        Task task = Task.builder()
                .userId(userId)
                .title(title)
                .description(description)
                .dueDate(dueDate)
                .isCompleted(false)
                .build();
        
        return taskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getAllTasksForUser(UUID userId) {
        return taskRepository.findAllByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Task getTaskById(UUID taskId, UUID userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        
        if (!task.getUserId().equals(userId)) {
            throw new UnauthorizedTaskAccessException(taskId, userId);
        }
        
        return task;
    }

    @Override
    @Transactional
    public Task updateTask(UUID taskId, UUID userId, String title, String description, 
                          LocalDateTime dueDate, Boolean isCompleted) {
        Task task = getTaskById(taskId, userId);
        
        if (title != null) {
            task.setTitle(title);
        }
        
        if (description != null) {
            task.setDescription(description);
        }
        
        if (dueDate != null) {
            task.setDueDate(dueDate);
        }
        
        if (isCompleted != null) {
            task.setCompleted(isCompleted);
        }
        
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public void deleteTask(UUID taskId, UUID userId) {
        if (!taskRepository.existsByIdAndUserId(taskId, userId)) {
            Task task = taskRepository.findById(taskId)
                    .orElseThrow(() -> new TaskNotFoundException(taskId));
            
            if (!task.getUserId().equals(userId)) {
                throw new UnauthorizedTaskAccessException(taskId, userId);
            }
        }
        
        taskRepository.deleteById(taskId);
    }
}