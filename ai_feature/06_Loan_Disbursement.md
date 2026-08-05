# Loan Disbursement

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Loan Disbursement |
| Version | 1.1 |
| Status | Approved with AI-readiness improvements |
| Source Status | Implemented in the Spring Boot backend |
| AI Ready | Yes |
| Dataset Ready | Yes |
| RAG Ready | Yes |
| Business Owner | Finance Team |
| Technical Owner | Backend Engineering Team |
| Last Updated | 2026-08-04 |

AI Confidence:

High.

Reason:

Disbursement creation, eligibility validation, amount validation, default source account, payment methods, release-date behavior, first repayment date calculation, schedule regeneration, maturity-date setting, loan status transition, accounting journal creation, and response fields are implemented directly in `LoanDisbursementController`, `LoanDisbursementServiceImpl`, `LoanDisbursement`, `LoanDisbursementResponse`, `RepaymentScheduleGenerator`, and `AccountingPostingService`.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/loans/controller/LoanDisbursementController.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/LoanDisbursementServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/LoanDisbursement.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/CreateLoanDisbursementRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/LoanDisbursementResponse.java`
- `src/main/java/org/example/iam_charity_backend/loans/mapper/LoanDisbursementMapper.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/RepaymentScheduleGenerator.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingPostingService.java`
- `api-doc.md`

## 1. Overview

Loan Disbursement records the actual release of approved loan funds.

It is the workflow point where an approved loan becomes disbursed, accounting is posted, the final repayment schedule is regenerated from the actual release date, and the loan maturity date is set from the last generated installment due date.

Business objective:

Ensure money is released only after approval, with correct accounting, correct release date, correct repayment schedule, and correct maturity date.

How it fits into the finance system:

Loan Disbursement comes after Loan Approval and before Repayments. It is the bridge between approval decision and financial loan servicing.

Status:

Implemented.

------------------------------------------------------

## 2. Business Concepts

Disbursement:

The actual release of approved principal to the borrower or on behalf of the borrower.

Approved Loan:

A loan with status `APPROVED`. Only this status can be disbursed.

Actual Release Date:

The `disbursementDate` used by the backend to calculate first repayment date, regenerate schedule, and set final maturity.

Disbursed Amount:

The amount released. In the current backend it must match the loan's approved amount when approved amount exists.

Payment Method:

The disbursement channel. Implemented values:

- `CASH`
- `BANK_TRANSFER`
- `MOBILE_MONEY`
- `CHEQUE`

Source Account:

The cash or bank chart-of-account used to release funds. If omitted, the backend uses default cash account code `1010`.

Accounting Journal:

The journal entry created by disbursement. The response stores `accountingJournalId`.

First Repayment Date:

If absent before disbursement, the backend calculates it from the actual release date and repayment frequency.

Final Repayment Schedule:

The official repayment schedule generated during disbursement. Any stale schedules are deleted first.

Maturity Date:

The due date of the last generated installment. It is set after schedule generation.

------------------------------------------------------

## 3. Database Mapping

AI usage rule:

The AI assistant must not query the database directly. It should reason through business services, API endpoints, and trusted response DTOs.

Primary tables:

- `loan_disbursements`
- `loans`
- `loan_repayment_schedules`
- `journal_entries`
- `journal_entry_lines`

Related tables:

- `users`
- `chart_of_accounts`

Backend Business Service:

| Responsibility | Backend Service | Operation |
| -------------- | --------------- | --------- |
| Create disbursement | `LoanDisbursementService` | `createDisbursement(request)` |
| Get one disbursement | `LoanDisbursementService` | `getDisbursementById(id)` |
| List loan disbursements | `LoanDisbursementService` | `getDisbursementsByLoanId(loanId)` |
| Post accounting journal | `AccountingPostingService` | `postLoanDisbursement(disbursement, sourceAccount)` |
| Generate final repayment schedule | `RepaymentScheduleGenerator` | `generate(loan)` |
| Persist loan maturity/status | `LoanRepository` through service | Save updated loan |

Trusted Data Providers:

| AI Need | Backend Endpoint | Trusted Response |
| ------- | ---------------- | ---------------- |
| Disburse loan | `POST /api/disbursements` | `LoanDisbursementResponse` |
| List disbursements by loan | `GET /api/disbursements?loanId=1` | `List<LoanDisbursementResponse>` |
| Get disbursement by ID | `GET /api/disbursements/{id}` | `LoanDisbursementResponse` |
| Get loan disbursements | `GET /api/loans/{id}/disbursements` | `List<LoanDisbursementResponse>` |
| Verify loan status and maturity | `GET /api/loans/{id}` | `LoanResponse` |
| Verify final schedule | `GET /api/loans/{id}/repayment-schedule` | `List<LoanRepaymentScheduleResponse>` |

AI Knowledge Relationship Map:

```text
Approved Loan
  |
  v
