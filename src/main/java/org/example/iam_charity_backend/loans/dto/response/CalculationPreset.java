package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CalculationPreset {

    private String name;
    private String description;
    private String interestMethod;
    private String interestType;
    private BigDecimal interestRatePerMonth;
    private BigDecimal interestRatePerWeek;
    private BigDecimal effectiveRatePerLoan;
    private String primaryRatePeriod;
    private Integer loanDurationMonths;
    private Integer loanDurationWeeks;
    private Integer loanDurationDays;
    private String primaryDurationUnit;
    private String repaymentCycle;
    private Integer numberOfRepayments;
}
