package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class LoanArrearsResponse {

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
    private String currency;
    private LocalDate maturityDate;
    private LocalDate oldestUnpaidDueDate;
    private Integer missedInstallments;
    private BigDecimal overduePrincipal;
    private BigDecimal overdueInterest;
    private BigDecimal overdueFees;
    private BigDecimal overduePenalties;
    private BigDecimal totalArrearsAmount;
    private Integer daysInArrears;
    private BigDecimal totalOutstandingBalance;
}
