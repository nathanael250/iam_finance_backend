package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanGuarantorRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateLoanGuarantorRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanGuarantorResponse;

import java.util.List;

public interface LoanGuarantorService {

    LoanGuarantorResponse createGuarantor(CreateLoanGuarantorRequest request);

    List<LoanGuarantorResponse> getGuarantorsByLoanId(Long loanId);

    List<LoanGuarantorResponse> getAllGuarantors();

    LoanGuarantorResponse getGuarantorById(Long id);

    LoanGuarantorResponse updateGuarantor(Long id, UpdateLoanGuarantorRequest request);

    void deleteGuarantor(Long id);
}
