package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class GeneralJournalLineResponse {
    private Long journalEntryId;
    private Long journalEntryLineId;
    private LocalDate journalDate;
    private String reference;
    private String description;
    private Long accountId;
    private String accountCode;
    private String accountName;
    private String accountGroup;
    private Long accountTypeId;
    private String accountType;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
}
