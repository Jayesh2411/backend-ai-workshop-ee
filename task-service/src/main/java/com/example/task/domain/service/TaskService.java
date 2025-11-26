package main.java.com.example.task.domain.service;

import main.java.com.example.task.domain.entity.Task;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface TaskService {
    
    /**
     * Creates a new task for the specified user
     * 
     * @param userId the ID of the user creating the task
     * @param title the task title
     * @param description the task description (optional)
     * @param dueDate the task due date (optional)
     * @return the created task
     */
    Task createTask(UUID userId, String title, String description, LocalDateTime dueDate);
    
    /**
     * Retrieves all tasks for the specified user
     * 
     * @param userId the ID of the user
     * @return a list of tasks belonging to the user
     */
    List<Task> getAllTasksForUser(UUID userId);
    
    /**
     * Retrieves a specific task by ID, ensuring it belongs to the specified user
     * 
     * @param taskId the ID of the task to retrieve
     * @param userId the ID of the user
     * @return the requested task
     * @throws main.java.com.example.task.domain.exception.TaskNotFoundException if the task doesn't exist
     * @throws main.java.com.example.task.domain.exception.UnauthorizedTaskAccessException if the task doesn't belong to the user
     */
    Task getTaskById(UUID taskId, UUID userId);
    
    /**
     * Updates an existing task, ensuring it belongs to the specified user
     * 
     * @param taskId the ID of the task to update
     * @param userId the ID of the user
     * @param title the updated title (optional, null to keep current value)
     * @param description the updated description (optional, null to keep current value)
     * @param dueDate the updated due date (optional, null to keep current value)
     * @param isCompleted the updated completion status (optional, null to keep current value)
     * @return the updated task
     * @throws main.java.com.example.task.domain.exception.TaskNotFoundException if the task doesn't exist
     * @throws main.java.com.example.task.domain.exception.UnauthorizedTaskAccessException if the task doesn't belong to the user
     */
    Task updateTask(UUID taskId, UUID userId, String title, String description, LocalDateTime dueDate, Boolean isCompleted);
    
    /**
     * Deletes a task, ensuring it belongs to the specified user
     * 
     * @param taskId the ID of the task to delete
     * @param userId the ID of the user
     * @throws main.java.com.example.task.domain.exception.TaskNotFoundException if the task doesn't exist
     * @throws main.java.com.example.task.domain.exception.UnauthorizedTaskAccessException if the task doesn't belong to the user
     */
    void deleteTask(UUID taskId, UUID userId);
}