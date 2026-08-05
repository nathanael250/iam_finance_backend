package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PastMaturityLoanRowResponse {

    private String borrowerName;
    private String loanNumber;
    private LocalDate releasedDate;
    private LocalDate maturityDate;
    private BigDecimal outstandingPrincipal;
    private BigDecimal outstandingInterest;
    private BigDecimal outstandingPenalty;
    private BigDecimal totalOutstanding;
    private String phone;
    private String loanOfficer;
}
