package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class DisposeAssetRequest {
    private Long disposalTypeId;
    private LocalDate disposalDate;
    private BigDecimal disposalAmount;
    private BigDecimal saleAmount;
    private Long bankAccountId;
    private Long destinationAccountId;
    private Long proceedsAccountId;
    private String buyerName;
    private String referenceNumber;
    private String reason;
    private String remarks;
    private String notes;
    private Long createdById;
}
