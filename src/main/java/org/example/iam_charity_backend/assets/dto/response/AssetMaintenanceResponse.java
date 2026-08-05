package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class AssetMaintenanceResponse {
    private Long id;
    private LocalDate maintenanceDate;
    private String maintenanceType;
    private Long vendorId;
    private String vendorName;
    private BigDecimal cost;
    private String description;
    private LocalDate nextMaintenanceDate;
}
