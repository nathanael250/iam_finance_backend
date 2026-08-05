package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class GeneralLedgerAccountResponse {
    private Long accountId;
    private String accountCode;
    private String accountName;
    private String accountGroup;
    private Long accountTypeId;
    private String accountType;
    private BigDecimal openingBalance;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private BigDecimal closingBalance;
    private List<GeneralLedgerEntryResponse> entries;
}
