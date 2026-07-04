package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanDisbursementRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanDisbursementResponse;
import org.example.iam_charity_backend.loans.service.LoanDisbursementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/disbursements")
public class LoanDisbursementController {

    private final LoanDisbursementService loanDisbursementService;

    public LoanDisbursementController(LoanDisbursementService loanDisbursementService) {
        this.loanDisbursementService = loanDisbursementService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LoanDisbursementResponse>> createDisbursement(
            @RequestBody CreateLoanDisbursementRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Loan disbursed successfully", loanDisbursementService.createDisbursement(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LoanDisbursementResponse>>> getDisbursementsByLoanId(
            @RequestParam Long loanId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Disbursements retrieved successfully",
                loanDisbursementService.getDisbursementsByLoanId(loanId)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanDisbursementResponse>> getDisbursementById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Disbursement retrieved successfully",
                loanDisbursementService.getDisbursementById(id)
        ));
    }
}
