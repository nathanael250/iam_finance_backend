package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule.ScheduleStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanRepaymentScheduleResponse {

    private Long id;
    private Long loanId;
    private Integer installmentNumber;
    private LocalDate dueDate;
    private BigDecimal principalDue;
    private BigDecimal interestDue;
    private BigDecimal feesDue;
    private BigDecimal penaltyAmount;
    private BigDecimal totalDue;
    private BigDecimal principalPaid;
    private BigDecimal interestPaid;
    private BigDecimal feesPaid;
    private BigDecimal penaltyPaid;
    private BigDecimal totalPaid;
    private BigDecimal balanceAfter;
    private ScheduleStatus status;
    private LocalDate paymentDate;
    private Integer daysOverdue;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
