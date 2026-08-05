package org.example.iam_charity_backend.loans.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Getter
@Setter
public class CreateCollateralRequest {

    private Long loanId;
    private Long collateralTypeId;
    private String collateralName;
    private BigDecimal estimatedValue;
    private LocalDate valuationDate;
    private String conditionStatus;
    private String description;
    private String collateralImagePath;

    @JsonAlias("asset_details")
    private Map<String, Object> assetDetails;
}
