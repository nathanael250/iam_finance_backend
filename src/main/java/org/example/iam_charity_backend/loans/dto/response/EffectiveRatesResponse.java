package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
public class EffectiveRatesResponse {

    private BigDecimal nominalAnnualRate;
    private Map<String, BigDecimal> effectiveRates;
    private InputParameters inputParameters;

    @Getter
    @Setter
    public static class InputParameters {
        private BigDecimal nominalRate;
        private String ratePeriod;
        private String compoundingFrequency;
        private Integer loanDuration;
        private String durationUnit;
    }
}
