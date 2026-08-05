package org.example.iam_charity_backend.loan_officers.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_officers.dto.request.CreateLoanOfficerRequest;
import org.example.iam_charity_backend.loan_officers.dto.request.UpdateLoanOfficerRequest;
import org.example.iam_charity_backend.loan_officers.dto.response.LoanOfficerResponse;
import org.example.iam_charity_backend.loan_officers.service.LoanOfficerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
@RequestMapping("/api/loan-officers")
public class LoanOfficerController {

    private final LoanOfficerService loanOfficerService;

    public LoanOfficerController(LoanOfficerService loanOfficerService) {
        this.loanOfficerService = loanOfficerService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<LoanOfficerResponse>> createLoanOfficer(
            @RequestBody CreateLoanOfficerRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Loan officer created successfully", loanOfficerService.createLoanOfficer(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LoanOfficerResponse>>> getAllLoanOfficers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan officers retrieved successfully",
                loanOfficerService.getAllLoanOfficers(page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanOfficerResponse>> getLoanOfficerById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan officer retrieved successfully",
                loanOfficerService.getLoanOfficerById(id)
        ));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<LoanOfficerResponse>> updateLoanOfficer(
            @PathVariable Long id,
            @RequestBody UpdateLoanOfficerRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan officer updated successfully",
                loanOfficerService.updateLoanOfficer(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLoanOfficer(@PathVariable Long id) {
        loanOfficerService.deleteLoanOfficer(id);
        return ResponseEntity.ok(ApiResponse.success("Loan officer deleted successfully", null));
    }
}
