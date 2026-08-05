package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetVerificationRepository extends JpaRepository<AssetVerification, Long> {
    List<AssetVerification> findByAssetIdOrderByVerificationDateDesc(Long assetId);
}
