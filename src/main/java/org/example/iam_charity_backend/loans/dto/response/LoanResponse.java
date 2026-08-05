package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrowers.entity.Borrower.WorkingStatus;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.InterestCalculationMethod;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loans.entity.Loan.EconomicSector;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanResponse {

    private Long id;
    private Long branchId;
    private String branchName;
    private Long borrowerId;
    private String borrowerName;
    private String borrowerClientNumber;
    private LocalDate borrowerDateOfBirth;
    private Integer borrowerAge;
    private String borrowerBusinessName;
    private WorkingStatus borrowerWorkingStatus;
    private String borrowerOccupation;
    private BigDecimal borrowerMonthlyIncome;
    private String borrowerAddress;
    private String borrowerCity;
    private String borrowerProvinceState;
    private String borrowerCountry;
    private String borrowerLocation;
    private Long loanProductId;
    private String loanProductName;
    private String loanNumber;
    private String loanAccount;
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
    private String loanOfficerName;
    private Long approvedById;
    private String approvedByName;
    private Long submittedById;
    private String submittedByName;
    private Long disbursedById;
    private String disbursedByName;
    private Long returnedById;
    private String returnedByName;
    private LocalDateTime applicationDate;
    private LocalDateTime approvalDate;
    private LocalDateTime submittedAt;
    private LocalDateTime disbursementDate;
    private LocalDateTime returnedAt;
    private LocalDate firstRepaymentDate;
    private LocalDate lastPaymentDate;
    private BigDecimal totalAmountPaid;
    private BigDecimal loanBalance;
    private BigDecimal principalBalance;
    private BigDecimal interestBalance;
    private Integer installmentsPaid;
    private Integer installmentsOutstanding;
    private String notes;
    private String returnReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