Disbursement Request
  |
  v
Disbursement Record
  |
  |--> Accounting Journal
  |--> Loan Status DISBURSED
  |--> Final Repayment Schedule
  |--> Final Maturity Date
```

Business meaning of relationships:

- Approval authorizes future release.
- Disbursement records the release.
- Accounting journal records financial impact.
- Repayment schedule defines expected future payments.
- Maturity date comes from the final schedule, not from application date.

------------------------------------------------------

## 4. Entity Fields

Entity:

```text
LoanDisbursement
```

Database table:

```text
loan_disbursements
```

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | Yes | No | Auto-generated | Primary key. | Generated by database. | `1` |
| `loan` | `loan_id` | `Loan FK` | Yes | No | None | Loan being disbursed. | Loan must exist and have status `APPROVED`. | `5` |
| `amount` | `amount` | `BigDecimal(15,2)` | Yes | No | None | Amount released. | Required, greater than zero, must match approved amount when present. | `450000.00` |
| `disbursementDate` | `disbursement_date` | `LocalDateTime` | Yes | No | Current timestamp if omitted | Actual release timestamp. | Used for schedule and maturity calculation. | `2026-07-01T10:00:00` |
| `paymentMethod` | `payment_method` | `DisbursementPaymentMethod` | No | Yes | `CASH` | Release channel. | Defaults to `CASH` if omitted. | `BANK_TRANSFER` |
| `referenceNumber` | `reference_number` | `String(100)` | No | Yes | `null` | External transaction reference. | Optional. | `TRF-789012` |
| `sourceAccount` | `source_account_id` | `ChartOfAccount FK` | No | Yes | Default account `1010` | Cash/bank account credited during disbursement. | If provided, account must exist. If omitted, default cash account must exist. | `10` |
| `accountingJournalId` | `accounting_journal_id` | `Long` | No | Yes | `null` until posted | Journal entry ID created by accounting posting. | Set after `postLoanDisbursement`. | `25` |
| `notes` | `notes` | `TEXT` | No | Yes | `null` | Disbursement notes. | Optional. | `First disbursement` |
| `disbursedBy` | `disbursed_by` | `User FK` | Yes | No | None | User who performed disbursement. | Required and user must exist. | `1` |
| `createdAt` | `created_at` | `LocalDateTime` | Yes | No | Current timestamp | Creation timestamp. | Set by `@PrePersist`. | `2026-07-01T10:00:00` |

Response fields:

| Field | Type | Description |
| ----- | ---- | ----------- |
| `id` | `Long` | Disbursement ID. |
| `loanId` | `Long` | Loan ID. |
| `loanNumber` | `String` | Loan number. |
| `amount` | `BigDecimal` | Disbursed amount. |
| `disbursementDate` | `LocalDateTime` | Actual release date/time. |
| `paymentMethod` | `Enum` | Payment method. |
| `sourceAccountId` | `Long` | Source account ID when available. |
| `sourceAccountName` | `String` | Source account name when available. |
| `accountingJournalId` | `Long` | Created journal entry ID. |
| `referenceNumber` | `String` | Reference number. |
| `notes` | `String` | Notes. |
| `disbursedById` | `Long` | User ID who disbursed. |
| `disbursedByName` | `String` | User name who disbursed. |
| `createdAt` | `LocalDateTime` | Creation timestamp. |

------------------------------------------------------

## 5. Business Workflow

```mermaid
flowchart TD
    A[Loan status APPROVED] --> B[POST /api/disbursements]
    B --> C[Validate request]
    C --> D[Validate loan is APPROVED]
    D --> E[Validate amount matches approved amount]
    E --> F[Resolve source account or default 1010 Cash]
    F --> G[Resolve actual disbursement date]
    G --> H[Calculate first repayment date if missing]
    H --> I[Save disbursement record]
    I --> J[Post accounting journal]
    J --> K[Store accountingJournalId]
    K --> L[Set loan status DISBURSED]
    L --> M[Delete stale repayment schedules]
    M --> N[Generate final repayment schedule]
    N --> O[Set maturity date from last installment]
    O --> P[Return disbursement response]
