package org.example.iam_charity_backend.chart_of_accounts.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ChartOfAccountResponse {

    private Long id;
    private String companyName;
    private String code;
    private String name;
    private Long accountTypeId;
    private String accountTypeName;
    private Long accountGroupId;
    private String accountGroupName;
    private Long parentId;
    private String parentCode;
    private Long cashFlowTypeId;
    private String cashFlowTypeName;
    private Boolean bringForward;
    private String ledger;
    private Boolean locked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
