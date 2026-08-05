package org.example.iam_charity_backend.rbac.service;

import org.example.iam_charity_backend.rbac.dto.request.AssignRolePermissionsRequest;
import org.example.iam_charity_backend.rbac.dto.request.AssignUserRoleRequest;
import org.example.iam_charity_backend.rbac.dto.response.PermissionResponse;
import org.example.iam_charity_backend.rbac.dto.response.RolePermissionResponse;
import org.example.iam_charity_backend.rbac.dto.response.UserEffectivePermissionsResponse;
import org.example.iam_charity_backend.rbac.dto.response.UserRoleResponse;

import java.util.List;

public interface RbacService {

    List<PermissionResponse> getPermissions();

    RolePermissionResponse getRolePermissions(Long roleId);

    RolePermissionResponse replaceRolePermissions(Long roleId, AssignRolePermissionsRequest request);

    List<UserRoleResponse> getUserRoles(Long userId);

    UserRoleResponse assignUserRole(Long userId, AssignUserRoleRequest request);

    void deactivateUserRole(Long userId, Long userRoleId);

    UserEffectivePermissionsResponse getUserEffectivePermissions(Long userId);

    List<String> getEffectivePermissionCodes(Long userId);
}
