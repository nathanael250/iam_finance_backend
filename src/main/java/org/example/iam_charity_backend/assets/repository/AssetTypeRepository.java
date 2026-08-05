package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetTypeRepository extends JpaRepository<AssetType, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    List<AssetType> findByActiveOrderByNameAsc(Boolean active);
}
