# Repayments

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Repayments |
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

Repayment creation, schedule allocation, loan summary updates, receipt number generation, accounting journal posting, filters, response fields, payment methods, and validation messages are implemented directly in `LoanRepaymentController`, `LoanRepaymentServiceImpl`, `LoanRepayment`, `LoanRepaymentSchedule`, `LoanRepaymentResponse`, `LoanRepaymentMapper`, and `AccountingPostingService`.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/loans/controller/LoanRepaymentController.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/LoanRepaymentServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/LoanRepayment.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/LoanRepaymentSchedule.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/CreateLoanRepaymentRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/LoanRepaymentResponse.java`
- `src/main/java/org/example/iam_charity_backend/loans/mapper/LoanRepaymentMapper.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingPostingService.java`
- `api-doc.md`

## 1. Overview

Repayments record borrower payments against disbursed or active loans.

The repayment service applies money to pending repayment schedule installments, updates paid component amounts, updates schedule status, creates a receipt number, posts accounting, and refreshes loan balances and loan status.

Business objective:

Accurately record collections, reduce outstanding balances, update installment status, and create accounting evidence for money received.

How it fits into the finance system:

Repayments come after loan disbursement and final schedule generation. They directly affect loan monitoring pages such as dues, arrears, no-repayment, principal outstanding, and past maturity.

Status:

Implemented.

------------------------------------------------------

## 2. Business Concepts

Repayment:

A confirmed payment received from a borrower for a loan.

Receipt Number:

A system-generated unique receipt reference created from the receipt number sequence.

Payment Date:

The date the repayment is recorded as received. Defaults to today if omitted.

Amount Paid:

The total payment amount received from the borrower.

Installment:

A repayment schedule row with due date, principal due, interest due, fees due, penalties, paid amounts, and status.

Payment Allocation:

The backend splits `amountPaid` across unpaid schedule components.

Implemented allocation order:

```text
Fees
↓
Penalties
↓
Interest
↓
Principal
```

Pending Installments:

Installments with status `PENDING`, `PARTIAL`, or `OVERDUE`.

Partial Payment:

A payment that pays only part of one or more unpaid installments. The schedule status becomes `PARTIAL`.

Paid Installment:

An installment whose total paid amount reaches its due amount including penalties. The schedule status becomes `PAID`.

Overpayment:

A payment greater than outstanding pending schedule balance. Current backend rejects it.

Received Account:

The cash or bank account receiving the repayment. If omitted, backend uses default cash account code `1010`.

Accounting Journal:

The journal entry created when repayment is posted.

------------------------------------------------------

## 3. Database Mapping

AI usage rule:

The AI assistant must not query the database directly. It should reason through business services, API endpoints, and trusted response DTOs.

Primary tables:

- `loan_repayments`
- `loan_repayment_schedules`
- `loans`
- `journal_entries`
- `journal_entry_lines`

Related tables:

- `users`
- `chart_of_accounts`
- `borrowers`

Backend Business Service:

| Responsibility | Backend Service | Operation |
| -------------- | --------------- | --------- |
| Record repayment | `LoanRepaymentService` | `createRepayment(request)` |
| List/filter repayments | `LoanRepaymentService` | `getRepaymentsWithFilters(...)` |
| List repayments by loan | `LoanRepaymentService` | `getRepaymentsByLoanId(loanId, page, size)` |
| Get one repayment | `LoanRepaymentService` | `getRepaymentById(id)` |
| Delete repayment | `LoanRepaymentService` | `deleteRepayment(id)` |
| Allocate payment to schedules | `LoanRepaymentServiceImpl` | Internal schedule allocation logic |
| Update loan balances | `LoanRepaymentServiceImpl` | `updateLoanSummary(loan, paymentDate)` |
| Post accounting journal | `AccountingPostingService` | `postLoanRepayment(repayment, receivedAccount)` |

Trusted Data Providers:

| AI Need | Backend Endpoint | Trusted Response |
| ------- | ---------------- | ---------------- |
| Record repayment | `POST /api/repayments` | `LoanRepaymentResponse` |
| List repayments | `GET /api/repayments?...` | `PageResponse<LoanRepaymentResponse>` |
| Get repayment | `GET /api/repayments/{id}` | `LoanRepaymentResponse` |
| Delete repayment | `DELETE /api/repayments/{id}` | `ApiResponse<Void>` |
| Verify schedule | `GET /api/loans/{id}/repayment-schedule` | `List<LoanRepaymentScheduleResponse>` |
| Verify loan balances | `GET /api/loans/{id}` | `LoanResponse` |

AI Knowledge Relationship Map:

```text
Disbursed Loan
  |
  v
