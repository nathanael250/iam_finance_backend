package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AssetVerificationResponse {
    private Long id;
    private LocalDate verificationDate;
    private Long verifiedById;
    private String verifiedByName;
    private Long conditionId;
    private String conditionName;
    private String remarks;
}
