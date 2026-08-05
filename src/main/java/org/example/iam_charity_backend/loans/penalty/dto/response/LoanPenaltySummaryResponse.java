package org.example.iam_charity_backend.loans.penalty.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltySource;

import java.time.LocalDate;

@Getter
@Setter
public class LoanPenaltySummaryResponse {

    private Long loanId;
    private String loanNumber;
    private Long loanProductId;
    private String loanProductName;
    private PenaltySource penaltySource;
    private String penaltySourceLabel;
    private LocalDate effectiveFrom;
    private PenaltySettingsResponse activeSettings;
    private PenaltySettingsResponse productSettings;
    private PenaltySettingsResponse loanSettings;
    private Boolean overrideConfigured;
    private String overrideStatus;
}
