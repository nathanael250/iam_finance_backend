package org.example.iam_charity_backend.rbac.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserRoleResponse {

    private Long id;
    private Long userId;
    private Long roleId;
    private String roleName;
    private Long branchId;
    private String dataScope;
    private Long assignedBy;
    private LocalDateTime assignedAt;
    private LocalDateTime expiresAt;
    private Boolean active;
}
