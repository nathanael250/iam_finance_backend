package org.example.iam_charity_backend.rbac.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserEffectivePermissionsResponse {

    private Long userId;
    private List<String> permissions;
}
