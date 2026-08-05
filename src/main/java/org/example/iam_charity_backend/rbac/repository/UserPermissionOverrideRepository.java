package org.example.iam_charity_backend.rbac.repository;

import org.example.iam_charity_backend.rbac.entity.UserPermissionOverride;
import org.example.iam_charity_backend.rbac.entity.UserPermissionOverrideId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPermissionOverrideRepository extends JpaRepository<UserPermissionOverride, UserPermissionOverrideId> {
}
