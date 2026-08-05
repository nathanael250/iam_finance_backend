package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.entity.LoanRepayment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanRepaymentResponse {

    private Long id;
    private Long loanId;
    private String loanNumber;
    private Long scheduleId;
    private Integer installmentNumber;
    private String receiptNumber;
    private LocalDate paymentDate;
    private BigDecimal amountPaid;
    private BigDecimal principalPaid;
    private BigDecimal interestPaid;
    private BigDecimal feesPaid;
    private BigDecimal penaltyPaid;
    private PaymentMethod paymentMethod;
    private Long receivedAccountId;
    private String receivedAccountName;
    private Long accountingJournalId;
    private String referenceNumber;
    private Long receivedById;
    private String receivedByName;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