```

Business Scenarios:

Scenario 1:

Approved loan is disbursed with explicit release date.

Expected Result:

Loan status becomes `DISBURSED`, disbursed amount/date are set, accounting journal is posted, schedule is generated from the release date, and maturity date is set from the final installment.

Scenario 2:

Disbursement date is omitted.

Expected Result:

Backend uses current timestamp as the actual release date.

Scenario 3:

Source account is omitted.

Expected Result:

Backend uses default cash account code `1010`.

Scenario 4:

First repayment date is missing.

Expected Result:

Backend calculates it from release date and repayment frequency.

Scenario 5:

Loan was released on `2026-08-02` but maturity appears before release.

Expected Result:

AI explains that correct behavior calculates maturity during disbursement from the actual release date and final schedule. Maturity should not be earlier than the release-driven schedule.

Scenario 6:

User tries to disburse a loan twice.

Expected Result:

Second attempt fails because the first disbursement changed status from `APPROVED` to `DISBURSED`.

State model:

```text
Approved
  |
  v
Disbursement Posted
  |
  v
Disbursed
  |
  v
Final Schedule Available
```

------------------------------------------------------

## 6. Business Rules

Disbursement eligibility rules:

- Loan must exist.
- Loan status must be `APPROVED`.
- Request amount must be greater than zero.
- `disbursedById` is required.
- Disbursed-by user must exist.
- If approved amount exists, disbursement amount must match approved amount exactly.

Date and schedule rules:

- `disbursementDate` defaults to current timestamp if omitted.
- If first repayment date is missing, backend calculates it from release date and frequency.
- First repayment date cannot be before disbursement date.
- Existing repayment schedules are deleted before final schedule generation.
- Final schedule is generated from the loan after disbursement date preparation.
- Maturity date is set from the last generated installment due date.

Accounting rules:

- Source account comes from request `sourceAccountId` when provided.
- If source account is omitted, backend uses default cash account code `1010`.
- If default cash account is missing, disbursement fails.
- Accounting journal is posted during disbursement.
- Disbursement response stores `accountingJournalId`.

Decision Rules:

```text
IF loan status is not APPROVED
THEN reject disbursement.

IF amount <= 0
THEN reject disbursement.

IF approvedAmount exists
AND disbursement amount != approvedAmount
THEN reject disbursement.

IF sourceAccountId is missing
THEN use default Cash account 1010.

IF disbursementDate is missing
THEN use current timestamp.

IF firstRepaymentDate is missing
THEN calculate from release date and repayment frequency.

IF firstRepaymentDate is before release date
THEN reject disbursement.

IF disbursement succeeds
THEN set loan status to DISBURSED.

