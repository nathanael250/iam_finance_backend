package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class BalanceSheetAccountTypeResponse {
    private String accountType;
    private BigDecimal total;
    private List<BalanceSheetAccountLineResponse> accounts;
}
