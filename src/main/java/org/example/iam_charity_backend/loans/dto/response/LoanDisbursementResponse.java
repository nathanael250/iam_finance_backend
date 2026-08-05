package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.entity.LoanDisbursement.DisbursementPaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanDisbursementResponse {

    private Long id;
    private Long loanId;
    private String loanNumber;
    private BigDecimal amount;
    private LocalDateTime disbursementDate;
    private DisbursementPaymentMethod paymentMethod;
    private Long sourceAccountId;
    private String sourceAccountName;
    private Long accountingJournalId;
    private String referenceNumber;
    private String notes;
    private Long disbursedById;
    private String disbursedByName;
    private LocalDateTime createdAt;
}
