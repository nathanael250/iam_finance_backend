package org.example.iam_charity_backend.loans.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.InterestCalculationMethod;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loans.entity.Loan.EconomicSector;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class UpdateLoanRequest {

    private Long branchId;
    private Long borrowerId;
    private Long loanProductId;
    private String loanPurpose;
    private EconomicSector economicSector;
    private BigDecimal appliedAmount;
    private BigDecimal approvedAmount;
    private BigDecimal disbursedAmount;
    private BigDecimal interestRate;
    private InterestCalculationMethod interestRateMethod;
    private String currency;
    private Integer loanTermMonths;
    private LocalDate maturityDate;
    private RepaymentFrequency repaymentFrequency;
    private LoanStatus status;
    private Long loanOfficerId;
    private Long approvedById;
    private Long disbursedById;
    private LocalDate firstRepaymentDate;
    private LocalDate lastPaymentDate;
    private String notes;
}
