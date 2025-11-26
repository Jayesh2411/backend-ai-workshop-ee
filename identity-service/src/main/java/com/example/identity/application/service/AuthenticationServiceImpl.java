package com.example.identity.application.service;

import com.example.identity.domain.entity.User;
import com.example.identity.domain.exception.AuthenticationException;
import com.example.identity.domain.exception.UserAlreadyExistsException;
import com.example.identity.domain.repository.UserRepository;
import com.example.identity.domain.service.AuthenticationService;
import com.example.identity.infrastructure.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public User registerUser(String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(email);
        }

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .build();

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public String login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> AuthenticationException.invalidCredentials());

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw AuthenticationException.invalidCredentials();
        }

        return jwtTokenProvider.createToken(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserFromToken(String token) {
        if (!jwtTokenProvider.validateToken(token)) {
            throw AuthenticationException.invalidToken();
        }

        return userRepository.findById(jwtTokenProvider.getUserId(token))
                .orElseThrow(() -> AuthenticationException.invalidToken());
    }
}