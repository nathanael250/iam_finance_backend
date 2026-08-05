package org.example.iam_charity_backend.assets.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class AssetBookValueResponse {
    private Long id;
    private LocalDate bookDate;
    private BigDecimal bookValue;
}
