package org.example.iam_charity_backend.loans.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class EffectiveRatesRequest {

    @JsonProperty("nominal_rate")
    private BigDecimal nominalRate;

    @JsonProperty("rate_period")
    private String ratePeriod;

    @JsonProperty("compounding_frequency")
    private String compoundingFrequency;

    @JsonProperty("loan_duration")
    private Integer loanDuration;

    @JsonProperty("duration_unit")
    private String durationUnit;
}
