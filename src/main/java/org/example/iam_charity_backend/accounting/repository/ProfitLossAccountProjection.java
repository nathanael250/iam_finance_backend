package org.example.iam_charity_backend.accounting.repository;

import java.math.BigDecimal;

public interface ProfitLossAccountProjection {
    Long getAccountId();

    String getAccountCode();

    String getAccountName();

    String getAccountType();

    String getAccountGroup();

    BigDecimal getAmount();
}
