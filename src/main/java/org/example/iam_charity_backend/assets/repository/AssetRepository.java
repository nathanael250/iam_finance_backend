package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    boolean existsByAssetNumber(String assetNumber);
    boolean existsByAssetCategoryId(Long assetCategoryId);

    @Query("""
            SELECT a FROM Asset a
            JOIN FETCH a.assetCategory category
            JOIN FETCH a.branch branch
            JOIN FETCH a.acquisitionType acquisitionType
            JOIN FETCH a.depreciationMethod depreciationMethod
            JOIN FETCH a.assetStatus status
            LEFT JOIN FETCH a.condition condition
            LEFT JOIN FETCH a.vendor vendor
            LEFT JOIN FETCH a.offsetAccount offsetAccount
            LEFT JOIN FETCH a.createdBy creator
            WHERE (:branchId IS NULL OR branch.id = :branchId)
            AND (:assetCategoryId IS NULL OR category.id = :assetCategoryId)
            AND (:assetStatusId IS NULL OR status.id = :assetStatusId)
            AND (:capitalized IS NULL OR a.capitalized = :capitalized)
            ORDER BY a.createdAt DESC
            """)
    List<Asset> findFiltered(
            @Param("branchId") Long branchId,
            @Param("assetCategoryId") Long assetCategoryId,
            @Param("assetStatusId") Long assetStatusId,
            @Param("capitalized") Boolean capitalized
    );

    List<Asset> findByCapitalizedTrueOrderByCreatedAtDesc();
}
