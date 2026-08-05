package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetCondition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssetConditionRepository extends JpaRepository<AssetCondition, Long> {
    Optional<AssetCondition> findByNameIgnoreCase(String name);
    List<AssetCondition> findByActiveOrderByNameAsc(Boolean active);
}
