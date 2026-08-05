# Bulk Repayments

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Bulk Repayments |
| Version | 1.1 |
| Status | Partially Implemented / Permission and route defined, backend bulk posting endpoint not confirmed |
| Source Status | Partial |
| AI Ready | Yes, with limitations |
| Dataset Ready | Yes, for future design and fallback workflows |
| RAG Ready | Yes |
| Business Owner | Finance Team |
| Technical Owner | Backend Engineering Team |
| Last Updated | 2026-08-04 |

AI Confidence:

Medium.

Reason:

Bulk repayment permissions and a frontend route are defined in `permissions-matrix.md` and `permissions_rbac.sql`, but no confirmed Spring Boot `BulkRepayment` entity, controller, service, or REST endpoint was found. Single repayment posting is implemented through `LoanRepaymentServiceImpl`, and collection sheets are implemented as read-only preparation reports.

Primary source files:

- `permissions-matrix.md`
- `permissions_rbac.sql`
- `src/main/java/org/example/iam_charity_backend/loans/controller/LoanRepaymentController.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/LoanRepaymentServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/controller/CollectionSheetController.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/CollectionSheetService.java`
- `api-doc.md`

## 1. Overview

Bulk Repayments represent the planned or permission-defined ability to validate and submit multiple borrower payments together.

Current backend reality:

The Spring Boot backend has implemented single repayment posting and read-only collection sheets. A confirmed bulk repayment posting endpoint was not found.

Business objective:

Allow field officers, cashiers, or finance staff to process many loan payments efficiently from collection sheets, uploads, or batch entry while applying the same validation, allocation, schedule update, and accounting rules used by single repayment posting.

Current operational recommendation:

Until a real backend bulk endpoint exists, the AI should guide users to:

1. Use collection sheets to identify due or missed installments.
2. Record repayments one by one with `POST /api/repayments`.
3. Avoid claiming that CSV/XLSX bulk upload is implemented.

------------------------------------------------------

## 2. Business Concepts

Bulk Repayment:

A batch operation where multiple repayment rows are validated and submitted together.

Status:

Not confirmed as implemented in Spring Boot.

Repayment Row:

One payment instruction inside a bulk batch. It should contain loan, amount, payment date, payment method, received account, reference, receiver, and notes.

Batch Validation:

Checking every repayment row before posting.

Row-Level Error:

An error tied to one row, such as invalid loan, invalid amount, overpayment, missing receiver, or loan not active/disbursed.

Collection Sheet:

A read-only report showing unpaid installments for collection planning. Collection sheets do not record repayments.

Single Repayment:

The implemented fallback posting method using `POST /api/repayments`.

Atomic Batch:

A possible future policy where all rows must succeed or no rows are posted.

Partial Success Batch:

A possible future policy where valid rows are posted and invalid rows are returned with errors.

------------------------------------------------------

## 3. Database Mapping

AI usage rule:

The AI assistant must not query the database directly. It should reason through business services, API endpoints, and trusted response DTOs.

Confirmed backend tables used by fallback repayment behavior:

- `loan_repayments`
- `loan_repayment_schedules`
- `loans`
- `journal_entries`
- `journal_entry_lines`

Unconfirmed for current Spring Boot implementation:

- Dedicated `bulk_repayments` table
- Dedicated `repayment_batches` entity/service/controller
- Bulk upload/import batch entity in Spring Boot

Backend Business Service:

| Responsibility | Backend Service | Operation | Status |
| -------------- | --------------- | --------- | ------ |
| Record one repayment | `LoanRepaymentService` | `createRepayment(request)` | Implemented |
| List/filter repayments | `LoanRepaymentService` | `getRepaymentsWithFilters(...)` | Implemented |
| Read daily collection sheet | `CollectionSheetService` | `getDailyCollectionSheet(...)` | Implemented |
| Read missed repayment sheet | `CollectionSheetService` | `getMissedRepaymentSheet(...)` | Implemented |
| Validate bulk repayment rows | Not confirmed | Not confirmed | Not Implemented |
| Submit bulk repayments | Not confirmed | Not confirmed | Not Implemented |
| Upload CSV/XLSX repayments | Not confirmed | Not confirmed | Not Implemented |

