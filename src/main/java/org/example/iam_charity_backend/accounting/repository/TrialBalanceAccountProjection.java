package org.example.iam_charity_backend.accounting.repository;

import java.math.BigDecimal;

public interface TrialBalanceAccountProjection {
    Long getAccountId();

    String getAccountCode();

    String getAccountName();

    String getAccountType();

    String getAccountGroup();

    BigDecimal getDebitTotal();

    BigDecimal getCreditTotal();
}
