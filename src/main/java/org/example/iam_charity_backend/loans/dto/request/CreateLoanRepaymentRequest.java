package org.example.iam_charity_backend.loans.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.entity.LoanRepayment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateLoanRepaymentRequest {

    private Long loanId;
    private Long scheduleId;
    private LocalDate paymentDate;
    private BigDecimal amountPaid;
    private BigDecimal principalPaid;
    private BigDecimal interestPaid;
    private BigDecimal penaltyPaid;
    private PaymentMethod paymentMethod;
    private Long receivedAccountId;
    private String referenceNumber;
    private Long receivedById;
    private String notes;
}
