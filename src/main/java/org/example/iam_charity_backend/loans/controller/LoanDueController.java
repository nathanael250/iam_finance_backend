package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanDueResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanDuesSummaryResponse;
import org.example.iam_charity_backend.loans.service.LoanDueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans/dues")
public class LoanDueController {

    private final LoanDueService loanDueService;

    public LoanDueController(LoanDueService loanDueService) {
        this.loanDueService = loanDueService;
    }

    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<PageResponse<LoanDueResponse>>> getOverdueLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Overdue loans retrieved successfully", loanDueService.getOverdueLoans(page, size)));
    }

    @GetMapping("/overdue/summary")
    public ResponseEntity<ApiResponse<List<LoanDueResponse>>> getOverdueLoansSummary() {
        return ResponseEntity.ok(ApiResponse.success("Overdue loans summary retrieved successfully", loanDueService.getOverdueLoansSummary()));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<PageResponse<LoanDueResponse>>> getUpcomingDueLoans(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Upcoming due loans retrieved successfully", loanDueService.getUpcomingDueLoans(days, page, size)));
    }

    @GetMapping("/upcoming/summary")
    public ResponseEntity<ApiResponse<List<LoanDueResponse>>> getUpcomingDueLoansSummary(
            @RequestParam(defaultValue = "30") int days
    ) {
        return ResponseEntity.ok(ApiResponse.success("Upcoming due loans summary retrieved successfully", loanDueService.getUpcomingDueLoansSummary(days)));
    }

    @GetMapping("/no-repayment")
    public ResponseEntity<ApiResponse<PageResponse<LoanDueResponse>>> getNoRepaymentLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Loans with no repayments retrieved successfully", loanDueService.getNoRepaymentLoans(page, size)));
    }

    @GetMapping("/no-repayment/summary")
    public ResponseEntity<ApiResponse<List<LoanDueResponse>>> getNoRepaymentLoansSummary() {
        return ResponseEntity.ok(ApiResponse.success("Loans with no repayments summary retrieved successfully", loanDueService.getNoRepaymentLoansSummary()));
    }

    @GetMapping("/past-maturity")
    public ResponseEntity<ApiResponse<PageResponse<LoanDueResponse>>> getPastMaturityDateLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Past maturity date loans retrieved successfully", loanDueService.getPastMaturityDateLoans(page, size)));
    }

    @GetMapping("/past-maturity/summary")
    public ResponseEntity<ApiResponse<List<LoanDueResponse>>> getPastMaturityDateLoansSummary() {
        return ResponseEntity.ok(ApiResponse.success("Past maturity date loans summary retrieved successfully", loanDueService.getPastMaturityDateLoansSummary()));
    }

    @GetMapping("/principal-outstanding")
    public ResponseEntity<ApiResponse<PageResponse<LoanDueResponse>>> getPrincipalOutstandingLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Principal outstanding loans retrieved successfully", loanDueService.getPrincipalOutstandingLoans(page, size)));
    }

    @GetMapping("/principal-outstanding/summary")
    public ResponseEntity<ApiResponse<List<LoanDueResponse>>> getPrincipalOutstandingLoansSummary() {
        return ResponseEntity.ok(ApiResponse.success("Principal outstanding loans summary retrieved successfully", loanDueService.getPrincipalOutstandingLoansSummary()));
    }

    @GetMapping("/late")
    public ResponseEntity<ApiResponse<PageResponse<LoanDueResponse>>> getLoansLateByMonths(
            @RequestParam int months,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Loans late by " + months + " month(s) retrieved successfully", loanDueService.getLoansLateByMonths(months, page, size)));
    }

    @GetMapping("/late/summary")
    public ResponseEntity<ApiResponse<List<LoanDueResponse>>> getLoansLateByMonthsSummary(
            @RequestParam int months
    ) {
        return ResponseEntity.ok(ApiResponse.success("Loans late by " + months + " month(s) summary retrieved successfully", loanDueService.getLoansLateByMonthsSummary(months)));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<LoanDuesSummaryResponse>> getDuesSummary() {
        return ResponseEntity.ok(ApiResponse.success("Dues summary retrieved successfully", loanDueService.getDuesSummary()));
    }
}
