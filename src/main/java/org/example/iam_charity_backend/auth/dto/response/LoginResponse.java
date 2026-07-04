package org.example.iam_charity_backend.auth.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.users.dto.response.UserResponse;

@Getter
@Setter
public class LoginResponse {

    private String token;
    private String tokenType = "Bearer";
    private UserResponse user;
}
