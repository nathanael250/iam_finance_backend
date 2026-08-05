package org.example.iam_charity_backend.expenses.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ExpenseSummaryResponse {
    private long totalExpenses;
    private BigDecimal totalAmount;
    private BigDecimal totalTaxes;
    private long pendingApprovals;
    private long approvedExpenses;
    private long paidExpenses;
    private long rejectedExpenses;
}
