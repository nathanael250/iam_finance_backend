package org.example.iam_charity_backend.borrower_documents.service;

import org.example.iam_charity_backend.borrower_documents.dto.request.CreateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.dto.request.UpdateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.dto.response.BorrowerDocumentResponse;
import org.example.iam_charity_backend.common.response.PageResponse;

public interface BorrowerDocumentService {

    BorrowerDocumentResponse createBorrowerDocument(CreateBorrowerDocumentRequest request);

    PageResponse<BorrowerDocumentResponse> getAllBorrowerDocuments(int page, int size);

    BorrowerDocumentResponse getBorrowerDocumentById(Long id);

    BorrowerDocumentResponse updateBorrowerDocument(Long id, UpdateBorrowerDocumentRequest request);

    void deleteBorrowerDocument(Long id);
}