Repayment Schedule
  |
  v
Repayment Received
  |
  |--> Schedule Allocation
  |--> Receipt Number
  |--> Accounting Journal
  |--> Loan Balance Update
  |--> Monitoring Status Update
```

Business meaning of relationships:

- Disbursement creates the final repayment schedule.
- Repayment applies to unpaid schedule rows.
- Paid schedules reduce arrears and outstanding balances.
- Accounting records cash received and loan components credited.

------------------------------------------------------

## 4. Entity Fields

Entity:

```text
LoanRepayment
```

Database table:

```text
loan_repayments
```

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | Yes | No | Auto-generated | Primary key. | Generated by database. | `1` |
| `loan` | `loan_id` | `Loan FK` | Yes | No | None | Loan receiving payment. | Loan must exist and be `DISBURSED` or `ACTIVE`. | `5` |
| `schedule` | `schedule_id` | `LoanRepaymentSchedule FK` | No | Yes | First affected schedule | Schedule linked to repayment response. | Current service auto-selects first allocated schedule. | `11` |
| `receiptNumber` | `receipt_number` | `String(30)` | Yes | No | Generated | Unique receipt number. | Generated up to 5 attempts. | `RCT-000001` |
| `paymentDate` | `payment_date` | `LocalDate` | Yes | No | Today if omitted | Date payment was received. | Defaults to current date. | `2026-07-15` |
| `amountPaid` | `amount_paid` | `BigDecimal(15,2)` | Yes | No | None | Total payment received. | Required and greater than zero. | `50000.00` |
| `principalPaid` | `principal_paid` | `BigDecimal(15,2)` | Yes | No | `0` | Principal portion allocated by backend. | Calculated from schedule allocation. | `40000.00` |
| `interestPaid` | `interest_paid` | `BigDecimal(15,2)` | Yes | No | `0` | Interest portion allocated by backend. | Calculated from schedule allocation. | `10000.00` |
| `feesPaid` | `fees_paid` | `BigDecimal(15,2)` | No | Yes | `0` | Fee portion allocated by backend. | Calculated from schedule allocation. | `0.00` |
| `penaltyPaid` | `penalty_paid` | `BigDecimal(15,2)` | No | Yes | `0` | Penalty portion allocated by backend. | Calculated from schedule allocation. | `0.00` |
| `paymentMethod` | `payment_method` | `PaymentMethod` | No | Yes | `CASH` | Collection channel. | Defaults to `CASH` if omitted. | `MOBILE_MONEY` |
| `referenceNumber` | `reference_number` | `String(100)` | No | Yes | `null` | External transaction reference. | Optional. | `MOB-123456` |
| `receivedAccount` | `received_account_id` | `ChartOfAccount FK` | No | Yes | Default `1010` | Cash/bank account receiving money. | If supplied, account must exist. If omitted, default cash must exist. | `10` |
| `accountingJournalId` | `accounting_journal_id` | `Long` | No | Yes | `null` until posted | Accounting journal ID. | Set after journal posting. | `26` |
| `receivedBy` | `received_by` | `User FK` | Yes | No | None | User receiving payment. | Required and user must exist. | `1` |
| `notes` | `notes` | `TEXT` | No | Yes | `null` | Optional repayment notes. | Optional. | `July installment` |
| `status` | `status` | `String(20)` | Yes | No | `confirmed` | Repayment record status. | Current create path stores confirmed repayment. | `confirmed` |
| `createdAt` | `created_at` | `LocalDateTime` | Yes | No | Current timestamp | Creation timestamp. | Set by `@PrePersist`. | `2026-07-15T10:00:00` |
| `updatedAt` | `updated_at` | `LocalDateTime` | Yes | No | Current timestamp | Last update timestamp. | Set by `@PrePersist` and `@PreUpdate`. | `2026-07-15T10:00:00` |

Request fields note:

`CreateLoanRepaymentRequest` includes `principalPaid`, `interestPaid`, and `penaltyPaid`, but the current service calculates these values from schedule allocation instead of trusting request component amounts.

Implemented payment methods:

- `CASH`
- `BANK_TRANSFER`
- `MOBILE_MONEY`
- `CHEQUE`
- `CARD`

Implemented schedule statuses:

- `PENDING`
- `PARTIAL`
- `PAID`
- `OVERDUE`
- `FOLLOW_UP_SCHEDULED`

------------------------------------------------------

## 5. Business Workflow

```mermaid
flowchart TD
    A[Borrower pays] --> B[POST /api/repayments]
    B --> C[Validate request]
    C --> D[Lock loan]
    D --> E[Validate loan is DISBURSED or ACTIVE]
    E --> F[Resolve received by user]
    F --> G[Resolve received account or default 1010 Cash]
    G --> H[Load PENDING PARTIAL OVERDUE schedules]
    H --> I[Allocate amount to fees]
    I --> J[Allocate remaining to penalties]
    J --> K[Allocate remaining to interest]
    K --> L[Allocate remaining to principal]
    L --> M[Update schedule paid fields and status]
    M --> N[Reject overpayment if money remains]
    N --> O[Generate receipt number]
    O --> P[Save repayment]
    P --> Q[Post accounting journal]
    Q --> R[Update loan summary balances]
    R --> S[Return repayment response]
