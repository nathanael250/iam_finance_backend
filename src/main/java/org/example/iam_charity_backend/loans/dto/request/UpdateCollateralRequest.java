package org.example.iam_charity_backend.loans.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Getter
@Setter
public class UpdateCollateralRequest {

    private Long collateralTypeId;
    private Long statusId;
    private String collateralName;
    private BigDecimal estimatedValue;
    private LocalDate valuationDate;
    private String conditionStatus;
    private String description;
    private String collateralImagePath;
    private Map<String, Object> assetDetails;
}
