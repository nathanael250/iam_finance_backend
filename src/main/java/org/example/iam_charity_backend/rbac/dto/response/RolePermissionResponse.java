package org.example.iam_charity_backend.rbac.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RolePermissionResponse {

    private Long roleId;
    private String roleName;
    private List<PermissionResponse> permissions;
}
