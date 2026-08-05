package org.example.iam_charity_backend.accounting.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ManualJournalLineRequest {
    private Long accountId;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
    private String description;
}
