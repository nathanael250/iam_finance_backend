package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MissedRepaymentResponse {

    private Long scheduleId;
    private Long loanId;
    private String loanNumber;
    private String loanAccount;
    private String clientName;
    private String clientNumber;
    private String clientMobile;
    private String clientEmail;
    private Integer installmentNumber;
    private LocalDate dueDate;
    private BigDecimal principalDue;
    private BigDecimal interestDue;
    private BigDecimal totalDue;
    private BigDecimal principalPaid;
    private BigDecimal interestPaid;
    private BigDecimal totalPaid;
    private BigDecimal outstandingAmount;
    private Integer daysSinceLastUnpaid;
    private String scheduleStatus;
    private String loanStatus;
    private String loanOfficerName;
    private String loanOfficerEmployeeId;
    private LocalDate lastPaymentDate;
    private String paymentType;
}
