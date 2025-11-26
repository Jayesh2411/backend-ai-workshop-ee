package com.example.identity.domain.service;

import com.example.identity.domain.entity.User;

public interface AuthenticationService {
    
    /**
     * Registers a new user with the given email and password
     * 
     * @param email the user's email
     * @param password the user's password (plain text)
     * @return the created user
     * @throws com.example.identity.domain.exception.UserAlreadyExistsException if a user with the email already exists
     */
    User registerUser(String email, String password);
    
    /**
     * Authenticates a user with the given email and password
     * 
     * @param email the user's email
     * @param password the user's password (plain text)
     * @return a JWT token for the authenticated user
     * @throws com.example.identity.domain.exception.AuthenticationException if authentication fails
     */
    String login(String email, String password);
    
    /**
     * Gets the authenticated user from a JWT token
     * 
     * @param token the JWT token
     * @return the authenticated user
     * @throws com.example.identity.domain.exception.AuthenticationException if the token is invalid
     */
    User getUserFromToken(String token);
}