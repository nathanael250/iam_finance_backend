package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.loans.dto.request.CreateLoanDisbursementRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanDisbursementResponse;

import java.util.List;

public interface LoanDisbursementService {

    LoanDisbursementResponse createDisbursement(CreateLoanDisbursementRequest request);

    LoanDisbursementResponse getDisbursementById(Long id);

    List<LoanDisbursementResponse> getDisbursementsByLoanId(Long loanId);
}
