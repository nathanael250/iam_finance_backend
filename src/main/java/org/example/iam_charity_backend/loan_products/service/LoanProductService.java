package org.example.iam_charity_backend.loan_products.service;

import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_products.dto.request.CreateLoanProductRequest;
import org.example.iam_charity_backend.loan_products.dto.request.UpdateLoanProductRequest;
import org.example.iam_charity_backend.loan_products.dto.response.LoanProductResponse;

public interface LoanProductService {

    LoanProductResponse createLoanProduct(CreateLoanProductRequest request);

    PageResponse<LoanProductResponse> getAllLoanProducts(int page, int size);

    LoanProductResponse getLoanProductById(Long id);

    LoanProductResponse updateLoanProduct(Long id, UpdateLoanProductRequest request);

    void deleteLoanProduct(Long id);
}
