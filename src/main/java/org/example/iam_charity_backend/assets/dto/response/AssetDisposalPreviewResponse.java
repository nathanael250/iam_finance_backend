package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AssetDisposalPreviewResponse {
    private Long assetId;
    private String assetNumber;
    private String assetName;
    private LocalDate disposalDate;
    private BigDecimal originalCost;
    private BigDecimal accumulatedDepreciation;
    private BigDecimal netBookValue;
    private BigDecimal saleAmount;
    private BigDecimal gainAmount;
    private BigDecimal lossAmount;
    private List<JournalLinePreview> journalLines;

    @Getter
    @Setter
    public static class JournalLinePreview {
        private Long accountId;
        private String accountCode;
        private String accountName;
        private BigDecimal debitAmount;
        private BigDecimal creditAmount;
        private String description;
    }
}
