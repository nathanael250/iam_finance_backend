package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssetCategoryRequest {
    private String name;
    private String description;
    private Long assetAccountId;
    private Long accumulatedDepreciationAccountId;
    private Long depreciationExpenseAccountId;
    private Long disposalGainLossAccountId;
    private Long depreciationMethodId;
    private Integer usefulLifeMonths;
    private java.math.BigDecimal defaultSalvagePercentage;
    private Boolean active;
}
