package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class CashFlowReportResponse {
    private LocalDate fromDate;
    private LocalDate toDate;
    private BigDecimal totalReceipts;
    private BigDecimal totalPayments;
    private BigDecimal netCashFlow;
    private BigDecimal previousBalance;
    private BigDecimal closingBalance;
    private List<CashFlowSectionResponse> sections;
}
