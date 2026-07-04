package org.example.iam_charity_backend.loans.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class QuickCalculateRequest {

    @JsonProperty("preset_name")
    private String presetName;

    @JsonProperty("principal_amount")
    private BigDecimal principalAmount;

    @JsonProperty("custom_rate")
    private BigDecimal customRate;
}
