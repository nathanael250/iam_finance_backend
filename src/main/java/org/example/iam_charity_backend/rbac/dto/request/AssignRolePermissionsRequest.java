package org.example.iam_charity_backend.rbac.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AssignRolePermissionsRequest {

    private List<Long> permissionIds;
    private Long grantedBy;
}
