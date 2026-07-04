package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class LoanDueResponse {

    private Long loanId;
    private String loanNumber;
    private String loanAccount;
    private Long borrowerId;
    private String borrowerName;
    private String borrowerMobile;
    private Long branchId;
    private String branchName;
    private Long loanOfficerId;
    private String loanOfficerName;
    private BigDecimal disbursedAmount;
    private BigDecimal approvedAmount;
    private String currency;
    private LocalDate maturityDate;
    private Integer overdueInstallmentCount;
    private BigDecimal overdueAmount;
    private Integer nextDueInstallmentNumber;
    private LocalDate nextDueDate;
    private BigDecimal nextDueAmount;
    private Integer daysOverdue;
}
