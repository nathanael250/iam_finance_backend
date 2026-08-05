# Collection Sheets

Source status: Implemented in the Spring Boot backend.

Primary source files: `CollectionSheetController.java`, `CollectionSheetServiceImpl.java`, `MissedRepaymentController.java`, `MissedRepaymentServiceImpl.java`, `api-doc.md`.

## 1. Overview

Collection Sheets provide field collection views for daily dues, missed repayments, and past maturity loans.

## 2. Business Concepts

Daily collection sheet: Borrowers expected to pay in a selected period.

Missed repayment sheet: Borrowers with unpaid installments up to a selected date.

Maturity sheet: Loans past maturity date.

## 3. Database Mapping

Sources include loans, borrowers, repayment schedules, repayments, branches, and loan officers.

## 4. Entity Fields

Rows include borrower, loan number, phone, due date, due amount, outstanding amount, branch, officer, and status fields where available.

## 5. Business Workflow

Select branch/date -> retrieve matching loans/schedules -> return rows for collector.

## 6. Business Rules

- Daily sheet is date/branch driven.
- Missed sheet uses missed-until date.
- Maturity sheet uses maturity date.
- Sheets are read-only operational outputs.

## 7. Validation Rules

Validate branch/date query parameters where required.

## 8. Permissions

- `collection_sheets.daily.view`
- `collection_sheets.missed.view`
- `collection_sheets.maturity.view`

## 9. Accounting Impact

No direct posting impact.

## 10. API Documentation

```http
GET /api/collection-sheets/daily?branchId=1&fromDate=2026-07-04&toDate=2026-07-04
GET /api/collection-sheets/missed?branchId=1&missedUntilDate=2026-07-04
GET /api/collection-sheets/maturity?branchId=1&maturityDate=2026-07-04
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

Use `getDailyCollectionSheet()`, `getMissedRepaymentSheet()`, and `getPastMaturityCollectionSheet()`.

## 12. Navigation

- `/dashboard/collection-sheets/daily`
- `/dashboard/collection-sheets/missed`
- `/dashboard/collection-sheets/maturity`

## 13. Example User Questions

Show today's collection sheet. Show missed repayments. Show maturity collection sheet. Which borrower should officer collect from today?

## 14. AI Reasoning Guide

For field collection, prefer collection sheets over generic loan reports because rows are formatted for collection work.

## 15. Related Modules

Loan Monitoring, Repayments, Borrowers, Loan Officers.

## 16. Keywords

collection sheet, daily collection, missed repayments, field collection, maturity collection.

## 17. FAQs

Q: Does a collection sheet record payment?

A: No. Use repayments to record payment.

## 18. Common Errors

Missing branch/date filters or misunderstanding sheet as a write operation.

## 19. Developer Notes

Collection sheet services format borrower and loan rows.

## 20. Future Improvements

Future Feature: Export/print collection sheets.