IF final schedule is generated
THEN set maturityDate to last installment due date.
```

------------------------------------------------------

## 7. Validation Rules

Backend validation messages:

| Condition | Message |
| --------- | ------- |
| Request is null | `Disbursement request is required` |
| Loan ID missing | `Loan is required` |
| Loan not found | `Loan not found` |
| Loan not approved | `Only approved loans can be disbursed` |
| Amount missing or <= 0 | `Amount must be greater than 0` |
| `disbursedById` missing | `Disbursed by user is required` |
| Disbursed-by user not found | `User not found` |
| Source account not found | `Source account not found` |
| Default cash account missing | `Default cash account not found` |
| Amount does not match approved amount | `Disbursement amount must match the approved amount of {approvedAmount}` |
| First repayment date before release date | `First repayment date cannot be before the disbursement date` |
| Disbursement not found | `Loan disbursement not found` |

Frontend validation:

- Require loan selection.
- Require positive amount.
- Require disbursed-by user.
- Show only approved loans for disbursement.
- If approved amount is known, prevent entering a different amount.
- Default payment method can be `CASH`.
- Source account can be optional if default cash account is configured.
- Warn users that disbursement posts accounting and creates final schedule.

------------------------------------------------------

## 8. Permissions

Relevant permissions:

- `loans.disbursements.view`
- `loans.disbursements.create`
- `loans.disbursements.post_journal`

Typical allowed users:

- Cashier
- Accountant
- Finance Manager
- Branch Manager
- Administrator

AI permission guidance:

If the user asks to disburse funds, require disbursement create permission and accounting posting authority where enforced.

If the user asks to view disbursement history, require disbursement view or loan details permission.

If the user asks why disbursement failed, inspect loan status, approved amount, source account, disbursed-by user, and first repayment date.

------------------------------------------------------

## 9. Accounting Impact

Disbursement posts an accounting journal.

Implemented accounting interpretation:

```text
Debit: 1210 Gross Loans - Principal
Credit: selected source cash/bank account
```

Default source account:

```text
1010 Cash
```

Business meaning:

- Loan receivable increases because the institution is now owed principal.
- Cash or the selected source account decreases because funds were released.

Important rule:

Approval has no accounting impact. Disbursement is the point where the loan becomes financially posted.

------------------------------------------------------

## 10. API Documentation

### Disburse Loan

```http
POST /api/disbursements
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "loanId": 1,
  "amount": 450000,
  "disbursementDate": "2026-07-01T10:00:00",
  "paymentMethod": "BANK_TRANSFER",
  "sourceAccountId": 10,
  "referenceNumber": "TRF-789012",
  "notes": "First disbursement",
  "disbursedById": 1
}
```

Successful response:

```json
{
  "success": true,
  "message": "Loan disbursed successfully",
  "data": {
    "id": 1,
    "loanId": 1,
    "loanNumber": "LN-2026-0001",
    "amount": 450000,
    "disbursementDate": "2026-07-01T10:00:00",
    "paymentMethod": "BANK_TRANSFER",
    "sourceAccountId": 10,
    "sourceAccountName": "Cash",
    "accountingJournalId": 25,
    "referenceNumber": "TRF-789012",
    "notes": "First disbursement",
    "disbursedById": 1,
    "disbursedByName": "Jane Admin",
    "createdAt": "2026-07-01T10:00:00"
  }
}
```

### Get Disbursements By Loan

```http
GET /api/disbursements?loanId=1
Authorization: Bearer <token>
```

### Get Disbursement By ID

```http
GET /api/disbursements/{id}
Authorization: Bearer <token>
```

### Get Loan Disbursements

```http
GET /api/loans/{id}/disbursements
Authorization: Bearer <token>
```

Post-disbursement verification:

```http
GET /api/loans/{id}
GET /api/loans/{id}/repayment-schedule
```

Use these to confirm:

- Loan status is `DISBURSED`.
- Loan `disbursedAmount` is set.
- Loan `disbursementDate` is set.
- Loan `maturityDate` is set from final schedule.
- Final repayment schedules exist.

------------------------------------------------------

## 11. AI Tool Mapping

Recommended AI tools:

`disburseLoan(payload)`

Purpose:

Create a disbursement, post accounting, update loan status, regenerate schedule, and set maturity date.

Use when:

The user asks to release approved funds.

`getLoanDisbursements(loanId)`

Purpose:

Retrieve all disbursements for a loan.

Use when:

The user asks for disbursement history.

`getDisbursement(disbursementId)`

Purpose:

Retrieve one disbursement record.

Use when:

The user provides a disbursement ID.

`verifyDisbursementResult(loanId)`

Purpose:

Confirm loan status, maturity date, disbursed amount, disbursement date, and schedule after release.

Use when:

The user asks whether disbursement worked correctly.

`explainDisbursementBlocker(loanId, payload)`

Purpose:

Explain why disbursement failed.

Use when:

The backend returns a disbursement validation error.

`explainMaturityFromDisbursement(loanId)`

Purpose:

Explain how maturity date was calculated from actual release date and final schedule.

Use when:

The user asks why maturity changed or why it should not be before disbursement.

Status note:

The endpoints are implemented. Tool names are AI business wrappers around existing service operations.

------------------------------------------------------

## 12. Navigation

Frontend routes:

```text
/dashboard/disburse-loan
/dashboard/loans/:loanId
```

Navigation context:

If user says:

```text
Open disbursement
```

AI should navigate to:

```text
/dashboard/disburse-loan
```

If user says:

```text
Open this loan after disbursement
```

AI should navigate to:

```text
/dashboard/loans/:loanId
```

If user asks why maturity or schedule looks wrong, AI should retrieve loan and schedule data before navigating.

------------------------------------------------------

## 13. Example User Questions

1. How do I disburse a loan?
2. Why must a loan be approved before disbursement?
3. Why can't I disburse this loan?
4. Why does the amount have to match approved amount?
5. What happens if source account is missing?
6. What is the default source account?
7. Does disbursement post accounting?
8. Which account is debited during disbursement?
9. Which account is credited during disbursement?
10. Why did loan status become disbursed?
11. Why did maturity date change after disbursement?
12. Why is maturity calculated from release date?
13. Why is the repayment schedule generated at disbursement?
14. Can I disburse twice?
15. What payment methods are supported?
16. What is the disbursement reference number?
17. Who disbursed this loan?
18. When was this loan released?
19. Show disbursement history for this loan.
20. Show the accounting journal for this disbursement.
21. Why is first repayment date before disbursement rejected?
22. What happens if first repayment date is missing?
23. What is the first repayment date for this loan?
24. What is the final maturity date?
25. Why was the old draft schedule deleted?
26. Does approval create disbursement?
27. Does disbursement create repayment?
28. What should I check after disbursement?
29. Can I reverse a disbursement?
30. Can I partially disburse a loan?
31. What happens if default cash account is missing?
32. Why is accountingJournalId important?
33. How do I confirm a loan was disbursed?
34. Is mobile money supported?
35. Is bank transfer supported?

------------------------------------------------------

## 14. AI Reasoning Guide

When the user asks to disburse a loan:

1. Retrieve the loan.
2. Confirm status is `APPROVED`.
3. Confirm amount is positive.
4. Confirm amount matches approved amount.
5. Confirm `disbursedById` exists.
6. Resolve source account or explain default `1010 Cash`.
7. Use actual `disbursementDate` or current timestamp.
8. Submit disbursement request.
9. Confirm accounting journal ID.
10. Retrieve loan to confirm status and maturity.
11. Retrieve repayment schedule if user needs verification.

When the user asks why maturity is wrong:

1. Retrieve loan.
2. Check disbursement date.
3. Check first repayment date.
4. Check repayment frequency and term.
5. Retrieve generated schedule.
6. Compare maturity date to last installment due date.
7. Explain that maturity should equal the final generated due date.

When the user asks why disbursement failed:

1. Check request body exists.
2. Check loan ID exists.
3. Check loan status is `APPROVED`.
4. Check amount is positive and matches approved amount.
5. Check disbursed-by user.
6. Check source account or default cash account.
7. Check first repayment date is not before release date.

AI Explanation Rules:

If user asks:

```text
Why did maturity date change after disbursement?
```

AI should answer:

```text
The final maturity date is calculated at disbursement from the generated repayment schedule. The backend uses the actual disbursement date as the release date and sets maturity to the last installment due date.
```

If user asks:

```text
Does disbursement affect accounting?
```

AI should answer:

```text
Yes. Disbursement debits Gross Loans - Principal and credits the selected cash or bank source account.
```

AI Response Templates:

Template:

```text
Disbursement Summary
```

Response structure:

```text
Loan Number:
Borrower:
Approved Amount:
Disbursed Amount:
Disbursement Date:
Payment Method:
Source Account:
Accounting Journal:
Loan Status:
First Repayment Date:
Maturity Date:
Next Step:
```

Template:

```text
Disbursement Blocker Explanation
```

Response structure:

```text
Loan:
Current Status:
Requested Amount:
Approved Amount:
Source Account:
Disbursed By:
Release Date:
Backend Rule:
Resolution:
```

Template:

```text
Maturity Date Explanation
```

Response structure:

```text
Loan Release Date:
Repayment Frequency:
Loan Term:
First Repayment Date:
Last Installment Due Date:
Maturity Date:
Conclusion:
```

Template:

```text
Accounting Impact Summary
```

Response structure:

```text
Journal Entry:
Debit:
Credit:
Reason:
Accounting Journal ID:
```

------------------------------------------------------

## 15. Related Modules

Related modules:

- Loan Approval
- Loan Applications
- Repayments
- Repayment Schedules
- Accounting
- Chart of Accounts
- Cash and Bank Accounts
- Loan Monitoring

Relationship to other modules:

Loan Approval:

Only approved loans can be disbursed.

Loan Applications:

Application captures terms, product, officer, amount, and first repayment preferences before approval.

Repayments:

Repayments depend on the final schedule generated during disbursement.

Accounting:

Disbursement posts the first accounting entry for the loan principal release.

Monitoring:

Arrears, past maturity, principal outstanding, and due-loan reports depend on correct disbursement dates, schedules, and maturity dates.

------------------------------------------------------

## 16. Keywords

Keywords:

- disbursement
- loan disbursement
- release loan
- loan release
- actual release date
- disbursement date
- disbursed amount
- approved amount
- source account
- cash account
- bank transfer
- mobile money
- cheque
- accounting journal
- gross loans principal
- repayment schedule
- final schedule
- maturity date
- first repayment date
- disbursed status

Synonyms:

- Release funds
- Pay out loan
- Fund loan
- Loan payout
- Principal release
- Cash release
- Bank release
- Loan activation
- Fund disbursement

------------------------------------------------------

## 17. FAQs

When is final maturity calculated?

During disbursement, from the last generated repayment schedule installment.

Does approval calculate maturity?

No. Approval does not finalize maturity.

Does disbursement post accounting?

Yes. It debits `1210 Gross Loans - Principal` and credits the selected source account.

What happens if source account is omitted?

The backend uses default cash account code `1010`.

What happens if payment method is omitted?

The backend defaults to `CASH`.

Can I disburse an unapproved loan?

No. Only `APPROVED` loans can be disbursed.

Can I disburse twice?

Current behavior prevents a normal second disbursement because the first disbursement changes loan status to `DISBURSED`, and only `APPROVED` loans can be disbursed.

Can I partially disburse?

Not in the current behavior. The amount must match the approved amount when approved amount exists.

------------------------------------------------------

## 18. Common Errors

Error:

```text
Disbursement request is required
```

Cause:

Request body is missing.

Solution:

Send a valid disbursement request.

Error:

```text
Loan is required
```

Cause:

`loanId` is missing.

Solution:

Provide the approved loan ID.

Error:

```text
Only approved loans can be disbursed
```

Cause:

Loan status is not `APPROVED`.

Solution:

Approve the loan first or verify current status.

Error:

```text
Amount must be greater than 0
```

Cause:

Amount is missing, zero, or negative.

Solution:

Provide a positive amount.

Error:

```text
Disbursement amount must match the approved amount of {approvedAmount}
```

Cause:

Requested disbursement amount differs from approved amount.

Solution:

Use the exact approved amount.

Error:

```text
Disbursed by user is required
```

Cause:

`disbursedById` is missing.

Solution:

Provide the user performing the disbursement.

Error:

```text
Default cash account not found
```

Cause:

No `1010 Cash` account exists and no source account was supplied.

Solution:

Configure default cash account or provide valid `sourceAccountId`.

Error:

```text
First repayment date cannot be before the disbursement date
```

Cause:

Loan's first repayment date is earlier than actual release date.

Solution:

Set first repayment date on or after the disbursement date.

------------------------------------------------------

## 19. Developer Notes

Implementation notes:

- `LoanDisbursementServiceImpl.createDisbursement` is transactional.
- `validateLoanForDisbursement` allows only `APPROVED` loans.
- `validateDisbursementAmount` requires amount to match approved amount when approved amount exists.
- `findSourceAccount` uses request account or default company cash account code `1010`.
- `prepareLoanDatesForDisbursement` calculates first repayment date if missing.
- `prepareLoanDatesForDisbursement` clears existing maturity date before final schedule generation.
- `loanRepaymentScheduleRepository.deleteByLoanId` removes stale schedules.
- `RepaymentScheduleGenerator.generate(loan)` creates final schedule.
- `loan.setMaturityDate(lastSchedule.getDueDate())` sets final maturity.
- `AccountingPostingService.postLoanDisbursement` creates the journal.
- Response includes `accountingJournalId`.

First repayment date calculation:

```text
DAILY      -> releaseDate + 1 day
WEEKLY     -> releaseDate + 1 week
BI_WEEKLY  -> releaseDate + 2 weeks
MONTHLY    -> releaseDate + 1 month
QUARTERLY  -> releaseDate + 3 months
LUMP_SUM   -> releaseDate + loanTermMonths months, or 1 month if term is missing
```

Business Events:

```text
Loan Disbursed
↓
Loan status becomes DISBURSED.

