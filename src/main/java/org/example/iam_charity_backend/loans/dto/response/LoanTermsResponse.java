package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.InterestCalculationMethod;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class LoanTermsResponse {

    private Long loanId;
    private String loanNumber;
    private LoanStatus loanStatus;
    private String loanStatusLabel;
    private String loanApplicationId;
    private Long loanProductId;
    private String loanProductName;
    private String loanReminders;

    private String disbursedBy;
    private BigDecimal principalAmount;
    private String currency;
    private LocalDate loanReleaseDate;
    private InterestCalculationMethod loanInterestMethod;
    private String loanInterestMethodLabel;
    private BigDecimal loanInterestRate;
    private String loanInterest;
    private Integer loanTermMonths;
    private String loanDuration;
    private RepaymentFrequency repaymentCycle;
    private String repaymentCycleLabel;
    private Integer numberOfRepayments;
    private String decimalPlaces;
    private LocalDate interestStartDate;

    private String description;
    private String sourceOfPrincipalAmount;
    private LocalDateTime openedAt;
    private List<StatusHistoryItem> loanStatusHistory = new ArrayList<>();

    @Getter
    @Setter
    public static class StatusHistoryItem {
        private String status;
        private String statusLabel;
        private LocalDateTime dateTime;
        private String remarks;
        private Long performedById;
        private String performedByName;
    }
}
