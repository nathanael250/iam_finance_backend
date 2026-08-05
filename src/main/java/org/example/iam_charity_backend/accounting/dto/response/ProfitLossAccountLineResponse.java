package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProfitLossAccountLineResponse {
    private Long accountId;
    private String accountCode;
    private String accountName;
    private BigDecimal amount;
}
