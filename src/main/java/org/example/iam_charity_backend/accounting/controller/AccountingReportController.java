package org.example.iam_charity_backend.accounting.controller;

import org.example.iam_charity_backend.accounting.dto.response.BalanceSheetReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowMonthlyReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralJournalLineResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerSummaryResponse;
import org.example.iam_charity_backend.accounting.dto.response.ProfitLossReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.TrialBalanceReportResponse;
import org.example.iam_charity_backend.accounting.service.AccountingReportService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/accounting/reports")
public class AccountingReportController {
    private final AccountingReportService accountingReportService;

    public AccountingReportController(AccountingReportService accountingReportService) {
        this.accountingReportService = accountingReportService;
    }

    @GetMapping("/profit-loss")
    public ResponseEntity<ApiResponse<ProfitLossReportResponse>> getProfitLossReport(
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Profit and loss report retrieved successfully",
                accountingReportService.getProfitLossReport(fromDate, toDate)
        ));
    }

    @GetMapping("/trial-balance")
    public ResponseEntity<ApiResponse<TrialBalanceReportResponse>> getTrialBalanceReport(
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Trial balance report retrieved successfully",
                accountingReportService.getTrialBalanceReport(fromDate, toDate)
        ));
    }

    @GetMapping("/general-ledger")
    public ResponseEntity<ApiResponse<GeneralLedgerReportResponse>> getGeneralLedgerReport(
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) String accountGroup,
            @RequestParam(required = false) Long accountTypeId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "General ledger report retrieved successfully",
                accountingReportService.getGeneralLedgerReport(fromDate, toDate, accountId, accountGroup, accountTypeId)
        ));
    }

    @GetMapping("/general-journal")
    public ResponseEntity<ApiResponse<PageResponse<GeneralJournalLineResponse>>> getGeneralJournal(
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) String reference,
            @RequestParam(defaultValue = "journalDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "General journal retrieved successfully",
                accountingReportService.getGeneralJournal(fromDate, toDate, accountId, reference, sortBy, sortDirection, page, size)
        ));
    }

    @GetMapping("/general-ledger/accounts")
    public ResponseEntity<ApiResponse<GeneralLedgerSummaryResponse>> getGeneralLedgerSummary(
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate,
            @RequestParam(required = false) String accountGroup,
            @RequestParam(required = false) Long accountTypeId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "General ledger account summary retrieved successfully",
                accountingReportService.getGeneralLedgerSummary(fromDate, toDate, accountGroup, accountTypeId)
        ));
    }

    @GetMapping("/general-ledger/accounts/{accountId}")
    public ResponseEntity<ApiResponse<GeneralLedgerReportResponse>> getGeneralLedgerAccountDetail(
            @org.springframework.web.bind.annotation.PathVariable Long accountId,
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "General ledger account detail retrieved successfully",
                accountingReportService.getGeneralLedgerReport(fromDate, toDate, accountId, null, null)
        ));
    }

    @GetMapping("/balance-sheet")
    public ResponseEntity<ApiResponse<BalanceSheetReportResponse>> getBalanceSheetReport(
            @RequestParam LocalDate asOfDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Balance sheet report retrieved successfully",
                accountingReportService.getBalanceSheetReport(asOfDate)
        ));
    }

    @GetMapping("/cash-flow")
    public ResponseEntity<ApiResponse<CashFlowReportResponse>> getCashFlowReport(
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Cash flow report retrieved successfully",
                accountingReportService.getCashFlowReport(fromDate, toDate)
        ));
    }

    @GetMapping("/cash-flow-monthly")
    public ResponseEntity<ApiResponse<CashFlowMonthlyReportResponse>> getCashFlowMonthlyReport(
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Monthly cash flow report retrieved successfully",
                accountingReportService.getCashFlowMonthlyReport(fromDate, toDate)
        ));
    }
}
