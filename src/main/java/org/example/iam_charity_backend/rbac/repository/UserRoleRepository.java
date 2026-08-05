package org.example.iam_charity_backend.rbac.repository;

import org.example.iam_charity_backend.rbac.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserIdAndActiveTrue(Long userId);
}
