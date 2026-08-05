package org.example.iam_charity_backend.bank_accounts.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class BankAccountResponse {
    private Long id;
    private String bankName;
    private String accountName;
    private String accountNumber;
    private Long chartAccountId;
    private String chartAccountCode;
    private String chartAccountName;
    private BigDecimal openingBalance;
    private LocalDate openingBalanceDate;
    private Boolean defaultAccount;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
