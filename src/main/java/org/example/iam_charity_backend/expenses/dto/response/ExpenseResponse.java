package org.example.iam_charity_backend.expenses.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.expenses.entity.Expense.ExpenseStatus;
import org.example.iam_charity_backend.expenses.entity.Expense.RecurringFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class ExpenseResponse {
    private Long id;
    private String expenseNumber;
    private LocalDate expenseDate;
    private Long categoryId;
    private String categoryName;
    private BigDecimal amount;
    private Long vendorId;
    private String vendorName;
    private String description;
    private Long cashAccountId;
    private String cashAccountName;
    private BigDecimal taxAmount;
    private Long loanId;
    private String loanNumber;
    private Long branchId;
    private String branchName;
    private Boolean recurring;
    private RecurringFrequency recurringFrequency;
    private LocalDate nextRunDate;
    private ExpenseStatus status;
    private Long createdById;
    private String createdByName;
    private Long accountingJournalId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
