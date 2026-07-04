package org.example.iam_charity_backend.borrower_documents.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument.BorrowerDocumentStatus;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateBorrowerDocumentRequest {

    private Long borrowerId;
    private Long documentTypeId;
    private String documentName;
    private String filePath;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private Long uploadedById;
    private BorrowerDocumentStatus status;
}