Disbursement Journal Posted
↓
Accounting journal ID is attached to disbursement.

First Repayment Date Calculated
↓
Missing first repayment date is derived from release date and frequency.

Stale Schedule Deleted
↓
Old draft/preview schedules are removed.

Final Schedule Generated
↓
Repayment schedule is generated from actual release-date context.

Maturity Date Set
↓
Loan maturity date becomes last installment due date.
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Loan Disbursed | High | Implemented by `LoanDisbursementServiceImpl.createDisbursement`. |
| Disbursement Journal Posted | High | Implemented by `AccountingPostingService.postLoanDisbursement`. |
| First Repayment Date Calculated | High | Implemented by `prepareLoanDatesForDisbursement`. |
| Stale Schedule Deleted | High | Implemented by `loanRepaymentScheduleRepository.deleteByLoanId`. |
| Final Schedule Generated | High | Implemented by `RepaymentScheduleGenerator.generate`. |
| Maturity Date Set | High | Implemented by setting maturity from last generated schedule. |
| Partial Disbursement | Low | Future feature, not implemented. |
| Disbursement Reversal | Low | Future feature, not implemented. |

AI service boundary:

The AI should describe data access through service ownership:

```text
LoanDisbursementService
↓
LoanDisbursementResponse
↓
LoanService / LoanResponse verification
↓
AI answer
```

