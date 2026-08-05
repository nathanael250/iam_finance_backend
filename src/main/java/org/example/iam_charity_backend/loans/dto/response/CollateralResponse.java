package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
public class CollateralResponse {

    private Long id;
    private String collateralNumber;
    private Long loanId;
    private String loanNumber;
    private Long collateralTypeId;
    private String collateralTypeName;
    private Long statusId;
    private String statusName;
    private String collateralName;
    private BigDecimal estimatedValue;
    private LocalDate valuationDate;
    private String conditionStatus;
    private String description;
    private String collateralImagePath;
    private Map<String, Object> assetDetails;
    private java.util.List<CollateralImageResponse> images;
    private java.util.List<CollateralDocumentResponse> documents;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
