package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class BalanceSheetReportResponse {
    private LocalDate asOfDate;
    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal totalEquity;
    private BigDecimal currentPeriodEarnings;
    private BigDecimal totalLiabilitiesAndEquity;
    private BigDecimal difference;
    private Boolean balanced;
    private List<BalanceSheetSectionResponse> sections;
}