Trusted Data Providers:

| AI Need | Backend Endpoint | Trusted Response | Status |
| ------- | ---------------- | ---------------- | ------ |
| Record one repayment | `POST /api/repayments` | `LoanRepaymentResponse` | Implemented |
| List repayments | `GET /api/repayments?...` | `PageResponse<LoanRepaymentResponse>` | Implemented |
| Daily collection sheet | `GET /api/collection-sheets/daily` | `CollectionSheetResponse<DailyCollectionSheetRowResponse, DailyCollectionSheetTotalsResponse>` | Implemented |
| Missed repayment sheet | `GET /api/collection-sheets/missed` | `CollectionSheetResponse<MissedRepaymentSheetRowResponse, MissedRepaymentSheetTotalsResponse>` | Implemented |
| Bulk repayment validate | Not confirmed | Not confirmed | Not Implemented |
| Bulk repayment submit | Not confirmed | Not confirmed | Not Implemented |

AI Knowledge Relationship Map:

```text
Collection Sheet
  |
  v
Repayment Rows
  |
  v
Single Repayment Endpoint
  |
  v
Schedule Update + Accounting Journal
```

Current source-of-truth rule:

Bulk repayments should reuse single repayment business rules until a dedicated implementation exists.

------------------------------------------------------

## 4. Entity Fields

Dedicated `BulkRepayment` entity:

Status:

Not Implemented / Not Confirmed in Spring Boot source.

Expected future batch fields:

| Field | Type | Status | Description |
| ----- | ---- | ------ | ----------- |
| `batchId` | `Long` | Future Feature | Unique bulk repayment batch ID. |
| `batchNumber` | `String` | Future Feature | Human-readable batch reference. |
| `batchDate` | `LocalDate` | Future Feature | Date of the batch. |
| `submittedById` | `Long` | Future Feature | User submitting the batch. |
| `status` | `String` | Future Feature | Draft, validated, submitted, failed, posted. |
| `totalRows` | `Integer` | Future Feature | Number of rows in batch. |
| `validRows` | `Integer` | Future Feature | Rows that passed validation. |
| `invalidRows` | `Integer` | Future Feature | Rows with validation errors. |
| `totalAmount` | `BigDecimal` | Future Feature | Sum of row payment amounts. |

Expected future row fields:

| Field | Type | Status | Description |
| ----- | ---- | ------ | ----------- |
| `loanId` | `Long` | Future Feature | Loan receiving payment. |
| `scheduleId` | `Long` | Future Feature | Optional installment target. |
| `paymentDate` | `LocalDate` | Future Feature | Payment date for row. |
| `amountPaid` | `BigDecimal` | Future Feature | Payment amount. |
| `paymentMethod` | `Enum` | Future Feature | Cash, bank transfer, mobile money, cheque, card. |
| `receivedAccountId` | `Long` | Future Feature | Cash/bank account receiving funds. |
| `referenceNumber` | `String` | Future Feature | External reference. |
| `receivedById` | `Long` | Future Feature | Receiver/cashier user. |
| `notes` | `String` | Future Feature | Optional row notes. |
| `rowStatus` | `String` | Future Feature | Valid, invalid, posted, failed. |
| `errorMessage` | `String` | Future Feature | Row-level validation or posting error. |

Implemented fallback entity:

Use `LoanRepayment` from [07_Repayments.md](/Users/apple/IdeaProjects/iam_charity_backend/ai_feature/07_Repayments.md) for actual posting.

------------------------------------------------------

## 5. Business Workflow

Current implemented workflow:

