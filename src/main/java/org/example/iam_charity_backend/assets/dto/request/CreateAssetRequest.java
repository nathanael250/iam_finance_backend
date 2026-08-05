package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateAssetRequest {
    private String assetName;
    private Long assetCategoryId;
    private Long branchId;
    private Long vendorId;
    private String brand;
    private String model;
    private Boolean capitalized;
    private Long acquisitionTypeId;
    private LocalDate acquisitionDate;
    private BigDecimal acquisitionValue;
    private BigDecimal openingAccumulatedDepreciation;
    private Long offsetAccountId;
    private Long depreciationMethodId;
    private LocalDate inServiceDate;
    private Integer usefulLifeMonths;
    private BigDecimal salvageValue;
    private Long assetStatusId;
    private Long assetConditionId;
    private String department;
    private String location;
    private String custodian;
    private String serialNumber;
    private String assetTag;
    private String description;
    private String assignedTo;
    private Long createdById;
}