```

Business Scenarios:

Scenario 1:

Borrower pays exact installment amount.

Expected Result:

The installment becomes `PAID`, loan paid totals increase, loan balance decreases, and accounting journal is posted.

Scenario 2:

Borrower pays part of an installment.

Expected Result:

The installment becomes `PARTIAL`, paid component fields increase, and remaining amount stays outstanding.

Scenario 3:

Borrower pays more than all pending schedules.

Expected Result:

Backend rejects with `Payment exceeds outstanding loan balance`.

Scenario 4:

Loan is disbursed and receives first payment.

Expected Result:

If at least one installment is paid and loan status is `DISBURSED`, loan status can become `ACTIVE`.

Scenario 5:

All installments are fully paid.

Expected Result:

Loan status becomes `COMPLETED`.

Scenario 6:

User asks why loan remains in arrears after payment.

Expected Result:

AI checks unpaid overdue schedule rows. If old installments are still `PENDING`, `PARTIAL`, or `OVERDUE`, the loan can remain in arrears.

State model:

```text
Disbursed
  |
  v
Active
  |
  v
Completed
```

Schedule payment state model:

```text
Pending / Overdue
  |
  v
Partial
  |
  v
Paid
```

------------------------------------------------------

## 6. Business Rules

Loan eligibility rules:

- Loan must exist.
- Loan must be `DISBURSED` or `ACTIVE`.
- Pending schedules must exist.

Repayment request rules:

- Request is required.
- `loanId` is required.
- `amountPaid` is required and must be greater than zero.
- `receivedById` is required.
- Received-by user must exist.
- Payment date defaults to today if omitted.
- Payment method defaults to `CASH` if omitted.
- Received account defaults to `1010 Cash` if omitted.

Allocation rules:

- Backend loads schedules with status `PENDING`, `PARTIAL`, or `OVERDUE`.
- Payment allocation follows schedule order from repository.
- Allocation order is fees, penalties, interest, principal.
- Schedule paid component fields are incremented.
- Schedule `totalPaid` becomes fees paid + penalty paid + interest paid + principal paid.
- Schedule becomes `PAID` when paid amount reaches due amount including penalties.
- Schedule becomes `PARTIAL` when some amount has been paid but not enough to fully pay.
- Payment date is written to affected schedule rows.
- Overpayment is rejected.

Loan summary rules:

- Loan totals are recalculated from all schedules.
- `loanBalance` becomes remaining principal + remaining interest + remaining fees.
- `principalBalance` becomes remaining principal.
- `interestBalance` becomes remaining interest.
- `totalAmountPaid` becomes sum of schedule total paid.
- `installmentsPaid` counts schedules with status `PAID`.
- `installmentsOutstanding` counts other schedules.
- `lastPaymentDate` is set to payment date.
- If all installments are paid, loan status becomes `COMPLETED`.
- If some installment is paid and status was `DISBURSED`, loan status becomes `ACTIVE`.

Decision Rules:

```text
IF loan status is not DISBURSED or ACTIVE
THEN reject repayment.

