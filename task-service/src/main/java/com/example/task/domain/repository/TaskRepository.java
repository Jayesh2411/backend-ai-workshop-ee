package main.java.com.example.task.domain.repository;

import main.java.com.example.task.domain.entity.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository {
    
    Task save(Task task);
    
    Optional<Task> findById(UUID id);
    
    List<Task> findAllByUserId(UUID userId);
    
    void deleteById(UUID id);
    
    boolean existsByIdAndUserId(UUID id, UUID userId);
}