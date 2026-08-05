package org.example.iam_charity_backend.accounting.repository;

import java.math.BigDecimal;

public interface CashFlowMonthlyAccountProjection {
    Integer getCashFlowYear();

    Integer getCashFlowMonth();

    Long getAccountId();

    String getAccountCode();

    String getAccountName();

    String getCashFlowType();

    BigDecimal getAmount();
}
