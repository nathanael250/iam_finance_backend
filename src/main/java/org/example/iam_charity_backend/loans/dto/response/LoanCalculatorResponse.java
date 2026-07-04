package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class LoanCalculatorResponse {

    private String calculationId;
    private InputParameters inputParameters;
    private CalculationResults calculationResults;
    private String calculatedAt;

    @Getter
    @Setter
    public static class InputParameters {
        private Long loanProductId;
        private String loanProductName;
        private BigDecimal principalAmount;
        private String loanReleaseDate;
        private String interestMethod;
        private String interestType;
        private InterestRates interestRates;
        private PrimaryRate primaryRate;
        private LoanDuration loanDuration;
        private PrimaryDuration primaryDuration;
        private String repaymentCycle;
        private Integer numberOfRepayments;
    }

    @Getter
    @Setter
    public static class InterestRates {
        private BigDecimal perDay;
        private BigDecimal perWeek;
        private BigDecimal perMonth;
        private BigDecimal perYear;
        private BigDecimal perLoan;
    }

    @Getter
    @Setter
    public static class PrimaryRate {
        private BigDecimal rate;
        private String period;
    }

    @Getter
    @Setter
    public static class LoanDuration {
        private Integer days;
        private Integer weeks;
        private Integer months;
        private Integer years;
    }

    @Getter
    @Setter
    public static class PrimaryDuration {
        private BigDecimal value;
        private String unit;
    }

    @Getter
    @Setter
    public static class CalculationResults {
        private BigDecimal principalAmount;
        private BigDecimal totalInterest;
        private BigDecimal totalAmount;
        private BigDecimal installmentAmount;
        private BigDecimal effectiveAnnualRate;
        private String calculationMethodUsed;
        private Integer numberOfRepayments;
        private String firstPaymentDate;
        private String maturityDate;
        private List<InstallmentRow> installments;
    }

    @Getter
    @Setter
    public static class InstallmentRow {
        private Integer installmentNumber;
        private String dueDate;
        private BigDecimal principalAmount;
        private BigDecimal interestAmount;
        private BigDecimal installmentAmount;
        private BigDecimal balanceAfter;
    }
}
