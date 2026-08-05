package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateAssetMaintenanceRequest {
    private LocalDate maintenanceDate;
    private String maintenanceType;
    private Long vendorId;
    private BigDecimal cost;
    private String description;
    private LocalDate nextMaintenanceDate;
}
