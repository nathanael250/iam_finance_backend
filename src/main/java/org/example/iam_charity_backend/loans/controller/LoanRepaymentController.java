package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanRepaymentRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentResponse;
import org.example.iam_charity_backend.loans.service.LoanRepaymentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/repayments")
public class LoanRepaymentController {

    private final LoanRepaymentService loanRepaymentService;

    public LoanRepaymentController(LoanRepaymentService loanRepaymentService) {
        this.loanRepaymentService = loanRepaymentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LoanRepaymentResponse>> createRepayment(
            @RequestBody CreateLoanRepaymentRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Repayment recorded successfully", loanRepaymentService.createRepayment(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LoanRepaymentResponse>>> getRepayments(
            @RequestParam(required = false) Long loanId,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Repayments retrieved successfully",
                loanRepaymentService.getRepaymentsWithFilters(loanId, clientId, paymentMethod, startDate, endDate, search, page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanRepaymentResponse>> getRepaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Repayment retrieved successfully",
                loanRepaymentService.getRepaymentById(id)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRepayment(@PathVariable Long id) {
        loanRepaymentService.deleteRepayment(id);
        return ResponseEntity.ok(ApiResponse.success("Repayment deleted successfully", null));
    }
}
