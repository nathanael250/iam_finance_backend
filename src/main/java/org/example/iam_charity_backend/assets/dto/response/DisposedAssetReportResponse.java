package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class DisposedAssetReportResponse {
    private Long assetId;
    private String assetCode;
    private String assetNumber;
    private String assetName;
    private LocalDate disposalDate;
    private String disposalType;
    private BigDecimal originalCost;
    private BigDecimal accumulatedDepreciation;
    private BigDecimal netBookValue;
    private BigDecimal saleProceeds;
    private BigDecimal gainAmount;
    private BigDecimal lossAmount;
    private BigDecimal gainLoss;
    private Long journalEntryId;
    private String notes;
}
