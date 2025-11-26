package com.example.identity.application.service;

import com.example.identity.domain.entity.User;
import com.example.identity.domain.exception.AuthenticationException;
import com.example.identity.domain.exception.UserAlreadyExistsException;
import com.example.identity.domain.repository.UserRepository;
import com.example.identity.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    private User testUser;
    private final String email = "test@example.com";
    private final String password = "password123";
    private final String encodedPassword = "$2a$12$abcdefghijklmnopqrstuvwxyz";
    private final String token = "jwt.token.here";

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email(email)
                .passwordHash(encodedPassword)
                .build();
    }

    @Test
    void registerUser_Success() {
        // Arrange
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        User result = authenticationService.registerUser(email, password);

        // Assert
        assertNotNull(result);
        assertEquals(email, result.getEmail());
        verify(userRepository).existsByEmail(email);
        verify(passwordEncoder).encode(password);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_UserAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail(email)).thenReturn(true);

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> {
            authenticationService.registerUser(email, password);
        });
        verify(userRepository).existsByEmail(email);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_Success() {
        // Arrange
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(password, encodedPassword)).thenReturn(true);
        when(jwtTokenProvider.createToken(testUser)).thenReturn(token);

        // Act
        String result = authenticationService.login(email, password);

        // Assert
        assertEquals(token, result);
        verify(userRepository).findByEmail(email);
        verify(passwordEncoder).matches(password, encodedPassword);
        verify(jwtTokenProvider).createToken(testUser);
    }

    @Test
    void login_InvalidCredentials() {
        // Arrange
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(password, encodedPassword)).thenReturn(false);

        // Act & Assert
        assertThrows(AuthenticationException.class, () -> {
            authenticationService.login(email, password);
        });
        verify(userRepository).findByEmail(email);
        verify(passwordEncoder).matches(password, encodedPassword);
        verify(jwtTokenProvider, never()).createToken(any(User.class));
    }

    @Test
    void getUserFromToken_Success() {
        // Arrange
        UUID userId = testUser.getId();
        when(jwtTokenProvider.validateToken(token)).thenReturn(true);
        when(jwtTokenProvider.getUserId(token)).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // Act
        User result = authenticationService.getUserFromToken(token);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(jwtTokenProvider).validateToken(token);
        verify(jwtTokenProvider).getUserId(token);
        verify(userRepository).findById(userId);
    }

    @Test
    void getUserFromToken_InvalidToken() {
        // Arrange
        when(jwtTokenProvider.validateToken(token)).thenReturn(false);

        // Act & Assert
        assertThrows(AuthenticationException.class, () -> {
            authenticationService.getUserFromToken(token);
        });
        verify(jwtTokenProvider).validateToken(token);
        verify(jwtTokenProvider, never()).getUserId(anyString());
        verify(userRepository, never()).findById(any(UUID.class));
    }
}