package org.example.iam_charity_backend.rbac.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssignUserRoleRequest {

    private Long roleId;
    private Long branchId;
    private String dataScope;
    private Long assignedBy;
    private LocalDateTime expiresAt;
}
