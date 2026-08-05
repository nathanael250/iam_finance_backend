package org.example.iam_charity_backend.expenses.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.expenses.entity.Expense.RecurringFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateExpenseRequest {
    private LocalDate expenseDate;
    private Long categoryId;
    private BigDecimal amount;
    private Long vendorId;
    private String description;
    private Long cashAccountId;
    private BigDecimal taxAmount;
    private Long loanId;
    private Long branchId;
    private Boolean recurring;
    private RecurringFrequency recurringFrequency;
    private LocalDate nextRunDate;
    private Long createdById;
}
