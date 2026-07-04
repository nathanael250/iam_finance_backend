package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanRepaymentRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentResponse;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface LoanRepaymentService {

    LoanRepaymentResponse createRepayment(CreateLoanRepaymentRequest request);

    PageResponse<LoanRepaymentResponse> getRepaymentsByLoanId(Long loanId, int page, int size);

    PageResponse<LoanRepaymentResponse> getRepaymentsWithFilters(
            Long loanId, Long clientId, String paymentMethod,
            LocalDate startDate, LocalDate endDate, String search,
            int page, int size
    );

    LoanRepaymentResponse getRepaymentById(Long id);

    void deleteRepayment(Long id);
}
