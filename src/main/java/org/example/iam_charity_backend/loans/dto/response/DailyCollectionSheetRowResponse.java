package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class DailyCollectionSheetRowResponse {

    private Long borrowerId;
    private String borrowerName;
    private Long loanId;
    private String loanNumber;
    private Long scheduleId;
    private LocalDate dueDate;
    private Integer installmentNumber;
    private BigDecimal principalDue;
    private BigDecimal interestDue;
    private BigDecimal feesDue;
    private BigDecimal penaltyDue;
    private BigDecimal totalDue;
    private String phone;
    private String loanOfficer;
    private String branch;
}
