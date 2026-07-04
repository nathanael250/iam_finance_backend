package org.example.iam_charity_backend.loan_products.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_products.dto.request.CreateLoanProductRequest;
import org.example.iam_charity_backend.loan_products.dto.request.UpdateLoanProductRequest;
import org.example.iam_charity_backend.loan_products.dto.response.LoanProductResponse;
import org.example.iam_charity_backend.loan_products.service.LoanProductService;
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

@RestController
@RequestMapping("/api/loan-products")
public class LoanProductController {

    private final LoanProductService loanProductService;

    public LoanProductController(LoanProductService loanProductService) {
        this.loanProductService = loanProductService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LoanProductResponse>> createLoanProduct(
            @RequestBody CreateLoanProductRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Loan product created successfully",
                        loanProductService.createLoanProduct(request)
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LoanProductResponse>>> getAllLoanProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan products retrieved successfully",
                loanProductService.getAllLoanProducts(page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanProductResponse>> getLoanProductById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan product retrieved successfully",
                loanProductService.getLoanProductById(id)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanProductResponse>> updateLoanProduct(
            @PathVariable Long id,
            @RequestBody UpdateLoanProductRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan product updated successfully",
                loanProductService.updateLoanProduct(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLoanProduct(@PathVariable Long id) {
        loanProductService.deleteLoanProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Loan product deleted successfully", null));
    }
}
