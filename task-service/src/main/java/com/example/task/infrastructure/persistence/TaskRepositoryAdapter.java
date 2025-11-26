package main.java.com.example.task.infrastructure.persistence;

import main.java.com.example.task.domain.entity.Task;
import main.java.com.example.task.domain.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TaskRepositoryAdapter implements TaskRepository {
    
    private final JpaTaskRepository jpaTaskRepository;
    
    @Override
    public Task save(Task task) {
        return jpaTaskRepository.save(task);
    }
    
    @Override
    public Optional<Task> findById(UUID id) {
        return jpaTaskRepository.findById(id);
    }
    
    @Override
    public List<Task> findAllByUserId(UUID userId) {
        return jpaTaskRepository.findAllByUserId(userId);
    }
    
    @Override
    public void deleteById(UUID id) {
        jpaTaskRepository.deleteById(id);
    }
    
    @Override
    public boolean existsByIdAndUserId(UUID id, UUID userId) {
        return jpaTaskRepository.existsByIdAndUserId(id, userId);
    }
}