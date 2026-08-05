# Number Sequences

Source status: Implemented in the Spring Boot backend.

Primary source files: `number_sequences/**`, `NumberSequenceService.java`, `api-doc.md`.

## 1. Overview

Number Sequences configure generated numbers for loans, borrowers, journals, receipts, assets, and other modules.

## 2. Business Concepts

Sequence name: Business area being numbered.

Pattern: Template with placeholders.

Current value: Last/generated counter value.

Branch-specific sequence: Optional branch-scoped numbering.

## 3. Database Mapping

Table: `number_sequences`.

```sql
SELECT *
FROM number_sequences
WHERE sequence_name = :sequenceName
  AND branch_id IS NULL;
```

## 4. Entity Fields

Fields include `sequenceName`, `pattern`, `currentValue`, `incrementBy`, `resetPeriod`, `branchId`, `active`, timestamps.

## 5. Business Workflow

Configure sequence -> preview number -> business module generates number -> counter advances.

## 6. Business Rules

- Borrower client numbers use `BORROWER` sequence if omitted.
- Loan numbers use `LOAN` sequence.
- Preview does not necessarily reserve final number.
- Final number is generated again during create to avoid concurrency issues.

## 7. Validation Rules

Validate sequence name, pattern, increment, and branch when supplied.

## 8. Permissions

Settings/admin permission area.

## 9. Accounting Impact

No direct accounting impact.

## 10. API Documentation

```http
POST /api/number-sequences
GET /api/number-sequences
GET /api/number-sequences/{id}
GET /api/number-sequences/{sequenceName}/preview?branchId=1&borrowerUniqueNumber=BR-10001&staffId=104226
PUT /api/number-sequences/{id}
DELETE /api/number-sequences/{id}
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

Use `previewNumberSequence()` when user wants to see next number. Use update only for admin configuration.

## 12. Navigation

Settings area.

## 13. Example User Questions

Preview next loan number. Configure borrower number. Why did preview differ from final number?

## 14. AI Reasoning Guide

Explain that preview is informational and final create regenerates to avoid duplicate numbers.

## 15. Related Modules

Borrowers, Loans, Journals, Assets.

## 16. Keywords

number sequence, loan number, borrower number, pattern, preview, generated number.

## 17. FAQs

Q: Does preview reserve the number?

A: No; final create generates again.

## 18. Common Errors

Invalid pattern, inactive sequence, duplicate generated number.

## 19. Developer Notes

Supports placeholders such as date tokens and unique number tokens.

## 20. Future Improvements

Future Feature: Sequence audit log.

