package main.java.com.example.task.infrastructure.persistence;

import main.java.com.example.task.domain.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaTaskRepository extends JpaRepository<Task, UUID> {
    
    List<Task> findAllByUserId(UUID userId);
    
    boolean existsByIdAndUserId(UUID id, UUID userId);
}