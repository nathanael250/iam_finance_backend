package org.example.iam_charity_backend.expenses.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.expenses.entity.ExpenseCategory.ExpenseType;

@Getter
@Setter
public class UpdateExpenseCategoryRequest {
    private String name;
    private String description;
    private ExpenseType expenseType;
    private Long expenseAccountId;
    private Boolean active;
}
