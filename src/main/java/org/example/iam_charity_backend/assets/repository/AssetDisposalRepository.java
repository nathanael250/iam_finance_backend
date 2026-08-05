package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetDisposal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssetDisposalRepository extends JpaRepository<AssetDisposal, Long> {
    Optional<AssetDisposal> findByAssetId(Long assetId);
    boolean existsByAssetId(Long assetId);
    List<AssetDisposal> findAllByOrderByDisposalDateDesc();
}
