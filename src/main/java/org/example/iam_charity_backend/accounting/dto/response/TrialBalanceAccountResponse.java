package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TrialBalanceAccountResponse {
    private Long accountId;
    private String accountCode;
    private String accountName;
    private String accountGroup;
    private String accountType;
    private BigDecimal debitTotal;
    private BigDecimal creditTotal;
    private BigDecimal balance;
}
