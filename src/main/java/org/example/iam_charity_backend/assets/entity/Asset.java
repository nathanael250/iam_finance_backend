package org.example.iam_charity_backend.assets.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.expenses.entity.Vendor;
import org.example.iam_charity_backend.users.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "assets", uniqueConstraints = @UniqueConstraint(name = "uk_assets_asset_number", columnNames = "asset_number"))
public class Asset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "asset_number", nullable = false, length = 30)
    private String assetNumber;

    @Column(name = "asset_name", nullable = false, length = 150)
    private String assetName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_category_id", nullable = false)
    private AssetCategory assetCategory;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;

    @Column(length = 100)
    private String brand;

    @Column(length = 100)
    private String model;

    @Column(nullable = false)
    private Boolean capitalized = Boolean.TRUE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "acquisition_type_id", nullable = false)
    private AcquisitionType acquisitionType;

    @Column(name = "acquisition_date", nullable = false)
    private LocalDate acquisitionDate;

    @Column(name = "acquisition_value", nullable = false, precision = 18, scale = 2)
    private BigDecimal acquisitionValue;

    @Column(name = "opening_accumulated_depreciation", nullable = false, precision = 18, scale = 2)
    private BigDecimal openingAccumulatedDepreciation = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offset_account_id")
    private ChartOfAccount offsetAccount;

    @Column(name = "acquisition_journal_entry_id")
    private Long acquisitionJournalEntryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "depreciation_method_id", nullable = false)
    private DepreciationMethod depreciationMethod;

    @Column(name = "in_service_date")
    private LocalDate inServiceDate;

    @Column(name = "useful_life_months")
    private Integer usefulLifeMonths;

    @Column(name = "salvage_value", precision = 18, scale = 2)
    private BigDecimal salvageValue = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_status_id", nullable = false)
    private AssetStatus assetStatus;

    @Column(length = 100)
    private String department;

    @Column(length = 150)
    private String location;

    @Column(length = 150)
    private String custodian;

    @Column(name = "serial_number", length = 150)
    private String serialNumber;

    @Column(name = "asset_tag", length = 100)
    private String assetTag;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "assigned_to", length = 150)
    private String assignedTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_condition_id")
    private AssetCondition condition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum LegacyAcquisitionType { PURCHASED, OPENING_BALANCE }
    public enum LegacyDepreciationMethod { NO_DEPRECIATION, STRAIGHT_LINE, DECLINING_BALANCE, DOUBLE_DECLINING_BALANCE, SUM_OF_YEARS_DIGITS, MANUAL_ENTRY }
    public enum LegacyAssetStatus { IN_SERVICE, OUT_OF_SERVICE, UNDER_MAINTENANCE, DISPOSED, WRITTEN_OFF }
    public enum LegacyAssetCondition { EXCELLENT, GOOD, FAIR, POOR, DAMAGED }
}
