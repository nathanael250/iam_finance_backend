package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanArrearsResponse;

import java.util.List;

public interface LoanArrearsService {

    PageResponse<LoanArrearsResponse> getLoansInArrears(int page, int size);

    List<LoanArrearsResponse> getLoansInArrearsSummary();
}
