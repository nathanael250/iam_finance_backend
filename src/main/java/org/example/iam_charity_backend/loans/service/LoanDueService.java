package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanDueResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanDuesSummaryResponse;

import java.util.List;

public interface LoanDueService {

    PageResponse<LoanDueResponse> getOverdueLoans(int page, int size);

    PageResponse<LoanDueResponse> getUpcomingDueLoans(int days, int page, int size);

    PageResponse<LoanDueResponse> getNoRepaymentLoans(int page, int size);

    PageResponse<LoanDueResponse> getPastMaturityDateLoans(int page, int size);

    PageResponse<LoanDueResponse> getPrincipalOutstandingLoans(int page, int size);

    PageResponse<LoanDueResponse> getLoansLateByMonths(int months, int page, int size);

    List<LoanDueResponse> getOverdueLoansSummary();

    List<LoanDueResponse> getUpcomingDueLoansSummary(int days);

    List<LoanDueResponse> getNoRepaymentLoansSummary();

    List<LoanDueResponse> getPastMaturityDateLoansSummary();

    List<LoanDueResponse> getPrincipalOutstandingLoansSummary();

    List<LoanDueResponse> getLoansLateByMonthsSummary(int months);

    LoanDuesSummaryResponse getDuesSummary();
}
