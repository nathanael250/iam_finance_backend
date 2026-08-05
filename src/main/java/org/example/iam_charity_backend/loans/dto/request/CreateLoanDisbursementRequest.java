package org.example.iam_charity_backend.loans.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.entity.LoanDisbursement.DisbursementPaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CreateLoanDisbursementRequest {

    private Long loanId;
    private BigDecimal amount;
    private LocalDateTime disbursementDate;
    private DisbursementPaymentMethod paymentMethod;
    private Long sourceAccountId;
    private String referenceNumber;
    private String notes;
    private Long disbursedById;
}
