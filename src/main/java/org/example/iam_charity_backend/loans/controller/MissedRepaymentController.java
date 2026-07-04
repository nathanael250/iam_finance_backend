package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSummaryResponse;
import org.example.iam_charity_backend.loans.service.MissedRepaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/missed-repayments")
public class MissedRepaymentController {

    private final MissedRepaymentService missedRepaymentService;

    public MissedRepaymentController(MissedRepaymentService missedRepaymentService) {
        this.missedRepaymentService = missedRepaymentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<MissedRepaymentResponse>>> getMissedRepayments(
            @RequestParam(required = false) Integer daysThreshold,
            @RequestParam(required = false) String clientSearch,
            @RequestParam(required = false) Long loanOfficerId,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Missed repayments retrieved successfully",
                missedRepaymentService.getMissedRepayments(daysThreshold, clientSearch, loanOfficerId, branch, sortBy, sortOrder, page, size)
        ));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<MissedRepaymentSummaryResponse>> getMissedRepaymentsSummary(
            @RequestParam(required = false) Integer daysThreshold,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) Long loanOfficerId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Missed repayments summary retrieved successfully",
                missedRepaymentService.getMissedRepaymentsSummary(daysThreshold, branch, loanOfficerId)
        ));
    }
}