It should not describe operational answers as direct SQL execution.

Sample Record:

The following is illustrative training data, not a guaranteed live database result.

```json
{
  "id": 1,
  "loanId": 1,
  "loanNumber": "LN-2026-0001",
  "amount": 450000.00,
  "disbursementDate": "2026-07-01T10:00:00",
  "paymentMethod": "BANK_TRANSFER",
  "sourceAccountId": 10,
  "sourceAccountName": "Cash",
  "accountingJournalId": 25,
  "referenceNumber": "TRF-789012",
  "notes": "First disbursement",
  "disbursedById": 1,
  "disbursedByName": "Jane Admin",
  "createdAt": "2026-07-01T10:00:00"
}
```

AI data quality guidance:

Do not invent disbursement reversal, partial disbursement, or custom multi-tranche behavior. Current behavior expects a single approved-amount disbursement and moves the loan out of `APPROVED`.

------------------------------------------------------

## 20. Future Improvements

Future Feature:

Partial or multiple disbursement policy.

Future Feature:

Disbursement reversal workflow with accounting reversal journals.

Future Feature:

Approval-to-disbursement checklist.

Future Feature:

Disbursement authorization limits by role, branch, payment method, or source account.

Future Feature:

External payment gateway integration.

Future Feature:

Disbursement receipt generation.

Future Feature:

Automated alert when first repayment date conflicts with release date.
