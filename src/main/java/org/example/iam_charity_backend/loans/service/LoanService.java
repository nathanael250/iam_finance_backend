package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanRequest;
import org.example.iam_charity_backend.loans.dto.request.LoanStatusActionRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateLoanRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanApprovalHistoryResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentScheduleResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanTermsResponse;
import org.example.iam_charity_backend.loans.dto.response.NextLoanNumberResponse;

import java.util.List;

public interface LoanService {

    LoanResponse createLoan(CreateLoanRequest request);

    NextLoanNumberResponse getNextLoanNumber(Long borrowerId, Long branchId, Long loanOfficerId);

    PageResponse<LoanResponse> getAllLoans(int page, int size);

    LoanResponse getLoanById(Long id);

    LoanTermsResponse getLoanTerms(Long id);

    LoanResponse updateLoan(Long id, UpdateLoanRequest request);

    void deleteLoan(Long id);

    LoanResponse submitLoanForReview(Long id, LoanStatusActionRequest request);

    LoanResponse approveLoan(Long id, LoanStatusActionRequest request);

    LoanResponse returnLoanForCorrection(Long id, LoanStatusActionRequest request);

    LoanResponse rejectLoan(Long id, LoanStatusActionRequest request);

    List<LoanRepaymentScheduleResponse> getRepaymentSchedules(Long loanId);

    PageResponse<LoanApprovalHistoryResponse> getApprovalHistory(Long loanId, int page, int size);
}