IF no pending, partial, or overdue schedules exist
THEN reject repayment.

IF amountPaid <= 0
THEN reject repayment.

IF receivedAccountId is missing
THEN use default Cash account 1010.

IF paymentDate is missing
THEN use today.

IF paymentMethod is missing
THEN use CASH.

IF payment remains after all pending schedules are paid
THEN reject as overpayment.

IF all schedules are PAID
THEN set loan status COMPLETED.

IF at least one schedule is PAID
AND loan status is DISBURSED
THEN set loan status ACTIVE.
```

------------------------------------------------------

## 7. Validation Rules

Backend validation messages:

| Condition | Message |
| --------- | ------- |
| Request is null | `Repayment request is required` |
| Loan ID missing | `Loan is required` |
| Loan not found | `Loan not found` |
| Loan status not eligible | `Loan must be active or disbursed to record repayments` |
| Amount missing or <= 0 | `Amount paid must be greater than 0` |
| Received-by user missing | `Received by user is required` |
| User not found | `User not found` |
| Received account not found | `Received account not found` |
| Default cash account missing | `Default cash account not found` |
| No unpaid schedules | `No pending installments found for this loan` |
| Payment exceeds outstanding balance | `Payment exceeds outstanding loan balance` |
| Receipt generation failed | `Unable to generate a unique receipt number` |
| Repayment not found | `Loan repayment not found` |

Frontend validation:

- Require loan selection.
- Require positive payment amount.
- Require received-by user.
- Show only `DISBURSED` and `ACTIVE` loans for repayment.
- Warn user when amount exceeds outstanding balance.
- Default payment method can be `CASH`.
- Received account can be optional if default cash account is configured.

------------------------------------------------------

## 8. Permissions

Relevant permissions:

- `loans.repayments.view`
- `loans.repayments.create`
- `loans.repayments.post_journal`
- `repayments.records.view`
- `repayments.records.create`

Typical allowed users:

- Cashier
- Accountant
- Loan Officer
- Branch Manager
- Administrator

AI permission guidance:

If user asks to record repayment, require repayment create permission.

If user asks to view repayments, require repayment view permission.

If user asks about accounting impact, require permission to view accounting/journal details if returning journal information.

------------------------------------------------------

## 9. Accounting Impact

Repayment posts an accounting journal.

Implemented accounting interpretation:

```text
Debit: selected received cash/bank account
Credit: 1210 Gross Loans - Principal for principal paid
Credit: 4010 Interest on Loans for interest paid
Credit: 4020 Fee and Commission on Loans for fees paid
Credit: 4030 Penalty on Loans for penalties paid
```

Default received account:

```text
1010 Cash
```

Business meaning:

- Cash or bank increases because money was received.
- Loan principal receivable decreases when principal is paid.
- Interest, fee, and penalty income are recognized through their revenue accounts.

Important rule:

The debit amount equals the sum of positive credited repayment components.

------------------------------------------------------

## 10. API Documentation

### Record Repayment

```http
POST /api/repayments
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "loanId": 1,
  "scheduleId": 1,
  "paymentDate": "2026-07-15",
  "amountPaid": 50000,
  "paymentMethod": "MOBILE_MONEY",
  "receivedAccountId": 10,
  "referenceNumber": "MOB-123456",
  "receivedById": 1,
  "notes": "July installment"
}
```

Successful response:

```json
{
  "success": true,
  "message": "Repayment recorded successfully",
  "data": {
    "id": 1,
    "loanId": 1,
    "loanNumber": "LN-2026-0001",
    "scheduleId": 1,
    "installmentNumber": 1,
    "receiptNumber": "RCT-000001",
    "paymentDate": "2026-07-15",
    "amountPaid": 50000,
    "principalPaid": 40000,
    "interestPaid": 10000,
    "feesPaid": 0,
    "penaltyPaid": 0,
    "paymentMethod": "MOBILE_MONEY",
    "receivedAccountId": 10,
    "receivedAccountName": "Cash",
    "accountingJournalId": 26,
    "referenceNumber": "MOB-123456",
    "receivedById": 1,
    "receivedByName": "Jane Admin",
    "notes": "July installment",
    "createdAt": "2026-07-15T10:00:00",
    "updatedAt": "2026-07-15T10:00:00"
  }
}
```

### List Repayments With Filters

```http
GET /api/repayments?loanId=1&clientId=1&paymentMethod=MOBILE_MONEY&startDate=2026-07-01&endDate=2026-07-31&search=RCT&page=0&size=10
Authorization: Bearer <token>
```

Supported filters:

- `loanId`
- `clientId`
- `paymentMethod`
- `startDate`
- `endDate`
- `search`
- `page`
- `size`

### Get Repayment By ID

```http
GET /api/repayments/{id}
Authorization: Bearer <token>
```

### Delete Repayment

```http
DELETE /api/repayments/{id}
Authorization: Bearer <token>
```

Important implementation note:

The current delete endpoint deletes the repayment record. The service does not implement a full reversal workflow that recalculates schedules, loan balances, or reverses accounting journals.

Related verification endpoint:

```http
GET /api/loans/{id}/repayment-schedule
```

------------------------------------------------------

## 11. AI Tool Mapping

Recommended AI tools:

`recordRepayment(payload)`

Purpose:

Record a borrower payment, allocate it to schedules, post accounting, and update loan summary.

Use when:

The user receives a payment from a borrower.

`getRepayments(filters)`

Purpose:

List repayments by loan, borrower/client, method, date range, or search text.

Use when:

The user asks for repayment history, receipts, or collections.

`getRepayment(repaymentId)`

Purpose:

Retrieve one repayment receipt.

Use when:

The user provides a repayment ID or receipt context.

`getRepaymentSchedule(loanId)`

Purpose:

Verify installment statuses and paid amounts.

Use when:

The user asks which installment was paid or why arrears remain.

`explainRepaymentAllocation(repaymentId)`

Purpose:

Explain how money was split into fees, penalties, interest, and principal.

Use when:

The user asks why principal paid is lower than amount paid.

`explainRepaymentBlocker(loanId, payload)`

Purpose:

Explain why repayment failed.

Use when:

The backend returns a repayment validation error.

`deleteRepayment(repaymentId)`

Purpose:

Delete a repayment record.

Use when:

The user explicitly asks to delete and understands this is not a full reversal workflow.

Status note:

The endpoints are implemented. Tool names are AI business wrappers around existing service operations.

------------------------------------------------------

## 12. Navigation

Frontend routes:

```text
/dashboard/view-repayments
/dashboard/loans/:loanId
```

Navigation context:

If user says:

```text
Open repayments
```

AI should navigate to:

```text
/dashboard/view-repayments
```

If user says:

```text
Open this loan repayment schedule
```

AI should navigate to:

```text
/dashboard/loans/:loanId
```

If user asks why arrears remain after payment, AI should retrieve schedule and repayment data before navigating.

------------------------------------------------------

## 13. Example User Questions

1. How do I record a repayment?
2. Record payment for this loan.
3. Show repayments for loan 1.
4. Show repayments for Jean.
5. Show repayments made by mobile money.
6. Show repayments for July.
7. What is the receipt number?
8. Who received this repayment?
9. Which account received the money?
10. Does repayment post accounting?
11. Which account is debited during repayment?
12. Which accounts are credited during repayment?
13. Why is principal paid less than amount paid?
14. How is repayment allocated?
15. Why did fees get paid first?
16. Why is this installment partial?
17. Why is this loan still in arrears?
18. What is the remaining balance?
19. How many installments are paid?
20. How many installments are outstanding?
21. Why did loan become active after repayment?
22. Why did loan become completed?
23. Can I pay more than outstanding balance?
24. Why was overpayment rejected?
25. What happens if payment date is missing?
26. What happens if payment method is missing?
27. What happens if received account is missing?
28. Can I delete a repayment?
29. Does delete reverse accounting?
30. What is default cash account?
31. Can I pay by card?
32. Can I pay by cheque?
33. What schedules are eligible for repayment?
34. Why are no pending installments found?
35. Show repayment receipt.

------------------------------------------------------

## 14. AI Reasoning Guide

When the user asks to record a repayment:

1. Retrieve the loan.
2. Confirm loan status is `DISBURSED` or `ACTIVE`.
3. Retrieve repayment schedule.
4. Confirm pending, partial, or overdue schedules exist.
5. Confirm payment amount is positive.
6. Confirm received-by user.
7. Resolve received account or default `1010 Cash`.
8. Record repayment.
9. Explain allocation across fees, penalties, interest, and principal.
10. Confirm accounting journal ID.
11. Retrieve loan if user asks for updated balances.

When the user asks why arrears remain:

1. Retrieve repayment history.
2. Retrieve schedule.
3. Identify unpaid overdue schedule rows.
4. Compare due amounts with paid amounts.
5. Explain remaining overdue principal, interest, fees, or penalties.

When the user asks about accounting:

1. Retrieve repayment.
2. Read component paid amounts.
3. Explain debit to received account.
4. Explain credits to principal, interest, fee, and penalty accounts.

AI Explanation Rules:

If user asks:

```text
Why did my payment go to penalty before principal?
```

AI should answer:

```text
The implemented allocation order is fees, penalties, interest, then principal. Principal receives what remains after earlier components are paid.
```

If user asks:

```text
Why was overpayment rejected?
```

AI should answer:

```text
The current backend rejects payments greater than outstanding pending schedule balance. Overpayment handling is not implemented yet.
```

AI Response Templates:

Template:

```text
Repayment Receipt Summary
```

Response structure:

```text
Receipt Number:
Loan Number:
Borrower:
Payment Date:
Amount Paid:
Payment Method:
Received Account:
Principal Paid:
Interest Paid:
Fees Paid:
Penalty Paid:
Accounting Journal:
Received By:
```

Template:

```text
Repayment Allocation Explanation
```

Response structure:

```text
Amount Paid:
Fees Paid:
Penalties Paid:
Interest Paid:
Principal Paid:
Allocation Order:
Affected Installment:
Schedule Status:
Remaining Balance:
```

Template:

```text
Repayment Blocker Explanation
```

Response structure:

```text
Loan:
Loan Status:
Amount Paid:
Pending Schedules:
Received By:
Received Account:
Backend Rule:
Resolution:
```

Template:

```text
Arrears After Repayment Explanation
```

Response structure:

```text
Loan:
Latest Repayment:
Oldest Unpaid Due Date:
Unpaid Installments:
Overdue Principal:
Overdue Interest:
Overdue Fees:
Overdue Penalties:
Reason Arrears Remain:
```

------------------------------------------------------

## 15. Related Modules

Related modules:

- Loan Disbursement
- Repayment Schedules
- Loan Dues
- Loans In Arrears
- Past Maturity
- Principal Outstanding
- Accounting
- Chart of Accounts
- Collection Sheets

Relationship to other modules:

Loan Disbursement:

Creates the final schedule that repayments pay against.

Loan Dues:

Shows installments due today or within selected date range.

Loans In Arrears:

Shows installments whose due date has passed and remain unpaid.

Past Maturity:

Shows loans whose term ended and still have outstanding money.

Accounting:

Repayment posts cash debit and credits loan/income accounts.

------------------------------------------------------

## 16. Keywords

Keywords:

- repayment
- payment
- loan payment
- receipt
- receipt number
- amount paid
- payment date
- payment method
- principal paid
- interest paid
- fees paid
- penalty paid
- received account
- cash receipt
- installment paid
- partial payment
- overpayment
- loan balance
- arrears
- overdue installment
- accounting journal

Synonyms:

- Collection
- Loan collection
- Borrower payment
- Installment payment
- Cash collection
- Payment receipt
- Loan receipt
- Pay installment
- Clear arrears

------------------------------------------------------

## 17. FAQs

Does repayment post accounting?

Yes. It debits the received cash/bank account and credits principal, interest, fees, and penalties according to allocated amounts.

Does repayment update the schedule?

Yes. It updates paid fields and schedule status.

What is the allocation order?

Fees, penalties, interest, then principal.

Can a repayment be recorded before disbursement?

No. Loan must be `DISBURSED` or `ACTIVE`.

What happens if payment method is missing?

It defaults to `CASH`.

What happens if received account is missing?

It defaults to `1010 Cash`.

Can the borrower overpay?

Not in the current implementation. Overpayment is rejected.

Does delete repayment reverse the journal?

No full reversal workflow is implemented in the current service.

------------------------------------------------------

## 18. Common Errors

Error:

```text
Repayment request is required
```

Cause:

Request body is missing.

Solution:

Send a valid repayment request.

Error:

```text
Loan is required
```

Cause:

`loanId` is missing.

Solution:

Provide the loan ID.

Error:

```text
Loan must be active or disbursed to record repayments
```

Cause:

Loan is not yet disbursed/active or is already completed/rejected.

Solution:

Only record repayments for `DISBURSED` or `ACTIVE` loans.

Error:

```text
Amount paid must be greater than 0
```

Cause:

Payment amount is missing, zero, or negative.

Solution:

Provide a positive payment amount.

Error:

```text
No pending installments found for this loan
```

Cause:

There are no schedules with `PENDING`, `PARTIAL`, or `OVERDUE` status.

Solution:

Verify loan schedule and loan status. The loan may already be fully paid or schedule may not exist.

Error:

```text
Payment exceeds outstanding loan balance
```

Cause:

Payment is larger than unpaid pending schedule amounts.

Solution:

Reduce payment amount to outstanding balance.

Error:

```text
Default cash account not found
```

Cause:

Received account was omitted and default cash account `1010` is missing.

Solution:

Configure `1010 Cash` or provide a valid received account.

------------------------------------------------------

## 19. Developer Notes

Implementation notes:

- `LoanRepaymentServiceImpl.createRepayment` locks the loan using `findByIdWithLock`.
- Repayment allows loan statuses `DISBURSED` and `ACTIVE`.
- Pending schedule statuses are `PENDING`, `PARTIAL`, and `OVERDUE`.
- Allocation order is fees, penalties, interest, principal.
- `scheduleId` from request is not currently used to restrict allocation to one schedule.
- Request component fields are not trusted for allocation; service computes components.
- Receipt number is generated through `NumberSequenceService.RECEIPT_SEQUENCE`.
- Repayment is saved, then accounting journal is posted, then `accountingJournalId` is saved.
- `updateLoanSummary` recalculates balances from all schedules.
- Delete currently deletes the repayment record without full reversal logic.

Business Events:

```text
Repayment Recorded
↓
Payment is saved with generated receipt number.

