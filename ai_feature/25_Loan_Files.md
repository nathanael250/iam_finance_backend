# Loan Files

Source status: Implemented in the Spring Boot backend.

Primary source files: `src/main/java/org/example/iam_charity_backend/loans/files/**`, `api-doc.md`.

## 1. Overview

Loan Files provide a folder/file workspace for documents attached to a specific loan.

## 2. Business Concepts

Folder tree: Hierarchical organization of loan files.

Root folder: Top-level loan folder.

Soft delete: File delete marks file deleted rather than physically removing it where implemented.

Audit log: Records file/folder actions.

## 3. Database Mapping

Tables:

- `loan_file_folders`
- `loan_files`
- `loan_file_audit_logs`
- `loans`

Folder self-reference:

```sql
SELECT id, parent_folder_id, name
FROM loan_file_folders
WHERE loan_id = :loanId;
```

## 4. Entity Fields

Key fields include loan ID, folder ID, parent folder ID, file name, file path, document type, description, uploaded by, deleted flag, and audit action.

## 5. Business Workflow

Create folder -> upload files -> download/list files -> delete file/folder -> audit action.

## 6. Business Rules

- Files belong to a loan.
- Folders can be nested.
- Empty non-root folders can be deleted.
- File download verifies loan ownership.
- File audit logs can be listed.
- Loan deletion clears folder parent links before deleting folders.

## 7. Validation Rules

Validate loan, folder, file existence, folder emptiness, and upload file presence.

## 8. Permissions

Relevant permissions:

- `loans.files.view`
- `loans.files.create`
- `loans.files.delete`
- `loans.audit_logs.view`

## 9. Accounting Impact

No direct accounting impact.

## 10. API Documentation

```http
GET /api/loans/{loanId}/files/tree
POST /api/loans/{loanId}/folders
DELETE /api/loans/{loanId}/folders/{folderId}?deletedBy=1
POST /api/loans/{loanId}/folders/{folderId}/files
GET /api/loans/{loanId}/files/{fileId}/download
DELETE /api/loans/{loanId}/files/{fileId}?deletedBy=1
GET /api/loans/{loanId}/files/audit-logs
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

Use file tree, create folder, upload loan file, download file, delete file/folder, and audit log tools.

## 12. Navigation

- `/dashboard/loans/:loanId`

## 13. Example User Questions

Upload loan agreement. Create folder. Download document. Delete file. Show file audit logs.

## 14. AI Reasoning Guide

Always identify loan and folder before file operations.

## 15. Related Modules

Loans, Borrower Documents, Collateral Documents.

## 16. Keywords

loan files, loan documents, folder tree, file audit, upload file, download file.

## 17. FAQs

Q: Can folders be nested?

A: Yes.

## 18. Common Errors

Deleting non-empty folder, missing file, wrong loan, missing upload.

## 19. Developer Notes

Folder parent-child self-FK affects delete ordering.

## 20. Future Improvements

Future Feature: File versioning.

