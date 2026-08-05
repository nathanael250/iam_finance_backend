package org.example.iam_charity_backend.assets.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "asset_depreciation_history")
public class AssetDepreciationHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "depreciation_schedule_id", nullable = false, unique = true)
    private Long depreciationScheduleId;

    @Column(name = "depreciation_date", nullable = false)
    private LocalDate depreciationDate;

    @Column(name = "depreciation_amount", precision = 18, scale = 2)
    private BigDecimal depreciationAmount;

    @Column(name = "accumulated_depreciation_before", nullable = false, precision = 18, scale = 2)
    private BigDecimal accumulatedDepreciationBefore = BigDecimal.ZERO;

    @Column(name = "accumulated_depreciation_after", nullable = false, precision = 18, scale = 2)
    private BigDecimal accumulatedDepreciationAfter = BigDecimal.ZERO;

    @Column(name = "book_value_before", nullable = false, precision = 18, scale = 2)
    private BigDecimal bookValueBefore = BigDecimal.ZERO;

    @Column(name = "book_value_after", nullable = false, precision = 18, scale = 2)
    private BigDecimal bookValueAfter = BigDecimal.ZERO;

    @Column(name = "journal_entry_id", nullable = false)
    private Long journalEntryId;

    @Column(name = "posted_by")
    private Long postedBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
