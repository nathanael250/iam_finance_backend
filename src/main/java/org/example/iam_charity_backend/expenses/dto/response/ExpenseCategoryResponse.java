package org.example.iam_charity_backend.expenses.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.expenses.entity.ExpenseCategory.ExpenseType;

import java.time.LocalDateTime;

@Getter
@Setter
public class ExpenseCategoryResponse {
    private Long id;
    private String name;
    private String description;
    private ExpenseType expenseType;
    private Long expenseAccountId;
    private String expenseAccountCode;
    private String expenseAccountName;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
