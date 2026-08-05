package org.example.iam_charity_backend.bank_accounts.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class BankAccountRequest {
    private String bankName;
    private String accountName;
    private String accountNumber;
    private Long chartAccountId;
    private BigDecimal openingBalance;
    private LocalDate openingBalanceDate;
    private Boolean defaultAccount;
    private Boolean active;
}
