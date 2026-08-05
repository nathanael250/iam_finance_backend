package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class AssetResponse {
    private Long id;
    private String assetNumber;
    private String assetName;
    private Long assetCategoryId;
    private String assetCategoryName;
    private Long branchId;
    private String branchName;
    private Long vendorId;
    private String vendorName;
    private String brand;
    private String model;
    private Boolean capitalized;
    private Long acquisitionTypeId;
    private String acquisitionTypeName;
    private LocalDate acquisitionDate;
    private BigDecimal acquisitionValue;
    private BigDecimal openingAccumulatedDepreciation;
    private Long offsetAccountId;
    private String offsetAccountName;
    private Long acquisitionJournalEntryId;
    private Long depreciationMethodId;
    private String depreciationMethodName;
    private LocalDate inServiceDate;
    private Integer usefulLifeMonths;
    private BigDecimal salvageValue;
    private Long assetStatusId;
    private String assetStatusName;
    private String department;
    private String location;
    private String custodian;
    private BigDecimal currentBookValue;
    private BigDecimal accumulatedDepreciation;
    private String serialNumber;
    private String assetTag;
    private String description;
    private String assignedTo;
    private Long assetConditionId;
    private String assetConditionName;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
