package org.example.iam_charity_backend.chart_of_accounts.controller;

import org.example.iam_charity_backend.chart_of_accounts.dto.request.CreateChartOfAccountRequest;
import org.example.iam_charity_backend.chart_of_accounts.dto.request.UpdateChartOfAccountRequest;
import org.example.iam_charity_backend.chart_of_accounts.dto.response.ChartOfAccountResponse;
import org.example.iam_charity_backend.chart_of_accounts.service.ChartOfAccountService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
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
@RequestMapping("/api/chart-of-accounts")
public class ChartOfAccountController {

    private final ChartOfAccountService chartOfAccountService;

    public ChartOfAccountController(ChartOfAccountService chartOfAccountService) {
        this.chartOfAccountService = chartOfAccountService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChartOfAccountResponse>> createChartOfAccount(
            @RequestBody CreateChartOfAccountRequest request
    ) {
        ChartOfAccountResponse response = chartOfAccountService.createChartOfAccount(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Chart of account created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ChartOfAccountResponse>>> getAllChartOfAccounts(
            @RequestParam(required = false) String companyName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Chart of accounts retrieved successfully",
                chartOfAccountService.getAllChartOfAccounts(companyName, page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ChartOfAccountResponse>> getChartOfAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Chart of account retrieved successfully",
                chartOfAccountService.getChartOfAccountById(id)
        ));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<ChartOfAccountResponse>> getChartOfAccountByCode(
            @PathVariable String code,
            @RequestParam(required = false) String companyName
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Chart of account retrieved successfully",
                chartOfAccountService.getChartOfAccountByCode(companyName, code)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ChartOfAccountResponse>> updateChartOfAccount(
            @PathVariable Long id,
            @RequestBody UpdateChartOfAccountRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Chart of account updated successfully",
                chartOfAccountService.updateChartOfAccount(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteChartOfAccount(@PathVariable Long id) {
        chartOfAccountService.deleteChartOfAccount(id);
        return ResponseEntity.ok(ApiResponse.success("Chart of account deleted successfully", null));
    }
}
