package org.example.iam_charity_backend.loans.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ScenarioCompareRequest {

    private List<ScenarioItem> scenarios;

    @Getter
    @Setter
    public static class ScenarioItem {
        @JsonProperty("scenario_name")
        private String scenarioName;

        @JsonProperty("principal_amount")
        private BigDecimal principalAmount;

        @JsonProperty("loan_release_date")
        private String loanReleaseDate;

        @JsonProperty("interest_method")
        private String interestMethod;

        @JsonProperty("interest_type")
        private String interestType;

        @JsonProperty("primary_interest_rate")
        private BigDecimal primaryInterestRate;

        @JsonProperty("primary_rate_period")
        private String primaryRatePeriod;

        @JsonProperty("primary_duration")
        private BigDecimal primaryDuration;

        @JsonProperty("primary_duration_unit")
        private String primaryDurationUnit;

        @JsonProperty("repayment_cycle")
        private String repaymentCycle;

        @JsonProperty("number_of_repayments")
        private Integer numberOfRepayments;
    }
}
