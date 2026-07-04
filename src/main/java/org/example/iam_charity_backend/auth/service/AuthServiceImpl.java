package org.example.iam_charity_backend.auth.service;

import org.example.iam_charity_backend.auth.dto.request.LoginRequest;
import org.example.iam_charity_backend.auth.dto.response.LoginResponse;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.UnauthorizedException;
import org.example.iam_charity_backend.security.JwtService;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.entity.User.UserStatus;
import org.example.iam_charity_backend.users.mapper.UserMapper;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        validateLoginRequest(request);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedException("User account is inactive");
        }

        user.setLastLoginAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);

        LoginResponse response = new LoginResponse();
        response.setToken(jwtService.generateToken(savedUser));
        response.setUser(userMapper.toResponse(savedUser));
        return response;
    }

    private void validateLoginRequest(LoginRequest request) {
        if (request == null) {
            throw new BadRequestException("Login request is required");
        }
        if (!hasText(request.getEmail())) {
            throw new BadRequestException("Email is required");
        }
        if (!hasText(request.getPassword())) {
            throw new BadRequestException("Password is required");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
