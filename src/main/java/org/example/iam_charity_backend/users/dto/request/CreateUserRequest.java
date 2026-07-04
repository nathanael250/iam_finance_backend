package org.example.iam_charity_backend.users.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.users.entity.User.UserStatus;

@Getter
@Setter
public class CreateUserRequest {

    private Long roleId;
    private Long branchId;
    private String name;
    private String email;
    private String phone;
    private String password;
    private UserStatus status;
}
