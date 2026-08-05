package org.example.iam_charity_backend.roles.mapper;

import org.example.iam_charity_backend.roles.dto.request.CreateRoleRequest;
import org.example.iam_charity_backend.roles.dto.request.UpdateRoleRequest;
import org.example.iam_charity_backend.roles.dto.response.RoleResponse;
import org.example.iam_charity_backend.roles.entity.Role;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    public Role toEntity(CreateRoleRequest request) {
        Role role = new Role();
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        return role;
    }

    public void updateEntity(Role role, UpdateRoleRequest request) {
        if (request.getName() != null) {
            role.setName(request.getName());
        }
        if (request.getDescription() != null) {
            role.setDescription(request.getDescription());
        }
        if (request.getActive() != null) {
            role.setActive(request.getActive());
        }
    }

    public RoleResponse toResponse(Role role) {
        RoleResponse response = new RoleResponse();
        response.setId(role.getId());
        response.setName(role.getName());
        response.setDescription(role.getDescription());
        response.setSystemRole(role.getSystemRole());
        response.setActive(role.getActive());
        response.setCreatedAt(role.getCreatedAt());
        response.setUpdatedAt(role.getUpdatedAt());
        return response;
    }
}
