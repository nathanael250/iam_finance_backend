# Document Types

Source status: Implemented in the Spring Boot backend.

Primary source files: `document_types/**`, `borrower_documents/**`, `api-doc.md`.

## 1. Overview

Document Types define reusable categories for borrower documents and related document upload workflows.

## 2. Business Concepts

Document type: Classification such as National ID.

Document status: Active/inactive availability.

## 3. Database Mapping

Table: `document_types`.

Referenced by `borrower_documents.document_type_id`.

## 4. Entity Fields

Fields include `name`, `description`, `status`, `createdAt`, `updatedAt`.

## 5. Business Workflow

Create document type -> use during borrower document upload -> maintain active/inactive status.

## 6. Business Rules

- Document type name is expected to be unique.
- Borrower document upload requires document type ID.
- Inactive document types should not be selected by frontend if active filtering is used.

## 7. Validation Rules

Validate name and status according to service implementation.

## 8. Permissions

- `borrowers.document_types.view`
- `borrowers.document_types.create`
- `borrowers.document_types.update`
- `borrowers.document_types.delete`

## 9. Accounting Impact

No direct accounting impact.

## 10. API Documentation

```http
POST /api/document-types
GET /api/document-types?page=0&size=10
GET /api/document-types/{id}
PUT /api/document-types/{id}
DELETE /api/document-types/{id}
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

Create/list/get/update/delete document types; use list before borrower document upload.

## 12. Navigation

- `/dashboard/document-types`

## 13. Example User Questions

Create National ID document type. Which document types exist? Why is document type required?

## 14. AI Reasoning Guide

When upload fails for missing type ID, guide user to choose or create a document type.

## 15. Related Modules

Borrower Documents, Borrowers, Collateral Documents.

## 16. Keywords

document type, National ID, KYC type, file category, borrower document type.

## 17. FAQs

Q: Does document type upload files?

A: No. It only defines classifications.

## 18. Common Errors

Duplicate name, missing name, document type not found.

## 19. Developer Notes

Used by borrower document service.

## 20. Future Improvements

Future Feature: Required document checklist per loan product.