```mermaid
flowchart TD
    A[Open collection sheet] --> B[Identify due or missed installments]
    B --> C[Record repayment one by one]
    C --> D[POST /api/repayments]
    D --> E[Single repayment validation]
    E --> F[Schedule allocation]
    F --> G[Accounting journal posted]
    G --> H[Loan summary updated]
```

Future target workflow:

```mermaid
flowchart TD
    A[Upload or enter bulk repayment batch] --> B[Validate all rows]
    B --> C{Any row invalid?}
    C -- Yes --> D[Return row-level errors]
    C -- No --> E[Post rows through repayment service]
    E --> F[Create repayment receipts]
    F --> G[Update schedules and loan balances]
    G --> H[Post accounting journals]
    H --> I[Return batch summary]
```

Business Scenarios:

Scenario 1:

Cashier wants to record payments from a daily collection sheet.

Expected Result:

AI should use `GET /api/collection-sheets/daily` for preparation and `POST /api/repayments` for each actual payment.

Scenario 2:

User asks for CSV bulk upload endpoint.

Expected Result:

AI should say that a confirmed Spring Boot bulk upload endpoint is not implemented yet.

Scenario 3:

User asks whether bulk repayment posts accounting.

Expected Result:

AI should explain that each repayment must post the same accounting as single repayment. A dedicated bulk module is not confirmed.

Scenario 4:

One row would overpay a loan.

Expected Result:

Using current single repayment rules, that row would fail with `Payment exceeds outstanding loan balance`.

------------------------------------------------------

## 6. Business Rules

Confirmed implemented rules:

- Collection sheets are read-only reports.
- Collection sheets do not record repayments.
- Actual repayments are posted by `POST /api/repayments`.
- Single repayment rules apply to every payment row.
- Loans must be `DISBURSED` or `ACTIVE` to receive repayment.
- Amount must be greater than zero.
- Payment allocation is fees, penalties, interest, principal.
- Overpayment is rejected.
- Accounting journal is posted for each repayment.

Not implemented / not confirmed:

- Bulk repayment entity.
- Bulk repayment controller.
- Bulk repayment validation endpoint.
- Bulk repayment submit endpoint.
- CSV/XLSX upload format.
- Row-level batch error response.
- Atomic all-or-nothing batch posting.
- Partial success batch posting.
- Batch reversal.

Decision Rules:

```text
IF user asks to post one payment
THEN use POST /api/repayments.

IF user asks to prepare a field collection list
THEN use collection sheet endpoints.

IF user asks to upload many repayments
THEN explain bulk upload is not confirmed in Spring Boot.

IF user provides multiple repayment rows today
THEN process each row through single repayment rules, one by one, unless a future bulk endpoint is added.

IF a row violates single repayment rules
THEN that row should be corrected before posting.
```

------------------------------------------------------

## 7. Validation Rules

Current fallback validation:

Each row must satisfy the single repayment rules:

- Loan must exist.
- Loan must be `DISBURSED` or `ACTIVE`.
- Amount paid must be greater than zero.
- Received-by user is required.
- Received account must exist if provided.
- Default cash account `1010` must exist if received account is omitted.
- Pending, partial, or overdue schedules must exist.
- Payment must not exceed outstanding balance.

Expected future bulk validation:

- Batch must contain at least one row.
- Each row must identify a loan.
- Each row amount must be positive.
- Duplicate row detection should be implemented.
- Row references should be unique when required.
- Batch total should equal sum of row amounts.
- Row-level errors should be returned before posting.

AI validation guidance:

Do not tell users that a row will be accepted until it passes single repayment validation.

------------------------------------------------------

## 8. Permissions

Defined permissions:

- `repayments.bulk.view`
- `repayments.bulk.create`
- `repayments.bulk.validate`
- `repayments.bulk.submit`
- `repayments.bulk.post_journal`

Permission source:

- `permissions-matrix.md`
- `permissions_rbac.sql`

Important implementation note:

Permissions exist, but a confirmed Spring Boot bulk repayment endpoint was not found.

AI permission guidance:

