package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ScenarioCompareResponse {

    private List<ScenarioResult> scenarios;
    private ComparisonSummary comparisonSummary;
    private String comparedAt;

    @Getter
    @Setter
    public static class ScenarioResult {
        private String scenarioName;
        private InputParams inputParameters;
        private ScenarioCalculationResults results;
        private String error;
    }

    @Getter
    @Setter
    public static class InputParams {
        private BigDecimal principalAmount;
        private String loanReleaseDate;
        private String interestMethod;
        private String interestType;
        private BigDecimal primaryInterestRate;
        private String primaryRatePeriod;
        private BigDecimal primaryDuration;
        private String primaryDurationUnit;
        private String repaymentCycle;
        private Integer numberOfRepayments;
    }

    @Getter
    @Setter
    public static class ScenarioCalculationResults {
        private BigDecimal totalAmount;
        private BigDecimal totalInterest;
        private BigDecimal installmentAmount;
        private BigDecimal effectiveAnnualRate;
        private String maturityDate;
    }

    @Getter
    @Setter
    public static class ComparisonSummary {
        private BestWorst bestTotalAmount;
        private BestWorst worstTotalAmount;
        private BestWorst lowestInstallment;
        private BestWorst highestInstallment;
        private TotalInterestRange totalInterestRange;
    }

    @Getter
    @Setter
    public static class BestWorst {
        private String scenario;
        private BigDecimal amount;
    }

    @Getter
    @Setter
    public static class TotalInterestRange {
        private BigDecimal min;
        private BigDecimal max;
        private BigDecimal difference;
    }
}
