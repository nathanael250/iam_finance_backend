package org.example.iam_charity_backend.users.service;

import org.example.iam_charity_backend.users.dto.request.CreateUserRequest;
import org.example.iam_charity_backend.users.dto.request.UpdateUserRequest;
import org.example.iam_charity_backend.users.dto.response.UserResponse;
import org.example.iam_charity_backend.common.response.PageResponse;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    PageResponse<UserResponse> getAllUsers(int page, int size);

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deleteUser(Long id);
}
