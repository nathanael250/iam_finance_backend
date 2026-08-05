package org.example.iam_charity_backend.assets.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "asset_depreciation_schedules",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_asset_depreciation_period", columnNames = {"asset_id", "period_number"}),
                @UniqueConstraint(name = "uq_asset_depreciation_date", columnNames = {"asset_id", "depreciation_date"})
        }
)
public class AssetDepreciationSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "period_number", nullable = false)
    private Integer periodNumber;

    @Column(name = "depreciation_date", nullable = false)
    private LocalDate depreciationDate;

    @Column(name = "opening_book_value", nullable = false, precision = 18, scale = 2)
    private BigDecimal openingBookValue;

    @Column(name = "depreciation_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal depreciationAmount;

    @Column(name = "accumulated_depreciation", nullable = false, precision = 18, scale = 2)
    private BigDecimal accumulatedDepreciation;

    @Column(name = "closing_book_value", nullable = false, precision = 18, scale = 2)
    private BigDecimal closingBookValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ScheduleStatus status = ScheduleStatus.PENDING;

    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum ScheduleStatus {
        PENDING,
        POSTED,
        SKIPPED
    }
}
