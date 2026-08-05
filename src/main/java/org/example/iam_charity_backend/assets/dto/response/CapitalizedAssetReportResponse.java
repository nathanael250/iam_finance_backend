package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CapitalizedAssetReportResponse {
    private String assetNumber;
    private String assetName;
    private BigDecimal cost;
    private BigDecimal accumulatedDepreciation;
    private BigDecimal netBookValue;
}
