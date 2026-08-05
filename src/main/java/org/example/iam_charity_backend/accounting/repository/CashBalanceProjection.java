package org.example.iam_charity_backend.accounting.repository;

import java.math.BigDecimal;

public interface CashBalanceProjection {
    BigDecimal getDebitTotal();

    BigDecimal getCreditTotal();
}
