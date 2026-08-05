package org.example.iam_charity_backend.accounting.service;

import org.example.iam_charity_backend.accounting.dto.response.BalanceSheetReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowMonthlyReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.CashFlowReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralJournalLineResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.GeneralLedgerSummaryResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.accounting.dto.response.ProfitLossReportResponse;
import org.example.iam_charity_backend.accounting.dto.response.TrialBalanceReportResponse;

import java.time.LocalDate;

public interface AccountingReportService {
    ProfitLossReportResponse getProfitLossReport(LocalDate fromDate, LocalDate toDate);

    TrialBalanceReportResponse getTrialBalanceReport(LocalDate fromDate, LocalDate toDate);

    GeneralLedgerReportResponse getGeneralLedgerReport(LocalDate fromDate, LocalDate toDate, Long accountId, String accountGroup, Long accountTypeId);

    PageResponse<GeneralJournalLineResponse> getGeneralJournal(LocalDate fromDate, LocalDate toDate, Long accountId, String reference, String sortBy, String sortDirection, int page, int size);

    GeneralLedgerSummaryResponse getGeneralLedgerSummary(LocalDate fromDate, LocalDate toDate, String accountGroup, Long accountTypeId);

    BalanceSheetReportResponse getBalanceSheetReport(LocalDate asOfDate);

    CashFlowReportResponse getCashFlowReport(LocalDate fromDate, LocalDate toDate);

    CashFlowMonthlyReportResponse getCashFlowMonthlyReport(LocalDate fromDate, LocalDate toDate);
}
