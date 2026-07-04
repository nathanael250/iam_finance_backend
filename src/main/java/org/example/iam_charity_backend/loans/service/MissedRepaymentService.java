package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSummaryResponse;

public interface MissedRepaymentService {

    PageResponse<MissedRepaymentResponse> getMissedRepayments(
            Integer daysThreshold, String clientSearch, Long loanOfficerId, String branch,
            String sortBy, String sortOrder, int page, int size
    );

    MissedRepaymentSummaryResponse getMissedRepaymentsSummary(
            Integer daysThreshold, String branch, Long loanOfficerId
    );
}
