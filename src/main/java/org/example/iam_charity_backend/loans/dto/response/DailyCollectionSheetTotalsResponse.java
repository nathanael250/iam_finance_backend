package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DailyCollectionSheetTotalsResponse {

    private long totalLoans;
    private long totalInstallments;
    private BigDecimal totalPrincipalDue = BigDecimal.ZERO;
    private BigDecimal totalInterestDue = BigDecimal.ZERO;
    private BigDecimal totalPenalties = BigDecimal.ZERO;
    private BigDecimal totalAmountDue = BigDecimal.ZERO;
}
