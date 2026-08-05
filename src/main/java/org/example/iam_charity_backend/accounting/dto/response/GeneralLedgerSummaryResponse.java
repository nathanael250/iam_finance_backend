package org.example.iam_charity_backend.accounting.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class GeneralLedgerSummaryResponse {
    private LocalDate fromDate;
    private LocalDate toDate;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private List<GeneralLedgerSummaryAccountResponse> accounts;
}