If user asks to access the bulk repayment page, check `repayments.bulk.view`.

If user asks to submit a future bulk repayment batch, check `repayments.bulk.submit`.

If current backend has no endpoint, permission alone does not mean the feature can post data.

------------------------------------------------------

## 9. Accounting Impact

No dedicated bulk repayment accounting behavior was confirmed.

Confirmed fallback accounting:

Each single repayment posts:

```text
Debit: selected received cash/bank account
Credit: 1210 Gross Loans - Principal for principal paid
Credit: 4010 Interest on Loans for interest paid
Credit: 4020 Fee and Commission on Loans for fees paid
Credit: 4030 Penalty on Loans for penalties paid
```

Future bulk accounting rule:

Each successfully posted bulk row should create or participate in accounting entries equivalent to single repayment behavior.

AI accounting guidance:

Do not claim that the system creates one consolidated bulk journal unless that behavior is implemented later.

------------------------------------------------------

## 10. API Documentation

Implemented related endpoints:

```http
POST /api/repayments
GET /api/repayments?loanId=1&page=0&size=10
GET /api/repayments/{id}
DELETE /api/repayments/{id}
GET /api/collection-sheets/daily?branchId=1&fromDate=2026-07-04&toDate=2026-07-04
GET /api/collection-sheets/missed?branchId=1&missedUntilDate=2026-07-04
Authorization: Bearer <token>
```

Not confirmed:

```http
POST /api/repayments/bulk
POST /api/repayments/bulk/validate
POST /api/repayments/bulk/upload
GET /api/repayments/bulk/{batchId}
```

Status:

The above bulk endpoints are not confirmed in the Spring Boot backend and should be treated as future feature placeholders.

------------------------------------------------------

## 11. AI Tool Mapping

Recommended AI tools:

`getDailyCollectionSheet(branchId, loanProductId, loanOfficerId, fromDate, toDate)`

Purpose:

Prepare due installments for collection.

Status:

Implemented.

`getMissedRepaymentSheet(branchId, loanProductId, loanOfficerId, missedUntilDate)`

Purpose:

Prepare missed repayment rows for follow-up.

Status:

Implemented.

`recordRepayment(payload)`

Purpose:

Post one repayment row.

Status:

Implemented.

`validateBulkRepaymentRows(rows)`

Purpose:

Validate multiple rows before posting.

Status:

Future Feature.

`submitBulkRepayments(rows)`

Purpose:

Post many repayment rows through one operation.

Status:

Future Feature.

`explainBulkRepaymentReadiness(rows)`

Purpose:

Explain which rows are ready and which need correction.

Status:

AI wrapper can be implemented using single repayment validation knowledge, but no backend bulk endpoint exists.

------------------------------------------------------

## 12. Navigation

Frontend route defined in permissions:

```text
/dashboard/bulk-repayments
```

Related implemented routes:

```text
/dashboard/view-repayments
/dashboard/loans/:loanId
```

Navigation context:

If user says:

```text
Open bulk repayments
```

AI may navigate to:

```text
/dashboard/bulk-repayments
```

If user says:

```text
Post these payments now
```

AI should verify whether a backend bulk endpoint exists. If not, use single repayment posting one row at a time.

------------------------------------------------------

## 13. Example User Questions

1. Can I upload many repayments at once?
2. Is there a bulk repayment endpoint?
3. Open bulk repayments.
4. Which permission controls bulk repayments?
5. Can I validate many repayment rows?
6. Can I submit many repayment rows?
7. Does bulk repayment post accounting?
8. Does each row create a receipt?
9. What happens if one row fails?
10. Is bulk repayment all-or-nothing?
11. Can I use collection sheets for bulk repayment?
12. How do I record payments from a collection sheet?
13. What is the fallback if bulk upload is not implemented?
14. Can I import CSV repayments?
15. Can I import Excel repayments?
16. What fields should a repayment upload contain?
17. How should row errors be shown?
18. Can a row overpay a loan?
19. Can a row pay a closed loan?
20. Can I reverse a bulk repayment?
21. Does bulk repayment use the same allocation order?
22. How should I handle duplicate rows?
23. Can I post mobile money payments in bulk?
24. Can I post bank transfer payments in bulk?
25. Can I generate a batch summary?
26. Can I view a repayment batch?
27. Why is the bulk repayment page visible but posting fails?
28. Is permission enough to make bulk repayment work?
29. What APIs exist today for repayments?
30. What should developers build next for bulk repayments?

