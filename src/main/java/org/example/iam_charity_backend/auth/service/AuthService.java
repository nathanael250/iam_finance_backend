package org.example.iam_charity_backend.auth.service;

import org.example.iam_charity_backend.auth.dto.request.LoginRequest;
import org.example.iam_charity_backend.auth.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
