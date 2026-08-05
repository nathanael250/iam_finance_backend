package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MissedRepaymentSheetRowResponse {

    private String borrowerName;
    private String loanNumber;
    private Integer installmentNumber;
    private LocalDate dueDate;
    private long daysLate;
    private BigDecimal principalDue;
    private BigDecimal interestDue;
    private BigDecimal penaltyDue;
    private BigDecimal totalDue;
    private String phone;
}
