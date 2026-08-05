package org.example.iam_charity_backend.loans.penalty.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.loans.penalty.dto.request.PenaltySettingsRequest;
import org.example.iam_charity_backend.loans.penalty.dto.response.LoanPenaltySummaryResponse;
import org.example.iam_charity_backend.loans.penalty.dto.response.PenaltySettingsResponse;
import org.example.iam_charity_backend.loans.penalty.service.LoanPenaltySettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LoanPenaltySettingsController {

    private final LoanPenaltySettingsService penaltySettingsService;

    public LoanPenaltySettingsController(LoanPenaltySettingsService penaltySettingsService) {
        this.penaltySettingsService = penaltySettingsService;
    }

    @GetMapping("/loan-products/{loanProductId}/penalty-settings")
    public ResponseEntity<ApiResponse<PenaltySettingsResponse>> getProductPenaltySettings(@PathVariable Long loanProductId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan product penalty settings retrieved successfully",
                penaltySettingsService.getProductPenaltySettings(loanProductId)
        ));
    }

    @GetMapping("/loan-products/{loanProductId}/penalty-rules")
    public ResponseEntity<ApiResponse<List<PenaltySettingsResponse>>> getProductPenaltyRules(@PathVariable Long loanProductId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan product penalty rules retrieved successfully",
                penaltySettingsService.getProductPenaltyRules(loanProductId)
        ));
    }

    @PostMapping("/loan-products/{loanProductId}/penalty-rules")
    public ResponseEntity<ApiResponse<PenaltySettingsResponse>> createProductPenaltyRule(
            @PathVariable Long loanProductId,
            @RequestBody PenaltySettingsRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan product penalty rule created successfully",
                penaltySettingsService.saveProductPenaltySettings(loanProductId, request)
        ));
    }

    @PutMapping("/loan-products/{loanProductId}/penalty-settings")
    public ResponseEntity<ApiResponse<PenaltySettingsResponse>> saveProductPenaltySettings(
            @PathVariable Long loanProductId,
            @RequestBody PenaltySettingsRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan product penalty settings saved successfully",
                penaltySettingsService.saveProductPenaltySettings(loanProductId, request)
        ));
    }

    @GetMapping("/loans/{loanId}/penalty-settings")
    public ResponseEntity<ApiResponse<LoanPenaltySummaryResponse>> getLoanPenaltySummary(@PathVariable Long loanId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan penalty settings retrieved successfully",
                penaltySettingsService.getLoanPenaltySummary(loanId)
        ));
    }

    @PutMapping("/loans/{loanId}/penalty-override")
    public ResponseEntity<ApiResponse<PenaltySettingsResponse>> saveLoanPenaltyOverride(
            @PathVariable Long loanId,
            @RequestBody PenaltySettingsRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan penalty override saved successfully",
                penaltySettingsService.saveLoanPenaltyOverride(loanId, request)
        ));
    }

    @DeleteMapping("/loans/{loanId}/penalty-override")
    public ResponseEntity<ApiResponse<Void>> deleteLoanPenaltyOverride(@PathVariable Long loanId) {
        penaltySettingsService.deleteLoanPenaltyOverride(loanId);
        return ResponseEntity.ok(ApiResponse.success("Loan penalty override removed successfully", null));
    }
}
