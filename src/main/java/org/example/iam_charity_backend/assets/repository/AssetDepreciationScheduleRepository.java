package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetDepreciationSchedule;
import org.example.iam_charity_backend.assets.entity.AssetDepreciationSchedule.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AssetDepreciationScheduleRepository extends JpaRepository<AssetDepreciationSchedule, Long> {
    boolean existsByAssetId(Long assetId);
    List<AssetDepreciationSchedule> findByAssetIdOrderByPeriodNumberAsc(Long assetId);
    List<AssetDepreciationSchedule> findByAssetIdAndStatusAndDepreciationDateAfter(Long assetId, ScheduleStatus status, LocalDate depreciationDate);
}
