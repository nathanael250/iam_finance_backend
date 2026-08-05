package org.example.iam_charity_backend.assets.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "asset_disposals", uniqueConstraints = @UniqueConstraint(name = "uk_asset_disposals_asset", columnNames = "asset_id"))
public class AssetDisposal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "disposal_type_id", nullable = false)
    private Long disposalTypeId;

    @Column(name = "disposal_date", nullable = false)
    private LocalDate disposalDate;

    @Column(name = "gross_asset_cost", nullable = false, precision = 18, scale = 2)
    private BigDecimal grossAssetCost;

    @Column(name = "accumulated_depreciation", nullable = false, precision = 18, scale = 2)
    private BigDecimal accumulatedDepreciation;

    @Column(name = "book_value", nullable = false, precision = 18, scale = 2)
    private BigDecimal bookValue;

    @Column(name = "sale_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal saleAmount = BigDecimal.ZERO;

    @Column(name = "gain_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal gainAmount = BigDecimal.ZERO;

    @Column(name = "loss_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal lossAmount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proceeds_account_id")
    private ChartOfAccount proceedsAccount;

    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(name = "buyer_name", length = 150)
    private String buyerName;

    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
