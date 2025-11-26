package com.example.identity.presentation.controller;

import com.example.identity.application.dto.LoginRequest;
import com.example.identity.application.dto.TokenResponse;
import com.example.identity.application.dto.UserRegistrationRequest;
import com.example.identity.application.dto.UserResponse;
import com.example.identity.domain.entity.User;
import com.example.identity.domain.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        User user = authenticationService.registerUser(request.getEmail(), request.getPassword());
        return new ResponseEntity<>(UserResponse.fromUser(user), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authenticationService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(new TokenResponse(token));
    }
}