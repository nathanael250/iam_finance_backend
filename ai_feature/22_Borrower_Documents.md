# Borrower Documents

Source status: Implemented in the Spring Boot backend.

Primary source files: `borrower_documents/**`, `document_types/**`, `BorrowerController.java`, `api-doc.md`.

## 1. Overview

Borrower Documents manage files and metadata attached to borrowers, such as National ID, registration papers, or other KYC documents.

## 2. Business Concepts

Borrower document: Stored document linked to a borrower.

Document type: Configured type such as National ID.

File path: Stored location returned by file storage service.

## 3. Database Mapping

Tables:

- `borrower_documents`
- `document_types`
- `borrowers`
- `users`

```sql
SELECT bd.id, bd.document_name, bd.file_path, dt.name AS document_type
FROM borrower_documents bd
JOIN document_types dt ON dt.id = bd.document_type_id
WHERE bd.borrower_id = :borrowerId;
```

## 4. Entity Fields

Key fields: `borrowerId`, `documentTypeId`, `documentName`, `filePath`, `issueDate`, `expiryDate`, `uploadedById`, `status`, `createdAt`, `updatedAt`.

## 5. Business Workflow

Upload/register document -> validate borrower and document type -> store or accept file path -> save document metadata -> return response.

## 6. Business Rules

- Borrower is required.
- Document type is required.
- Document name is required.
- File path is required when registering metadata.
- Multipart upload stores file before creating metadata.

## 7. Validation Rules

Common errors: borrower missing/not found, document type missing/not found, document name missing, file missing.

## 8. Permissions

- `borrowers.documents.view`
- `borrowers.documents.create`
- `borrowers.documents.update`
- `borrowers.documents.delete`
- `borrowers.documents.upload`
- `borrowers.documents.download`

## 9. Accounting Impact

No direct accounting impact.

## 10. API Documentation

```http
POST /api/borrower-documents
GET /api/borrower-documents?page=0&size=10
GET /api/borrower-documents/{id}
PUT /api/borrower-documents/{id}
DELETE /api/borrower-documents/{id}
POST /api/borrowers
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

Use `uploadBorrowerDocument()` when user provides a file. Use `registerBorrowerDocument()` when user already has a stored file path.

## 12. Navigation

- `/dashboard/borrower-documents`
- `/dashboard/document-types`
- `/dashboard/borrowers`

## 13. Example User Questions

How do I upload National ID? Why is document type required? Show borrower documents. Delete borrower document. Does document upload create accounting?

## 14. AI Reasoning Guide

When user uploads document during borrower creation, remember borrower is created first, then document metadata is created.

## 15. Related Modules

Borrowers, Document Types, Loan Applications.

## 16. Keywords

borrower document, KYC, national ID, file upload, document type, identity document.

## 17. FAQs

Q: Can documents be uploaded during borrower creation?

A: Yes, multipart borrower creation supports up to three documents.

## 18. Common Errors

Missing document name, missing document type ID, borrower not found, file missing.

## 19. Developer Notes

Document upload uses `FileStorageService`.

## 20. Future Improvements

Future Feature: Document verification workflow.

