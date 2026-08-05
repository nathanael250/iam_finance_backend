package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssetCategoryResponse {
    private Long id;
    private String name;
    private String description;
    private Long assetAccountId;
    private String assetAccountName;
    private Long accumulatedDepreciationAccountId;
    private String accumulatedDepreciationAccountName;
    private Long depreciationExpenseAccountId;
    private String depreciationExpenseAccountName;
    private Long disposalGainLossAccountId;
    private String disposalGainLossAccountName;
    private Long depreciationMethodId;
    private String depreciationMethodName;
    private Integer usefulLifeMonths;
    private java.math.BigDecimal defaultSalvagePercentage;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
