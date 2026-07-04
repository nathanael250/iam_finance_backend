package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanArrearsResponse;
import org.example.iam_charity_backend.loans.service.LoanArrearsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans/arrears")
public class LoanArrearsController {

    private final LoanArrearsService loanArrearsService;

    public LoanArrearsController(LoanArrearsService loanArrearsService) {
        this.loanArrearsService = loanArrearsService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LoanArrearsResponse>>> getLoansInArrears(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loans in arrears retrieved successfully",
                loanArrearsService.getLoansInArrears(page, size)
        ));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<List<LoanArrearsResponse>>> getLoansInArrearsSummary() {
        return ResponseEntity.ok(ApiResponse.success(
                "Loans in arrears summary retrieved successfully",
                loanArrearsService.getLoansInArrearsSummary()
        ));
    }
}
