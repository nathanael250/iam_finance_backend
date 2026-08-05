package org.example.iam_charity_backend.accounting.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface GeneralLedgerLineProjection {
    Long getJournalEntryId();

    Long getJournalEntryLineId();

    LocalDate getJournalDate();

    String getReference();

    String getDescription();

    Long getAccountId();

    String getAccountCode();

    String getAccountName();

    Long getAccountTypeId();

    String getAccountType();

    String getAccountGroup();

    BigDecimal getDebitAmount();

    BigDecimal getCreditAmount();
}
