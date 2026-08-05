package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class CashFlowMonthlyPeriodResponse {
    private Integer year;
    private Integer month;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal totalReceipts;
    private BigDecimal totalPayments;
    private BigDecimal netCashFlow;
    private BigDecimal previousBalance;
    private BigDecimal closingBalance;
    private List<CashFlowSectionResponse> sections;
}