Payment Allocated
↓
Amount is split to fees, penalties, interest, and principal.

Schedule Updated
↓
Paid fields and schedule status change.

Repayment Journal Posted
↓
Accounting journal ID is attached to repayment.

Loan Summary Updated
↓
Balances, paid totals, installment counts, last payment date, and status are refreshed.

Loan Completed
↓
All schedules are paid.
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Repayment Recorded | High | Implemented by `LoanRepaymentServiceImpl.createRepayment`. |
| Payment Allocated | High | Implemented in schedule allocation loop. |
| Schedule Updated | High | Implemented by updating paid fields and status. |
| Repayment Journal Posted | High | Implemented by `AccountingPostingService.postLoanRepayment`. |
| Loan Summary Updated | High | Implemented by `updateLoanSummary`. |
| Loan Completed | High | Implemented when outstanding installments equal zero. |
| Repayment Reversal | Low | Future feature, not implemented. |
| Configurable Allocation Order | Low | Future feature, not implemented. |

AI service boundary:

The AI should describe data access through service ownership:

```text
LoanRepaymentService
↓
LoanRepaymentResponse
↓
LoanService / Schedule verification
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
  "scheduleId": 1,
  "installmentNumber": 1,
  "receiptNumber": "RCT-000001",
  "paymentDate": "2026-07-15",
  "amountPaid": 50000.00,
  "principalPaid": 40000.00,
  "interestPaid": 10000.00,
  "feesPaid": 0.00,
  "penaltyPaid": 0.00,
  "paymentMethod": "MOBILE_MONEY",
  "receivedAccountId": 10,
  "receivedAccountName": "Cash",
  "accountingJournalId": 26,
  "referenceNumber": "MOB-123456",
  "receivedById": 1,
  "receivedByName": "Jane Admin",
  "notes": "July installment"
}
```

AI data quality guidance:

Do not invent repayment reversal, overpayment handling, or user-controlled allocation order. Current behavior auto-allocates `amountPaid` using fixed backend logic.

------------------------------------------------------

## 20. Future Improvements

Future Feature:

Repayment reversal workflow that reverses schedule allocation, loan balances, and accounting journals.

Future Feature:

Configurable allocation order by product or institution policy.

Future Feature:

Overpayment handling and borrower credit balance.

Future Feature:

Receipt PDF generation.

Future Feature:

Bulk import from bank/mobile money statement.

Future Feature:

Payment matching and automatic reconciliation.

Future Feature:

Dedicated endpoint to preview allocation before posting repayment.
