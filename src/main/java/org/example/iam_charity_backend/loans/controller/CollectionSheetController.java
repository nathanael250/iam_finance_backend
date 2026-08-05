package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.loans.dto.response.CollectionSheetResponse;
import org.example.iam_charity_backend.loans.dto.response.DailyCollectionSheetRowResponse;
import org.example.iam_charity_backend.loans.dto.response.DailyCollectionSheetTotalsResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSheetRowResponse;
import org.example.iam_charity_backend.loans.dto.response.MissedRepaymentSheetTotalsResponse;
import org.example.iam_charity_backend.loans.dto.response.PastMaturityLoanRowResponse;
import org.example.iam_charity_backend.loans.dto.response.PastMaturityLoanTotalsResponse;
import org.example.iam_charity_backend.loans.service.CollectionSheetService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/collection-sheets")
public class CollectionSheetController {

    private final CollectionSheetService collectionSheetService;

    public CollectionSheetController(CollectionSheetService collectionSheetService) {
        this.collectionSheetService = collectionSheetService;
    }

    @GetMapping("/daily")
    public ResponseEntity<ApiResponse<CollectionSheetResponse<DailyCollectionSheetRowResponse, DailyCollectionSheetTotalsResponse>>> getDailyCollectionSheet(
            @RequestParam Long branchId,
            @RequestParam(required = false) Long loanProductId,
            @RequestParam(required = false) Long loanOfficerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Daily collection sheet retrieved successfully",
                collectionSheetService.getDailyCollectionSheet(branchId, loanProductId, loanOfficerId, fromDate, toDate)
        ));
    }

    @GetMapping("/missed")
    public ResponseEntity<ApiResponse<CollectionSheetResponse<MissedRepaymentSheetRowResponse, MissedRepaymentSheetTotalsResponse>>> getMissedRepaymentSheet(
            @RequestParam Long branchId,
            @RequestParam(required = false) Long loanProductId,
            @RequestParam(required = false) Long loanOfficerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate missedUntilDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Missed repayment sheet retrieved successfully",
                collectionSheetService.getMissedRepaymentSheet(branchId, loanProductId, loanOfficerId, missedUntilDate)
        ));
    }

    @GetMapping("/maturity")
    public ResponseEntity<ApiResponse<CollectionSheetResponse<PastMaturityLoanRowResponse, PastMaturityLoanTotalsResponse>>> getPastMaturityLoans(
            @RequestParam Long branchId,
            @RequestParam(required = false) Long loanProductId,
            @RequestParam(required = false) Long loanOfficerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate maturityDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Past maturity date loans retrieved successfully",
                collectionSheetService.getPastMaturityLoans(branchId, loanProductId, loanOfficerId, maturityDate)
        ));
    }
}
