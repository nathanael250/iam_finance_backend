package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetAttachmentRepository extends JpaRepository<AssetAttachment, Long> {
    List<AssetAttachment> findByAssetIdOrderByCreatedAtDesc(Long assetId);
}
