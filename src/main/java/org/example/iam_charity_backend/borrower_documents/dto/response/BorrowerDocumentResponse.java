package org.example.iam_charity_backend.borrower_documents.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument.BorrowerDocumentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class BorrowerDocumentResponse {

    private Long id;
    private Long borrowerId;
    private String borrowerName;
    private Long documentTypeId;
    private String documentTypeName;
    private String documentName;
    private String filePath;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private Long uploadedById;
    private String uploadedByName;
    private BorrowerDocumentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
