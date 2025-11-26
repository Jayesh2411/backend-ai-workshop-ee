package com.example.identity.presentation.controller;

import com.example.identity.application.dto.UserResponse;
import com.example.identity.domain.entity.User;
import com.example.identity.domain.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final AuthenticationService authenticationService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        // Extract the token from the Authorization header (Bearer token)
        String token = authHeader.substring(7);
        User user = authenticationService.getUserFromToken(token);
        return ResponseEntity.ok(UserResponse.fromUser(user));
    }
}