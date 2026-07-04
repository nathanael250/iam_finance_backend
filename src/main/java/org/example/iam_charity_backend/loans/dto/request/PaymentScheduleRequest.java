package org.example.iam_charity_backend.loans.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PaymentScheduleRequest {

    @JsonProperty("principal_amount")
    private BigDecimal principalAmount;

    @JsonProperty("installment_amount")
    private BigDecimal installmentAmount;

    @JsonProperty("total_interest")
    private BigDecimal totalInterest;

    @JsonProperty("number_of_repayments")
    private Integer numberOfRepayments;

    @JsonProperty("first_payment_date")
    private String firstPaymentDate;

    @JsonProperty("repayment_cycle")
    private String repaymentCycle;

    @JsonProperty("interest_method")
    private String interestMethod;

    @JsonProperty("release_date")
    private String releaseDate;
}
