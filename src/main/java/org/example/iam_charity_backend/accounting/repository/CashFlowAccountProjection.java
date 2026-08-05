package org.example.iam_charity_backend.accounting.repository;

import java.math.BigDecimal;

public interface CashFlowAccountProjection {
    Long getAccountId();

    String getAccountCode();

    String getAccountName();

    String getCashFlowType();

    BigDecimal getAmount();
}
