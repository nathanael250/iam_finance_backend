package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetMaintenanceRepository extends JpaRepository<AssetMaintenance, Long> {
    List<AssetMaintenance> findByAssetIdOrderByMaintenanceDateDesc(Long assetId);
}
