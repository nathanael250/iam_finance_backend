package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PastMaturityLoanTotalsResponse {

    private long totalLoans;
    private BigDecimal totalOutstandingPrincipal = BigDecimal.ZERO;
    private BigDecimal totalOutstandingInterest = BigDecimal.ZERO;
    private BigDecimal totalOutstandingPenalty = BigDecimal.ZERO;
    private BigDecimal grandTotalOutstanding = BigDecimal.ZERO;
}
