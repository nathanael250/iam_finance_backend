package org.example.iam_charity_backend.loans.penalty.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyCalculationBase;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyFrequency;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PenaltySettingsRequest {

    private String name;
    private String description;
    private PenaltyRuleRequest lateRepaymentPenalty;
    private PenaltyRuleRequest afterMaturityPenalty;
    private Long incomeAccountId;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private LocalDate appliesToLoansReleasedFrom;
    private Boolean active;
    private Long createdById;
    private Long updatedById;

    @Getter
    @Setter
    public static class PenaltyRuleRequest {
        private Boolean enabled;
        private Integer gracePeriodDays;
        private PenaltyType penaltyType;
        private BigDecimal penaltyRate;
        private PenaltyFrequency frequency;
        private PenaltyCalculationBase calculationBase;
        private BigDecimal maximumPenalty;
    }
}
