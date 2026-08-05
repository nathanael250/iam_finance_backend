package org.example.iam_charity_backend.assets.repository;

import org.example.iam_charity_backend.assets.entity.AssetDepreciationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface AssetDepreciationHistoryRepository extends JpaRepository<AssetDepreciationHistory, Long> {
    List<AssetDepreciationHistory> findByAssetIdOrderByDepreciationDateAsc(Long assetId);
    List<AssetDepreciationHistory> findByDepreciationDateBetweenOrderByDepreciationDateAsc(LocalDate fromDate, LocalDate toDate);

    @Query("""
            SELECT COALESCE(SUM(h.depreciationAmount), 0)
            FROM AssetDepreciationHistory h
            WHERE h.asset.id = :assetId
            AND h.journalEntryId IS NOT NULL
            AND h.depreciationDate <= :asOfDate
            """)
    BigDecimal sumPostedDepreciationUpTo(@Param("assetId") Long assetId, @Param("asOfDate") LocalDate asOfDate);

    @Query("""
            SELECT COALESCE(SUM(h.depreciationAmount), 0)
            FROM AssetDepreciationHistory h
            WHERE h.asset.id = :assetId
            AND h.journalEntryId IS NOT NULL
            AND h.depreciationDate BETWEEN :fromDate AND :toDate
            """)
    BigDecimal sumPostedDepreciationBetween(@Param("assetId") Long assetId, @Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);
}