------------------------------------------------------

## 14. AI Reasoning Guide

When user asks to use bulk repayment:

1. Check whether the request is only navigation or actual posting.
2. For navigation, route to `/dashboard/bulk-repayments` if allowed.
3. For posting, explain that no confirmed Spring Boot bulk endpoint exists.
4. Offer fallback using `POST /api/repayments` per row.
5. Apply single repayment validation rules to every row.
6. For preparation, use collection sheets.

When user asks whether the feature is implemented:

1. State that permissions and route are defined.
2. State that backend bulk posting endpoint/entity/service was not confirmed.
3. State that single repayment and collection sheets are implemented.
4. Mark CSV/XLSX upload and bulk submit as future features unless implemented later.

AI Explanation Rules:

If user asks:

```text
Can I upload a repayment file?
```

AI should answer:

```text
Not with the confirmed Spring Boot backend. The system has single repayment posting and collection sheets, but no confirmed CSV/XLSX bulk repayment upload endpoint yet.
```

If user asks:

```text
Does bulk repayment post one journal or many?
```

AI should answer:

```text
No dedicated bulk accounting behavior is confirmed. Current implemented repayment behavior posts accounting per repayment.
```

AI Response Templates:

Template:

```text
Bulk Repayment Feature Status
```

Response structure:

```text
Feature:
Implemented Parts:
Missing Backend Parts:
Current Safe Workflow:
Permissions:
Recommended Next Step:
```

Template:

```text
Bulk Row Validation Summary
```

Response structure:

```text
Total Rows:
Rows Ready:
Rows With Errors:
Common Errors:
Posting Method:
Next Action:
```

Template:

```text
Collection Sheet To Repayment Workflow
```

Response structure:

```text
Collection Sheet:
Rows Selected:
Repayment Endpoint:
Validation Rule:
Accounting Impact:
Verification Endpoint:
```

------------------------------------------------------

## 15. Related Modules

Related modules:

- Repayments
- Collection Sheets
- Loan Dues
- Loans In Arrears
- Accounting
- Chart of Accounts
- User Roles

Relationship to other modules:

Repayments:

Single repayment is the implemented posting workflow.

Collection Sheets:

Read-only reports help prepare rows for collection but do not post payments.

Loan Dues:

Shows installments expected for collection.

Loans In Arrears:

Shows overdue unpaid installments that may become bulk collection targets.

Accounting:

Repayment posting creates accounting journals.

------------------------------------------------------

## 16. Keywords

Keywords:

- bulk repayment
- batch repayment
- repayment batch
- multiple repayments
- repayment upload
- CSV repayments
- Excel repayments
- collection sheet
- daily collection
- missed repayment
- row validation
- batch validation
- row error
- repayment import
- payment batch
- cash collection batch

Synonyms:

- Bulk payment
- Batch payment
- Group repayment
- Mass repayment
- Multiple loan payments
- Upload payments
- Import collections
- Batch collections
- Field collection upload

------------------------------------------------------

## 17. FAQs

Is bulk repayment fully implemented?

No confirmed Spring Boot bulk posting endpoint was found.

Why do bulk repayment permissions exist?

The permission matrix defines future or frontend access controls, but permissions alone do not confirm backend posting implementation.

What should users do today?

Use collection sheets for preparation and single repayment endpoint for posting.

Does collection sheet record repayment?

No. Collection sheets are read-only reports.

Does bulk repayment have accounting?

