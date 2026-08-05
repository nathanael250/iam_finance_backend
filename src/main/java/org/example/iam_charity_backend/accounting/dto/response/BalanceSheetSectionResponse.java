package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class BalanceSheetSectionResponse {
    private String section;
    private BigDecimal total;
    private List<BalanceSheetAccountTypeResponse> accountTypes;
}
