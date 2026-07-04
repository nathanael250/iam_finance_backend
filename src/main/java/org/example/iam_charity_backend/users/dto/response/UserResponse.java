package org.example.iam_charity_backend.users.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.users.entity.User.UserStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserResponse {

    private Long id;
    private Long roleId;
    private String roleName;
    private Long branchId;
    private String branchName;
    private String name;
    private String email;
    private String phone;
    private UserStatus status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
