package org.example.iam_charity_backend.loans.penalty.service;

import org.example.iam_charity_backend.loans.penalty.dto.request.PenaltySettingsRequest;
import org.example.iam_charity_backend.loans.penalty.dto.response.LoanPenaltySummaryResponse;
import org.example.iam_charity_backend.loans.penalty.dto.response.PenaltySettingsResponse;

import java.util.List;

public interface LoanPenaltySettingsService {

    PenaltySettingsResponse getProductPenaltySettings(Long loanProductId);

    List<PenaltySettingsResponse> getProductPenaltyRules(Long loanProductId);

    PenaltySettingsResponse saveProductPenaltySettings(Long loanProductId, PenaltySettingsRequest request);

    LoanPenaltySummaryResponse getLoanPenaltySummary(Long loanId);

    PenaltySettingsResponse saveLoanPenaltyOverride(Long loanId, PenaltySettingsRequest request);

    void deleteLoanPenaltyOverride(Long loanId);

    PenaltySettingsResponse ensureProductSnapshotForLoan(Long loanId, Long createdById);
}
