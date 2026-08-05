package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class DepreciationScheduleReportResponse {
    private String assetNumber;
    private String assetName;
    private LocalDate depreciationDate;
    private BigDecimal cost;
    private BigDecimal openingBookValue;
    private BigDecimal currentDepreciation;
    private BigDecimal accumulatedDepreciation;
    private BigDecimal closingBookValue;
}
