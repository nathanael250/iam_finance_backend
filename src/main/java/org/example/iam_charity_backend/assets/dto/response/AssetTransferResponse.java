package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AssetTransferResponse {
    private Long id;
    private Long fromBranchId;
    private String fromBranchName;
    private Long toBranchId;
    private String toBranchName;
    private String fromDepartment;
    private String toDepartment;
    private String fromLocation;
    private String toLocation;
    private String fromCustodian;
    private String toCustodian;
    private LocalDate transferDate;
    private Long transferredById;
    private String transferredByName;
    private String remarks;
}
