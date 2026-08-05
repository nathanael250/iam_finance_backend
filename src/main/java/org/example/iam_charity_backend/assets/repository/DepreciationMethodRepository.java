package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.DepreciationMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepreciationMethodRepository extends JpaRepository<DepreciationMethod, Long> {
    Optional<DepreciationMethod> findByNameIgnoreCase(String name);
    List<DepreciationMethod> findByActiveOrderByNameAsc(Boolean active);
}
