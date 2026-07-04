package org.example.iam_charity_backend.auth.controller;

import org.example.iam_charity_backend.auth.dto.request.LoginRequest;
import org.example.iam_charity_backend.auth.dto.response.LoginResponse;
import org.example.iam_charity_backend.auth.service.AuthService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Login successful",
                authService.login(request)
        ));
    }
}
