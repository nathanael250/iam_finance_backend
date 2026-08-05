package org.example.iam_charity_backend.expenses.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectExpenseRequest {
    private String reason;
}
