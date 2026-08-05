package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MissedRepaymentSheetTotalsResponse {

    private long totalOverdueLoans;
    private long totalOverdueInstallments;
    private BigDecimal totalPrincipal = BigDecimal.ZERO;
    private BigDecimal totalInterest = BigDecimal.ZERO;
    private BigDecimal totalPenalty = BigDecimal.ZERO;
    private BigDecimal grandTotal = BigDecimal.ZERO;
}
