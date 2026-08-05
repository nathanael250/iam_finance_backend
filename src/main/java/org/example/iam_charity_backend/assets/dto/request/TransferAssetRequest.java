package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TransferAssetRequest {
    private Long toBranchId;
    private String toDepartment;
    private String toLocation;
    private String toCustodian;
    private LocalDate transferDate;
    private Long transferredById;
    private String remarks;
}
