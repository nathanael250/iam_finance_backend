package org.example.iam_charity_backend.rbac.repository;

import org.example.iam_charity_backend.rbac.entity.PermissionModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermissionModuleRepository extends JpaRepository<PermissionModule, Long> {

    List<PermissionModule> findByActiveTrueOrderBySortOrderAscNameAsc();
}
