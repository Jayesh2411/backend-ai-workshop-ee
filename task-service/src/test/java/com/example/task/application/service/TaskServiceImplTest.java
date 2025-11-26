package com.example.task.application.service;

import com.example.task.domain.entity.Task;
import com.example.task.domain.exception.TaskNotFoundException;
import com.example.task.domain.exception.UnauthorizedTaskAccessException;
import com.example.task.domain.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private UUID userId;
    private UUID taskId;
    private Task task;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        taskId = UUID.randomUUID();
        
        task = Task.builder()
                .id(taskId)
                .userId(userId)
                .title("Test Task")
                .description("Test Description")
                .dueDate(LocalDateTime.now().plusDays(1))
                .isCompleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createTask_ShouldReturnCreatedTask() {
        // Arrange
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        // Act
        Task result = taskService.createTask(
                userId,
                "Test Task",
                "Test Description",
                LocalDateTime.now().plusDays(1)
        );

        // Assert
        assertNotNull(result);
        assertEquals(task.getId(), result.getId());
        assertEquals(task.getTitle(), result.getTitle());
        assertEquals(task.getDescription(), result.getDescription());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void getAllTasksForUser_ShouldReturnUserTasks() {
        // Arrange
        List<Task> tasks = Arrays.asList(task);
        when(taskRepository.findAllByUserId(userId)).thenReturn(tasks);

        // Act
        List<Task> result = taskService.getAllTasksForUser(userId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(task.getId(), result.get(0).getId());
        verify(taskRepository, times(1)).findAllByUserId(userId);
    }

    @Test
    void getTaskById_WhenTaskExistsAndBelongsToUser_ShouldReturnTask() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        // Act
        Task result = taskService.getTaskById(taskId, userId);

        // Assert
        assertNotNull(result);
        assertEquals(task.getId(), result.getId());
        verify(taskRepository, times(1)).findById(taskId);
    }

    @Test
    void getTaskById_WhenTaskDoesNotExist_ShouldThrowTaskNotFoundException() {
        // Arrange
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(TaskNotFoundException.class, () -> {
            taskService.getTaskById(taskId, userId);
        });
        verify(taskRepository, times(1)).findById(taskId);
    }

    @Test
    void getTaskById_WhenTaskDoesNotBelongToUser_ShouldThrowUnauthorizedTaskAccessException() {
        // Arrange
        UUID differentUserId = UUID.randomUUID();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        // Act & Assert
        assertThrows(UnauthorizedTaskAccessException.class, () -> {
            taskService.getTaskById(taskId, differentUserId);
        });
        verify(taskRepository, times(1)).findById(taskId);
    }

    @Test
    void updateTask_WhenTaskExistsAndBelongsToUser_ShouldReturnUpdatedTask() {
        // Arrange
        Task updatedTask = Task.builder()
                .id(taskId)
                .userId(userId)
                .title("Updated Title")
                .description("Updated Description")
                .dueDate(LocalDateTime.now().plusDays(2))
                .isCompleted(true)
                .createdAt(task.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);

        // Act
        Task result = taskService.updateTask(
                taskId,
                userId,
                "Updated Title",
                "Updated Description",
                LocalDateTime.now().plusDays(2),
                true
        );

        // Assert
        assertNotNull(result);
        assertEquals(updatedTask.getTitle(), result.getTitle());
        assertEquals(updatedTask.getDescription(), result.getDescription());
        assertEquals(updatedTask.getDueDate(), result.getDueDate());
        assertTrue(result.isCompleted());
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void deleteTask_WhenTaskExistsAndBelongsToUser_ShouldDeleteTask() {
        // Arrange
        when(taskRepository.existsByIdAndUserId(taskId, userId)).thenReturn(true);
        doNothing().when(taskRepository).deleteById(taskId);

        // Act
        taskService.deleteTask(taskId, userId);

        // Assert
        verify(taskRepository, times(1)).existsByIdAndUserId(taskId, userId);
        verify(taskRepository, times(1)).deleteById(taskId);
    }

    @Test
    void deleteTask_WhenTaskDoesNotExist_ShouldThrowTaskNotFoundException() {
        // Arrange
        when(taskRepository.existsByIdAndUserId(taskId, userId)).thenReturn(false);
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(TaskNotFoundException.class, () -> {
            taskService.deleteTask(taskId, userId);
        });
        verify(taskRepository, times(1)).existsByIdAndUserId(taskId, userId);
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, never()).deleteById(any());
    }

    @Test
    void deleteTask_WhenTaskDoesNotBelongToUser_ShouldThrowUnauthorizedTaskAccessException() {
        // Arrange
        UUID differentUserId = UUID.randomUUID();
        when(taskRepository.existsByIdAndUserId(taskId, differentUserId)).thenReturn(false);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        // Act & Assert
        assertThrows(UnauthorizedTaskAccessException.class, () -> {
            taskService.deleteTask(taskId, differentUserId);
        });
        verify(taskRepository, times(1)).existsByIdAndUserId(taskId, differentUserId);
        verify(taskRepository, times(1)).findById(taskId);
        verify(taskRepository, never()).deleteById(any());
    }
}