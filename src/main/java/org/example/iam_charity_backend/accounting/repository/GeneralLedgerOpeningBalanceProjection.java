package org.example.iam_charity_backend.accounting.repository;

import java.math.BigDecimal;

public interface GeneralLedgerOpeningBalanceProjection {
    Long getAccountId();

    String getAccountGroup();

    BigDecimal getOpeningDebit();

    BigDecimal getOpeningCredit();
}
