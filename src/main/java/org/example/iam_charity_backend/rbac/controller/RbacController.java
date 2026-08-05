package org.example.iam_charity_backend.rbac.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.rbac.dto.request.AssignRolePermissionsRequest;
import org.example.iam_charity_backend.rbac.dto.request.AssignUserRoleRequest;
import org.example.iam_charity_backend.rbac.dto.response.PermissionResponse;
import org.example.iam_charity_backend.rbac.dto.response.RolePermissionResponse;
import org.example.iam_charity_backend.rbac.dto.response.UserEffectivePermissionsResponse;
import org.example.iam_charity_backend.rbac.dto.response.UserRoleResponse;
import org.example.iam_charity_backend.rbac.service.RbacService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RbacController {

    private final RbacService rbacService;

    public RbacController(RbacService rbacService) {
        this.rbacService = rbacService;
    }

    @GetMapping("/permissions")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> getPermissions() {
        return ResponseEntity.ok(ApiResponse.success("Permissions retrieved successfully", rbacService.getPermissions()));
    }

    @GetMapping("/roles/{roleId}/permissions")
    public ResponseEntity<ApiResponse<RolePermissionResponse>> getRolePermissions(@PathVariable Long roleId) {
        return ResponseEntity.ok(ApiResponse.success("Role permissions retrieved successfully", rbacService.getRolePermissions(roleId)));
    }

    @PutMapping("/roles/{roleId}/permissions")
    public ResponseEntity<ApiResponse<RolePermissionResponse>> replaceRolePermissions(
            @PathVariable Long roleId,
            @RequestBody AssignRolePermissionsRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Role permissions updated successfully", rbacService.replaceRolePermissions(roleId, request)));
    }

    @GetMapping("/users/{userId}/roles")
    public ResponseEntity<ApiResponse<List<UserRoleResponse>>> getUserRoles(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success("User roles retrieved successfully", rbacService.getUserRoles(userId)));
    }

    @PostMapping("/users/{userId}/roles")
    public ResponseEntity<ApiResponse<UserRoleResponse>> assignUserRole(
            @PathVariable Long userId,
            @RequestBody AssignUserRoleRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("User role assigned successfully", rbacService.assignUserRole(userId, request)));
    }

    @DeleteMapping("/users/{userId}/roles/{userRoleId}")
    public ResponseEntity<ApiResponse<Void>> deactivateUserRole(
            @PathVariable Long userId,
            @PathVariable Long userRoleId
    ) {
        rbacService.deactivateUserRole(userId, userRoleId);
        return ResponseEntity.ok(ApiResponse.success("User role deactivated successfully", null));
    }

    @GetMapping("/users/{userId}/permissions")
    public ResponseEntity<ApiResponse<UserEffectivePermissionsResponse>> getUserEffectivePermissions(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success("User permissions retrieved successfully", rbacService.getUserEffectivePermissions(userId)));
    }
}
