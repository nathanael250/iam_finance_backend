package org.example.iam_charity_backend.borrower_documents.mapper;

import org.example.iam_charity_backend.borrower_documents.dto.response.BorrowerDocumentResponse;
import org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument;
import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.springframework.stereotype.Component;

@Component
public class BorrowerDocumentMapper {

    public BorrowerDocumentResponse toResponse(BorrowerDocument document) {
        Borrower borrower = document.getBorrower();
        BorrowerDocumentResponse response = new BorrowerDocumentResponse();
        response.setId(document.getId());
        response.setBorrowerId(borrower.getId());
        response.setBorrowerName(borrower.getFirstName() + " " + borrower.getLastName());
        response.setDocumentTypeId(document.getDocumentType().getId());
        response.setDocumentTypeName(document.getDocumentType().getName());
        response.setDocumentName(document.getDocumentName());
        response.setFilePath(document.getFilePath());
        response.setIssueDate(document.getIssueDate());
        response.setExpiryDate(document.getExpiryDate());
        if (document.getUploadedBy() != null) {
            response.setUploadedById(document.getUploadedBy().getId());
            response.setUploadedByName(document.getUploadedBy().getName());
        }
        response.setStatus(document.getStatus());
        response.setCreatedAt(document.getCreatedAt());
        response.setUpdatedAt(document.getUpdatedAt());
        return response;
    }
}
