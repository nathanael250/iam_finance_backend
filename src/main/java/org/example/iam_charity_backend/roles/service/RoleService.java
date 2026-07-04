package org.example.iam_charity_backend.roles.service;

import org.example.iam_charity_backend.roles.dto.request.CreateRoleRequest;
import org.example.iam_charity_backend.roles.dto.request.UpdateRoleRequest;
import org.example.iam_charity_backend.roles.dto.response.RoleResponse;
import org.example.iam_charity_backend.common.response.PageResponse;

public interface RoleService {

    RoleResponse createRole(CreateRoleRequest request);

    PageResponse<RoleResponse> getAllRoles(int page, int size);

    RoleResponse getRoleById(Long id);

    RoleResponse updateRole(Long id, UpdateRoleRequest request);

    void deleteRole(Long id);
}
