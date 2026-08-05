package org.example.iam_charity_backend.rbac.service;

import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.rbac.dto.request.AssignRolePermissionsRequest;
import org.example.iam_charity_backend.rbac.dto.request.AssignUserRoleRequest;
import org.example.iam_charity_backend.rbac.dto.response.PermissionResponse;
import org.example.iam_charity_backend.rbac.dto.response.RolePermissionResponse;
import org.example.iam_charity_backend.rbac.dto.response.UserEffectivePermissionsResponse;
import org.example.iam_charity_backend.rbac.dto.response.UserRoleResponse;
import org.example.iam_charity_backend.rbac.entity.Permission;
import org.example.iam_charity_backend.rbac.entity.RolePermission;
import org.example.iam_charity_backend.rbac.entity.UserRole;
import org.example.iam_charity_backend.rbac.repository.PermissionRepository;
import org.example.iam_charity_backend.rbac.repository.RolePermissionRepository;
import org.example.iam_charity_backend.rbac.repository.UserRoleRepository;
import org.example.iam_charity_backend.roles.entity.Role;
import org.example.iam_charity_backend.roles.repository.RoleRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class RbacServiceImpl implements RbacService {

    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;

    public RbacServiceImpl(
            PermissionRepository permissionRepository,
            RolePermissionRepository rolePermissionRepository,
            UserRoleRepository userRoleRepository,
            RoleRepository roleRepository,
            UserRepository userRepository,
            BranchRepository branchRepository
    ) {
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.userRoleRepository = userRoleRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getPermissions() {
        return permissionRepository.findByActiveTrueOrderBySortOrderAscCodeAsc().stream()
                .map(this::toPermissionResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RolePermissionResponse getRolePermissions(Long roleId) {
        Role role = findRole(roleId);
        List<PermissionResponse> permissions = rolePermissionRepository.findByRoleId(roleId).stream()
                .filter(rolePermission -> Boolean.TRUE.equals(rolePermission.getAllowed()))
                .map(RolePermission::getPermission)
                .map(this::toPermissionResponse)
                .toList();
        return toRolePermissionResponse(role, permissions);
    }

    @Override
    @Transactional
    public RolePermissionResponse replaceRolePermissions(Long roleId, AssignRolePermissionsRequest request) {
        if (request == null) throw new BadRequestException("Permission assignment request is required");
        Role role = findRole(roleId);
        User grantedBy = request.getGrantedBy() == null ? null : findUser(request.getGrantedBy());
        List<Long> permissionIds = request.getPermissionIds() == null ? List.of() : request.getPermissionIds();

        rolePermissionRepository.deleteByRoleId(roleId);
        List<PermissionResponse> responses = new ArrayList<>();
        for (Long permissionId : permissionIds) {
            Permission permission = findPermission(permissionId);
            RolePermission rolePermission = new RolePermission();
            rolePermission.setRole(role);
            rolePermission.setPermission(permission);
            rolePermission.setAllowed(true);
            rolePermission.setGrantedBy(grantedBy);
            rolePermissionRepository.save(rolePermission);
            responses.add(toPermissionResponse(permission));
        }
        return toRolePermissionResponse(role, responses);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserRoleResponse> getUserRoles(Long userId) {
        findUser(userId);
        return userRoleRepository.findByUserIdAndActiveTrue(userId).stream()
                .map(this::toUserRoleResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserRoleResponse assignUserRole(Long userId, AssignUserRoleRequest request) {
        if (request == null) throw new BadRequestException("User role assignment request is required");
        if (request.getRoleId() == null) throw new BadRequestException("Role is required");
        User user = findUser(userId);
        Role role = findRole(request.getRoleId());
        Branch branch = request.getBranchId() == null ? null : branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        User assignedBy = request.getAssignedBy() == null ? null : findUser(request.getAssignedBy());

        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setBranch(branch);
        userRole.setDataScope(request.getDataScope() == null || request.getDataScope().isBlank() ? "OWN" : request.getDataScope());
        userRole.setAssignedBy(assignedBy);
        userRole.setExpiresAt(request.getExpiresAt());
        return toUserRoleResponse(userRoleRepository.save(userRole));
    }

    @Override
    @Transactional
    public void deactivateUserRole(Long userId, Long userRoleId) {
        findUser(userId);
        UserRole userRole = userRoleRepository.findById(userRoleId)
                .orElseThrow(() -> new ResourceNotFoundException("User role not found"));
        if (!userRole.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("User role not found for user");
        }
        userRole.setActive(false);
        userRoleRepository.save(userRole);
    }

    @Override
    @Transactional(readOnly = true)
    public UserEffectivePermissionsResponse getUserEffectivePermissions(Long userId) {
        findUser(userId);
        UserEffectivePermissionsResponse response = new UserEffectivePermissionsResponse();
        response.setUserId(userId);
        response.setPermissions(getEffectivePermissionCodes(userId));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getEffectivePermissionCodes(Long userId) {
        Set<String> permissions = new LinkedHashSet<>();
        permissions.addAll(permissionRepository.findRolePermissionCodesForUser(userId));
        permissions.addAll(permissionRepository.findAllowedOverridePermissionCodesForUser(userId));
        return List.copyOf(permissions);
    }

    private Role findRole(Long roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Permission findPermission(Long permissionId) {
        return permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));
    }

    private PermissionResponse toPermissionResponse(Permission permission) {
        PermissionResponse response = new PermissionResponse();
        response.setId(permission.getId());
        response.setCode(permission.getCode());
        response.setLabel(permission.getLabel());
        response.setDescription(permission.getDescription());
        response.setRoutePath(permission.getRoutePath());
        response.setMenuPermission(permission.getMenuPermission());
        response.setWorkflowPermission(permission.getWorkflowPermission());
        response.setAccountingSensitive(permission.getAccountingSensitive());
        response.setModuleId(permission.getFeature().getModule().getId());
        response.setModuleCode(permission.getFeature().getModule().getCode());
        response.setModuleName(permission.getFeature().getModule().getName());
        response.setFeatureId(permission.getFeature().getId());
        response.setFeatureCode(permission.getFeature().getCode());
        response.setFeatureName(permission.getFeature().getName());
        response.setUiLocation(permission.getFeature().getUiLocation());
        response.setActionId(permission.getAction().getId());
        response.setActionCode(permission.getAction().getCode());
        response.setActionName(permission.getAction().getName());
        return response;
    }

    private RolePermissionResponse toRolePermissionResponse(Role role, List<PermissionResponse> permissions) {
        RolePermissionResponse response = new RolePermissionResponse();
        response.setRoleId(role.getId());
        response.setRoleName(role.getName());
        response.setPermissions(permissions);
        return response;
    }

    private UserRoleResponse toUserRoleResponse(UserRole userRole) {
        UserRoleResponse response = new UserRoleResponse();
        response.setId(userRole.getId());
        response.setUserId(userRole.getUser().getId());
        response.setRoleId(userRole.getRole().getId());
        response.setRoleName(userRole.getRole().getName());
        response.setBranchId(userRole.getBranch() == null ? null : userRole.getBranch().getId());
        response.setDataScope(userRole.getDataScope());
        response.setAssignedBy(userRole.getAssignedBy() == null ? null : userRole.getAssignedBy().getId());
        response.setAssignedAt(userRole.getAssignedAt());
        response.setExpiresAt(userRole.getExpiresAt());
        response.setActive(userRole.getActive());
        return response;
    }
}
