package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CashFlowSectionResponse {
    private String cashFlowType;
    private BigDecimal receipts;
    private BigDecimal payments;
    private BigDecimal netCashFlow;
    private List<CashFlowLineResponse> lines;
}
