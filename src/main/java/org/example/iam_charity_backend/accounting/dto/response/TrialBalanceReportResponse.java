package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class TrialBalanceReportResponse {
    private LocalDate fromDate;
    private LocalDate toDate;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private BigDecimal difference;
    private Boolean balanced;
    private List<TrialBalanceAccountResponse> accounts;
}
