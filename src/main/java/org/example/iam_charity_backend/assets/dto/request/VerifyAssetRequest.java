package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class VerifyAssetRequest {
    private LocalDate verificationDate;
    private Long verifiedById;
    private Long conditionId;
    private String remarks;
}
