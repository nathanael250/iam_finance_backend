package org.example.iam_charity_backend.loans.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class LoanStatusActionRequest {

    private Long performedById;
    private String remarks;
    private BigDecimal approvedAmount;
    private LocalDate maturityDate;
    private LocalDate firstRepaymentDate;
}
