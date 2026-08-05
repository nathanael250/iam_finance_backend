package org.example.iam_charity_backend.loan_officers.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_officers.dto.request.CreateLoanOfficerRequest;
import org.example.iam_charity_backend.loan_officers.dto.request.UpdateLoanOfficerRequest;
import org.example.iam_charity_backend.loan_officers.dto.response.LoanOfficerResponse;

public interface LoanOfficerService {

    LoanOfficerResponse createLoanOfficer(CreateLoanOfficerRequest request);

    PageResponse<LoanOfficerResponse> getAllLoanOfficers(int page, int size);

    LoanOfficerResponse getLoanOfficerById(Long id);

    LoanOfficerResponse updateLoanOfficer(Long id, UpdateLoanOfficerRequest request);

    void deleteLoanOfficer(Long id);
}
