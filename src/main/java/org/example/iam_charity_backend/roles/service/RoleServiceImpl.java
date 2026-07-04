package org.example.iam_charity_backend.roles.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.roles.dto.request.CreateRoleRequest;
import org.example.iam_charity_backend.roles.dto.request.UpdateRoleRequest;
import org.example.iam_charity_backend.roles.dto.response.RoleResponse;
import org.example.iam_charity_backend.roles.entity.Role;
import org.example.iam_charity_backend.roles.mapper.RoleMapper;
import org.example.iam_charity_backend.roles.repository.RoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    public RoleServiceImpl(RoleRepository roleRepository, RoleMapper roleMapper) {
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
    }

    @Override
    @Transactional
    public RoleResponse createRole(CreateRoleRequest request) {
        validateCreateRequest(request);

        if (roleRepository.existsByName(request.getName())) {
            throw new BadRequestException("Role name already exists");
        }

        Role role = roleMapper.toEntity(request);
        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RoleResponse> getAllRoles(int page, int size) {
        Page<Role> roles = roleRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<RoleResponse> content = roles.stream()
                .map(roleMapper::toResponse)
                .toList();
        return PageResponse.from(roles, content);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse getRoleById(Long id) {
        return roleMapper.toResponse(findRoleById(id));
    }

    @Override
    @Transactional
    public RoleResponse updateRole(Long id, UpdateRoleRequest request) {
        Role role = findRoleById(id);
        validateUpdateRequest(id, request);

        roleMapper.updateEntity(role, request);
        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        Role role = findRoleById(id);
        roleRepository.delete(role);
    }

    private Role findRoleById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }

    private void validateCreateRequest(CreateRoleRequest request) {
        if (request == null) {
            throw new BadRequestException("Role request is required");
        }
        if (!hasText(request.getName())) {
            throw new BadRequestException("Role name is required");
        }
    }

    private void validateUpdateRequest(Long id, UpdateRoleRequest request) {
        if (request == null) {
            throw new BadRequestException("Role request is required");
        }
        if (request.getName() != null) {
            if (!hasText(request.getName())) {
                throw new BadRequestException("Role name cannot be empty");
            }
            if (roleRepository.existsByNameAndIdNot(request.getName(), id)) {
                throw new BadRequestException("Role name already exists");
            }
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
