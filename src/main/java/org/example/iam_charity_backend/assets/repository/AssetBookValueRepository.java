package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetBookValue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetBookValueRepository extends JpaRepository<AssetBookValue, Long> {
    List<AssetBookValue> findByAssetIdOrderByBookDateAsc(Long assetId);
    void deleteByAssetId(Long assetId);
}
