package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetSubtype;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetSubtypeRepository extends JpaRepository<AssetSubtype, Long> {
    boolean existsByAssetTypeIdAndNameIgnoreCase(Long assetTypeId, String name);
    boolean existsByAssetTypeIdAndNameIgnoreCaseAndIdNot(Long assetTypeId, String name, Long id);
    List<AssetSubtype> findByAssetTypeIdOrderByNameAsc(Long assetTypeId);
    List<AssetSubtype> findByAssetTypeIdAndActiveOrderByNameAsc(Long assetTypeId, Boolean active);
}
