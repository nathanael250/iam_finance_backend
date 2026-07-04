package org.example.iam_charity_backend.loan_products.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.FeeType;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.InterestCalculationMethod;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.TermUnit;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanProductResponse {

    private Long id;
    private String name;
    private String code;
    private String description;
    private BigDecimal nominalInterestRate;
    private InterestCalculationMethod interestCalculationMethod;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Integer minTerm;
    private Integer maxTerm;
    private TermUnit termUnit;
    private RepaymentFrequency defaultFrequency;
    private FeeType applicationFeeType;
    private BigDecimal applicationFeeRate;
    private BigDecimal applicationFeeFixed;
    private FeeType disbursementFeeType;
    private BigDecimal disbursementFeeRate;
    private BigDecimal disbursementFeeFixed;
    private Boolean requiresCollateral;
    private Boolean requiresGuarantor;
    private Boolean isActive;
    private Long createdById;
    private String createdByName;
    private Long updatedById;
    private String updatedByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
