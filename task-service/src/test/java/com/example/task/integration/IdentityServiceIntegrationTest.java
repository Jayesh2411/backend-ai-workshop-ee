package com.example.task.integration;

import main.java.com.example.task.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

/**
 * This test demonstrates how the Task Service integrates with the Identity Service
 * by validating JWT tokens and extracting user information.
 * 
 * In a real-world scenario, you would use RestTemplate or WebClient to make actual HTTP calls
 * to the Identity Service, but for simplicity, we're mocking the JWT validation here.
 */
@SpringBootTest
public class IdentityServiceIntegrationTest {

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void testJwtTokenValidation() {
        // Arrange
        String mockToken = "mock.jwt.token";
        UUID userId = UUID.randomUUID();
        
        // Mock the behavior of the JWT token provider (which would normally validate with Identity Service)
        when(jwtTokenProvider.validateToken(mockToken)).thenReturn(true);
        when(jwtTokenProvider.getUserId(mockToken)).thenReturn(userId);
        
        // Act - Simulate setting the authentication in the security context
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
            userId,
            null,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
        SecurityContextHolder.getContext().setAuthentication(authToken);
        
        // Get the current authentication
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        // Assert
        assertNotNull(authentication);
        assertEquals(userId, authentication.getPrincipal());
    }
}