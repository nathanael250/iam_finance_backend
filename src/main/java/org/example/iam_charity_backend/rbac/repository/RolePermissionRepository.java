package org.example.iam_charity_backend.rbac.repository;

import org.example.iam_charity_backend.rbac.entity.RolePermission;
import org.example.iam_charity_backend.rbac.entity.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {

    List<RolePermission> findByRoleId(Long roleId);

    void deleteByRoleId(Long roleId);
}
