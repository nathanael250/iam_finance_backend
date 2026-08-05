package org.example.iam_charity_backend.loans.penalty.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyCalculationBase;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyFrequency;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltySource;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class PenaltySettingsResponse {

    private Long id;
    private Long loanProductId;
    private String loanProductName;
    private Long loanId;
    private String loanNumber;
    private String name;
    private String description;
    private PenaltySource settingsSource;
    private String settingsSourceLabel;
    private PenaltyRuleResponse lateRepaymentPenalty;
    private PenaltyRuleResponse afterMaturityPenalty;
    private Long incomeAccountId;
    private String incomeAccountCode;
    private String incomeAccountName;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private LocalDate appliesToLoansReleasedFrom;
    private Boolean active;
    private Long createdById;
    private String createdByName;
    private Long updatedById;
    private String updatedByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    public static class PenaltyRuleResponse {
        private Boolean enabled;
        private String status;
        private Integer gracePeriodDays;
        private PenaltyType penaltyType;
        private BigDecimal penaltyRate;
        private PenaltyFrequency frequency;
        private PenaltyCalculationBase calculationBase;
        private BigDecimal maximumPenalty;
        private Long incomeAccountId;
        private String incomeAccountCode;
        private String incomeAccountName;
    }
}
