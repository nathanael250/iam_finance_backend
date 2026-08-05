package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanRequest;
import org.example.iam_charity_backend.loans.dto.request.LoanStatusActionRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateLoanRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanApprovalHistoryResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanDisbursementResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentScheduleResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanTermsResponse;
import org.example.iam_charity_backend.loans.dto.response.NextLoanNumberResponse;
import org.example.iam_charity_backend.loans.service.LoanDisbursementService;
import org.example.iam_charity_backend.loans.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final LoanDisbursementService loanDisbursementService;

    public LoanController(LoanService loanService, LoanDisbursementService loanDisbursementService) {
        this.loanService = loanService;
        this.loanDisbursementService = loanDisbursementService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LoanResponse>> createLoan(@RequestBody CreateLoanRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Loan application created successfully", loanService.createLoan(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LoanResponse>>> getAllLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loans retrieved successfully",
                loanService.getAllLoans(page, size)
        ));
    }

    @GetMapping("/next-loan-number")
    public ResponseEntity<ApiResponse<NextLoanNumberResponse>> getNextLoanNumber(
            @RequestParam(required = false) Long borrowerId,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long loanOfficerId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Next loan number retrieved successfully",
                loanService.getNextLoanNumber(borrowerId, branchId, loanOfficerId)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanResponse>> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan retrieved successfully",
                loanService.getLoanById(id)
        ));
    }

    @GetMapping("/{id}/terms")
    public ResponseEntity<ApiResponse<LoanTermsResponse>> getLoanTerms(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan terms retrieved successfully",
                loanService.getLoanTerms(id)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanResponse>> updateLoan(
            @PathVariable Long id,
            @RequestBody UpdateLoanRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan updated successfully",
                loanService.updateLoan(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLoan(@PathVariable Long id) {
        loanService.deleteLoan(id);
        return ResponseEntity.ok(ApiResponse.success("Loan deleted successfully", null));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<LoanResponse>> submitLoanForReview(
            @PathVariable Long id,
            @RequestBody LoanStatusActionRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan submitted for review successfully",
                loanService.submitLoanForReview(id, request)
        ));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<LoanResponse>> approveLoan(
            @PathVariable Long id,
            @RequestBody LoanStatusActionRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan approved successfully",
                loanService.approveLoan(id, request)
        ));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<LoanResponse>> rejectLoan(
            @PathVariable Long id,
            @RequestBody LoanStatusActionRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan rejected successfully",
                loanService.rejectLoan(id, request)
        ));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<ApiResponse<LoanResponse>> returnLoanForCorrection(
            @PathVariable Long id,
            @RequestBody LoanStatusActionRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan returned for correction successfully",
                loanService.returnLoanForCorrection(id, request)
        ));
    }

    @GetMapping({
            "/{id}/repayments",
            "/{id}/schedule",
            "/{id}/repayment-schedule",
            "/{id}/repayment-schedules"
    })
    public ResponseEntity<ApiResponse<List<LoanRepaymentScheduleResponse>>> getRepaymentSchedules(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan repayment schedules retrieved successfully",
                loanService.getRepaymentSchedules(id)
        ));
    }

    @GetMapping("/{id}/approval-history")
    public ResponseEntity<ApiResponse<PageResponse<LoanApprovalHistoryResponse>>> getApprovalHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan approval history retrieved successfully",
                loanService.getApprovalHistory(id, page, size)
        ));
    }

    @GetMapping("/{id}/disbursements")
    public ResponseEntity<ApiResponse<List<LoanDisbursementResponse>>> getDisbursements(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan disbursements retrieved successfully",
                loanDisbursementService.getDisbursementsByLoanId(id)
        ));
    }
}