No dedicated bulk behavior is confirmed. Single repayments post accounting.

Can CSV upload be used?

Not confirmed in the Spring Boot backend.

------------------------------------------------------

## 18. Common Errors

Error:

```text
Bulk endpoint not found
```

Cause:

Frontend or user expects a bulk API that is not implemented.

Solution:

Use `POST /api/repayments` per row or implement a real bulk endpoint.

Error:

```text
Payment exceeds outstanding loan balance
```

Cause:

One row would overpay the loan.

Solution:

Reduce the row amount to outstanding balance.

Error:

```text
Loan must be active or disbursed to record repayments
```

Cause:

One row targets an ineligible loan.

Solution:

Only post repayments for `DISBURSED` or `ACTIVE` loans.

Error:

```text
No pending installments found for this loan
```

Cause:

One row targets a loan with no unpaid schedules.

Solution:

Verify schedule and outstanding balance before posting.

------------------------------------------------------

## 19. Developer Notes

Implementation notes:

- Bulk repayment permissions exist in `permissions-matrix.md`.
- The frontend route `/dashboard/bulk-repayments` is listed in permission metadata.
- Spring Boot single repayment posting is implemented in `LoanRepaymentServiceImpl`.
- Spring Boot collection sheets are implemented in `CollectionSheetController`.
- Collection sheets are read-only and explicitly do not record repayments.
- No confirmed Spring Boot `BulkRepaymentController`, `BulkRepaymentService`, or `BulkRepayment` entity was found.
- Older Node/backend artifacts mention repayment batches, but they are not confirmed as current Spring Boot implementation.

Business Events:

```text
Collection Sheet Generated
↓
Rows are prepared for collection follow-up.

Single Repayment Recorded
↓
One row is posted through repayment service.

Bulk Repayment Validated
↓
Future feature, not implemented.

Bulk Repayment Submitted
↓
Future feature, not implemented.

Bulk Repayment Posted
↓
Future feature, not implemented.
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Collection Sheet Generated | High | Implemented by `CollectionSheetService`. |
| Single Repayment Recorded | High | Implemented by `LoanRepaymentServiceImpl`. |
| Bulk Repayment Page Available | Medium | Route and permissions are defined. |
| Bulk Repayment Validated | Low | Future feature, endpoint not confirmed. |
| Bulk Repayment Submitted | Low | Future feature, endpoint not confirmed. |
| Bulk Repayment Posted | Low | Future feature, endpoint not confirmed. |

AI service boundary:

The AI should describe current data access through implemented services:

```text
CollectionSheetService
↓
Collection rows
↓
LoanRepaymentService per row
↓
LoanRepaymentResponse
↓
AI answer
```

It should not describe operational answers as direct SQL execution.

Sample Future Row:

The following is illustrative future training data, not a live implemented bulk payload.

```json
{
  "loanId": 1,
  "scheduleId": 11,
  "paymentDate": "2026-07-15",
  "amountPaid": 50000.00,
  "paymentMethod": "MOBILE_MONEY",
  "receivedAccountId": 10,
  "referenceNumber": "MOB-123456",
  "receivedById": 1,
  "notes": "Collected from field sheet"
}
```

AI data quality guidance:

Never present future bulk upload, row-level validation, batch rollback, or batch posting as implemented until backend source confirms it.

------------------------------------------------------

## 20. Future Improvements

Future Feature:

Dedicated `BulkRepaymentController`.

Future Feature:

Bulk repayment validation endpoint.

Future Feature:

Bulk repayment submit endpoint.

Future Feature:

CSV/XLSX repayment upload.

Future Feature:

Row-level validation error report.

Future Feature:

Batch posting policy: all-or-nothing or partial success.

Future Feature:

Batch summary with total rows, successful rows, failed rows, and total amount.

Future Feature:

Bulk repayment reversal workflow.

Future Feature:

Batch-level accounting strategy, either per-row journals or consolidated journal with detailed references.
