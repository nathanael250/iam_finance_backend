package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.loans.dto.request.EffectiveRatesRequest;
import org.example.iam_charity_backend.loans.dto.request.LoanCalculatorRequest;
import org.example.iam_charity_backend.loans.dto.request.PaymentScheduleRequest;
import org.example.iam_charity_backend.loans.dto.request.QuickCalculateRequest;
import org.example.iam_charity_backend.loans.dto.request.ScenarioCompareRequest;
import org.example.iam_charity_backend.loans.dto.response.CalculationPreset;
import org.example.iam_charity_backend.loans.dto.response.EffectiveRatesResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanCalculatorResponse;
import org.example.iam_charity_backend.loans.dto.response.PaymentScheduleResponse;
import org.example.iam_charity_backend.loans.dto.response.ScenarioCompareResponse;
import org.example.iam_charity_backend.loans.service.LoanCalculatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans/calculator")
public class LoanCalculatorController {

    private final LoanCalculatorService loanCalculatorService;

    public LoanCalculatorController(LoanCalculatorService loanCalculatorService) {
        this.loanCalculatorService = loanCalculatorService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LoanCalculatorResponse>> calculate(@RequestBody LoanCalculatorRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Loan calculation completed successfully", loanCalculatorService.calculate(request)));
    }

    @PostMapping("/quick-calculate")
    public ResponseEntity<ApiResponse<LoanCalculatorResponse>> quickCalculate(@RequestBody QuickCalculateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Quick calculation completed", loanCalculatorService.quickCalculate(request)));
    }

    @PostMapping("/compare-scenarios")
    public ResponseEntity<ApiResponse<ScenarioCompareResponse>> compareScenarios(@RequestBody ScenarioCompareRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Scenario comparison completed", loanCalculatorService.compareScenarios(request)));
    }

    @GetMapping("/presets")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCalculationPresets() {
        List<CalculationPreset> presets = loanCalculatorService.getCalculationPresets();
        return ResponseEntity.ok(ApiResponse.success("Presets retrieved successfully", Map.of(
                "presets", presets,
                "total_presets", presets.size()
        )));
    }

    @PostMapping("/payment-schedule")
    public ResponseEntity<ApiResponse<PaymentScheduleResponse>> getPaymentSchedule(@RequestBody PaymentScheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Payment schedule generated successfully", loanCalculatorService.generatePaymentSchedule(request)));
    }

    @PostMapping("/effective-rates")
    public ResponseEntity<ApiResponse<EffectiveRatesResponse>> calculateEffectiveRates(@RequestBody EffectiveRatesRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Effective rates calculated successfully", loanCalculatorService.calculateEffectiveRates(request)));
    }

    @GetMapping("/interest-methods")
    public ResponseEntity<ApiResponse<List<String>>> getInterestMethods() {
        return ResponseEntity.ok(ApiResponse.success("Interest calculation methods retrieved successfully", List.of(
                "flat",
                "reducing_balance",
                "simple",
                "compound"
        )));
    }

    @GetMapping("/repayment-frequencies")
    public ResponseEntity<ApiResponse<List<String>>> getRepaymentFrequencies() {
        return ResponseEntity.ok(ApiResponse.success("Repayment frequencies retrieved successfully", List.of(
                "daily",
                "weekly",
                "bi_weekly",
                "monthly",
                "quarterly",
                "semi_annually",
                "annually",
                "bullet"
        )));
    }

    @GetMapping("/test")
    public ResponseEntity<ApiResponse<Map<String, Object>>> test() {
        return ResponseEntity.ok(ApiResponse.success("Loan Calculator routes working", Map.of(
                "timestamp", Instant.now().toString(),
                "available_endpoints", List.of(
                        "POST /api/loans/calculator - Calculate loan with full parameters",
                        "POST /api/loans/calculator/quick-calculate - Quick calculation with presets",
                        "POST /api/loans/calculator/compare-scenarios - Compare multiple loan scenarios",
                        "GET /api/loans/calculator/presets - Get calculation presets/templates",
                        "GET /api/loans/calculator/interest-methods - Get available interest methods",
                        "GET /api/loans/calculator/repayment-frequencies - Get available repayment frequencies",
                        "POST /api/loans/calculator/payment-schedule - Generate payment schedule only",
                        "POST /api/loans/calculator/effective-rates - Calculate effective interest rates"
                )
        )));
    }
}
