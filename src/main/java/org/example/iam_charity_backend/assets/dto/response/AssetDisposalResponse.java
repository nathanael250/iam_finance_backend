package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class AssetDisposalResponse {
    private Long id;
    private Long assetId;
    private LocalDate disposalDate;
    private BigDecimal disposalAmount;
    private Long destinationAccountId;
    private String destinationAccountName;
    private BigDecimal gainAmount;
    private BigDecimal lossAmount;
    private BigDecimal gainLoss;
    private Long journalEntryId;
    private String remarks;
}
