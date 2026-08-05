package org.example.iam_charity_backend.rbac.repository;

import org.example.iam_charity_backend.rbac.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    Optional<Permission> findByCode(String code);

    List<Permission> findByActiveTrueOrderBySortOrderAscCodeAsc();

    @Query("""
            SELECT DISTINCT p.code FROM UserRole ur
            JOIN RolePermission rp ON rp.role = ur.role
            JOIN Permission p ON p = rp.permission
            JOIN p.feature f
            JOIN f.module m
            JOIN p.action a
            WHERE ur.user.id = :userId
            AND ur.active = true
            AND (ur.expiresAt IS NULL OR ur.expiresAt > CURRENT_TIMESTAMP)
            AND ur.role.active = true
            AND rp.allowed = true
            AND p.active = true
            AND f.active = true
            AND m.active = true
            AND a.active = true
            AND p.id NOT IN (
                SELECT denied.permission.id FROM UserPermissionOverride denied
                WHERE denied.user.id = :userId
                AND denied.effect = 'DENY'
                AND (denied.expiresAt IS NULL OR denied.expiresAt > CURRENT_TIMESTAMP)
            )
            """)
    List<String> findRolePermissionCodesForUser(@Param("userId") Long userId);

    @Query("""
            SELECT DISTINCT p.code FROM UserPermissionOverride override
            JOIN Permission p ON p = override.permission
            WHERE override.user.id = :userId
            AND override.effect = 'ALLOW'
            AND (override.expiresAt IS NULL OR override.expiresAt > CURRENT_TIMESTAMP)
            AND p.active = true
            """)
    List<String> findAllowedOverridePermissionCodesForUser(@Param("userId") Long userId);
}
