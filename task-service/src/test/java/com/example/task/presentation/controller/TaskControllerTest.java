package test.java.com.example.task.presentation.controller;

import com.example.task.application.dto.TaskRequest;
import com.example.task.application.dto.TaskResponse;
import com.example.task.domain.entity.Task;
import com.example.task.domain.exception.TaskNotFoundException;
import com.example.task.domain.exception.UnauthorizedTaskAccessException;
import com.example.task.domain.service.TaskService;
import com.example.task.infrastructure.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import test.java.com.example.task.presentation.controller.WithMockCustomUser;

import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(com.example.task.presentation.controller.TaskController.class)
@Import(test.java.com.example.task.presentation.controller.TestSecurityConfig.class)
@ContextConfiguration(classes = com.example.task.TaskServiceApplication.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;
    
    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    private ObjectMapper objectMapper;
    private UUID userId;
    private UUID taskId;
    private Task task;
    private TaskRequest taskRequest;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        
        userId = UUID.fromString("00000000-0000-0000-0000-000000000001");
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
        
        taskRequest = TaskRequest.builder()
                .title("Test Task")
                .description("Test Description")
                .dueDate(LocalDateTime.now().plusDays(1))
                .isCompleted(false)
                .build();
    }

    @Test
    @WithMockCustomUser(userId = "00000000-0000-0000-0000-000000000001")
    void createTask_ShouldReturnCreatedTask() throws Exception {
        // Arrange
        when(taskService.createTask(eq(userId), any(), any(), any())).thenReturn(task);
        
        // Act & Assert
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(taskId.toString())))
                .andExpect(jsonPath("$.title", is("Test Task")))
                .andExpect(jsonPath("$.description", is("Test Description")));
        
        verify(taskService, times(1)).createTask(eq(userId), any(), any(), any());
    }

    @Test
    @WithMockCustomUser(userId = "00000000-0000-0000-0000-000000000001")
    void getAllTasks_ShouldReturnAllUserTasks() throws Exception {
        // Arrange
        List<Task> tasks = Arrays.asList(task);
        when(taskService.getAllTasksForUser(userId)).thenReturn(tasks);
        
        // Act & Assert
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(taskId.toString())))
                .andExpect(jsonPath("$[0].title", is("Test Task")));
        
        verify(taskService, times(1)).getAllTasksForUser(userId);
    }

    @Test
    @WithMockCustomUser(userId = "00000000-0000-0000-0000-000000000001")
    void getTaskById_WhenTaskExists_ShouldReturnTask() throws Exception {
        // Arrange
        when(taskService.getTaskById(taskId, userId)).thenReturn(task);
        
        // Act & Assert
        mockMvc.perform(get("/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(taskId.toString())))
                .andExpect(jsonPath("$.title", is("Test Task")));
        
        verify(taskService, times(1)).getTaskById(taskId, userId);
    }

    @Test
    @WithMockCustomUser(userId = "00000000-0000-0000-0000-000000000001")
    void getTaskById_WhenTaskDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(taskService.getTaskById(taskId, userId)).thenThrow(new TaskNotFoundException(taskId));
        
        // Act & Assert
        mockMvc.perform(get("/tasks/{id}", taskId))
                .andExpect(status().isNotFound());
        
        verify(taskService, times(1)).getTaskById(taskId, userId);
    }

    @Test
    @WithMockCustomUser(userId = "00000000-0000-0000-0000-000000000001")
    void getTaskById_WhenUnauthorized_ShouldReturnForbidden() throws Exception {
        // Arrange
        when(taskService.getTaskById(taskId, userId)).thenThrow(new UnauthorizedTaskAccessException(taskId, userId));
        
        // Act & Assert
        mockMvc.perform(get("/tasks/{id}", taskId))
                .andExpect(status().isForbidden());
        
        verify(taskService, times(1)).getTaskById(taskId, userId);
    }

    @Test
    @WithMockCustomUser(userId = "00000000-0000-0000-0000-000000000001")
    void updateTask_WhenTaskExists_ShouldReturnUpdatedTask() throws Exception {
        // Arrange
        Task updatedTask = Task.builder()
                .id(taskId)
                .userId(userId)
                .title("Updated Task")
                .description("Updated Description")
                .dueDate(LocalDateTime.now().plusDays(2))
                .isCompleted(true)
                .createdAt(task.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        
        TaskRequest updateRequest = TaskRequest.builder()
                .title("Updated Task")
                .description("Updated Description")
                .dueDate(LocalDateTime.now().plusDays(2))
                .isCompleted(true)
                .build();
        
        when(taskService.updateTask(eq(taskId), eq(userId), any(), any(), any(), any())).thenReturn(updatedTask);
        
        // Act & Assert
        mockMvc.perform(put("/tasks/{id}", taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(taskId.toString())))
                .andExpect(jsonPath("$.title", is("Updated Task")))
                .andExpect(jsonPath("$.description", is("Updated Description")))
                // Jackson serializes boolean properties with "is" prefix by removing the "is"
                .andExpect(jsonPath("$.completed", is(true)));
        
        verify(taskService, times(1)).updateTask(eq(taskId), eq(userId), any(), any(), any(), any());
    }

    @Test
    @WithMockCustomUser(userId = "00000000-0000-0000-0000-000000000001")
    void deleteTask_WhenTaskExists_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(taskService).deleteTask(taskId, userId);
        
        // Act & Assert
        mockMvc.perform(delete("/tasks/{id}", taskId))
                .andExpect(status().isNoContent());
        
        verify(taskService, times(1)).deleteTask(taskId, userId);
    }
}