package org.example.iam_charity_backend.assets.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class AssetBookValueRequest {
    private LocalDate bookDate;
    private BigDecimal bookValue;
}
