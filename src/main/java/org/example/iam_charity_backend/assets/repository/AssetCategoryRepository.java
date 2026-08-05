package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetCategoryRepository extends JpaRepository<AssetCategory, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    List<AssetCategory> findByActiveOrderByNameAsc(Boolean active);
}
