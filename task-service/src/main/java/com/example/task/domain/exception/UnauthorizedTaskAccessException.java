package main.java.com.example.task.domain.exception;

import java.util.UUID;

public class UnauthorizedTaskAccessException extends RuntimeException {
    
    public UnauthorizedTaskAccessException(UUID taskId, UUID userId) {
        super("User " + userId + " is not authorized to access task " + taskId);
    }
}