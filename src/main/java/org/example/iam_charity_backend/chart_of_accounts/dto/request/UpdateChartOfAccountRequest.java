package org.example.iam_charity_backend.chart_of_accounts.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateChartOfAccountRequest {

    private String companyName;
    private String code;
    private String name;
    private Long accountTypeId;
    private Long accountGroupId;
    private Long parentId;
    private Long cashFlowTypeId;
    private Boolean bringForward;
    private String ledger;
    private Boolean locked;
}
