package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AssetRegisterReportResponse {
    private String reportName;
    private LocalDate asOfDate;
    private String currency;
    private List<CategoryGroup> categories;
    private Totals grandTotal;

    @Getter
    @Setter
    public static class CategoryGroup {
        private Long categoryId;
        private String categoryName;
        private Integer assetCount;
        private List<AssetRow> assets;
        private Totals subtotal;
    }

    @Getter
    @Setter
    public static class AssetRow {
        private Long assetId;
        private String assetName;
        private String assetCode;
        private String assetNumber;
        private String serialNumber;
        private String registrationNumber;
        private String location;
        private String departmentName;
        private String assignedEmployeeName;
        private String condition;
        private LocalDate purchaseDate;
        private LocalDate capitalizationDate;
        private LocalDate replacementDate;
        private String operationalStatus;
        private String accountingStatus;
        private BigDecimal depreciationRate;
        private BigDecimal originalCost;
        private BigDecimal revaluationAmount;
        private BigDecimal revaluedCost;
        private BigDecimal currentPeriodDepreciation;
        private BigDecimal accumulatedDepreciation;
        private BigDecimal impairmentAmount;
        private BigDecimal disposalAmount;
        private BigDecimal netBookValue;
    }

    @Getter
    @Setter
    public static class Totals {
        private BigDecimal originalCost = BigDecimal.ZERO;
        private BigDecimal revaluationAmount = BigDecimal.ZERO;
        private BigDecimal revaluedCost = BigDecimal.ZERO;
        private BigDecimal currentPeriodDepreciation = BigDecimal.ZERO;
        private BigDecimal accumulatedDepreciation = BigDecimal.ZERO;
        private BigDecimal impairmentAmount = BigDecimal.ZERO;
        private BigDecimal disposalAmount = BigDecimal.ZERO;
        private BigDecimal netBookValue = BigDecimal.ZERO;
    }
}
