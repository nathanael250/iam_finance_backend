package org.example.iam_charity_backend.loans.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LoanCalculatorRequest {

    @JsonProperty("loan_product_id")
    private Long loanProductId;

    @JsonProperty("principal_amount")
    private BigDecimal principalAmount;

    @JsonProperty("loan_release_date")
    private String loanReleaseDate;

    @JsonProperty("interest_method")
    private String interestMethod;

    @JsonProperty("interest_type")
    private String interestType;

    @JsonProperty("interest_rate_per_day")
    private BigDecimal interestRatePerDay;

    @JsonProperty("interest_rate_per_week")
    private BigDecimal interestRatePerWeek;

    @JsonProperty("interest_rate_per_month")
    private BigDecimal interestRatePerMonth;

    @JsonProperty("interest_rate_per_year")
    private BigDecimal interestRatePerYear;

    @JsonProperty("effective_rate_per_loan")
    private BigDecimal effectiveRatePerLoan;

    @JsonProperty("primary_rate_period")
    private String primaryRatePeriod;

    @JsonProperty("primary_interest_rate")
    private BigDecimal primaryInterestRate;

    @JsonProperty("primary_duration")
    private BigDecimal primaryDuration;

    @JsonProperty("primary_duration_unit")
    private String primaryDurationUnit;

    @JsonProperty("loan_duration_days")
    private Integer loanDurationDays;

    @JsonProperty("loan_duration_weeks")
    private Integer loanDurationWeeks;

    @JsonProperty("loan_duration_months")
    private Integer loanDurationMonths;

    @JsonProperty("loan_duration_years")
    private Integer loanDurationYears;

    @JsonProperty("repayment_cycle")
    private String repaymentCycle;

    @JsonProperty("number_of_repayments")
    private Integer numberOfRepayments;

    @JsonProperty("principal")
    private BigDecimal principal;

    @JsonProperty("annualInterestRate")
    private BigDecimal annualInterestRate;

    @JsonProperty("termMonths")
    private Integer termMonths;

    @JsonProperty("repaymentFrequency")
    private String repaymentFrequency;

    @JsonProperty("interestCalculationMethod")
    private String interestCalculationMethod;

    @JsonProperty("disbursementDate")
    private String disbursementDate;

    @JsonProperty("firstRepaymentDate")
    private String firstRepaymentDate;
}
