# Loan Applications

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Loan Applications |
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

Loan draft creation, update, submission, delete eligibility, response fields, workflow status changes, validation messages, and API endpoints are implemented directly in `LoanController`, `LoanServiceImpl`, `Loan`, request DTOs, response DTOs, and `api-doc.md`. Final disbursement schedule and final maturity-date generation belong to the disbursement workflow and are documented as related behavior, not as create-time loan application behavior.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/loans/entity/Loan.java`
- `src/main/java/org/example/iam_charity_backend/loans/controller/LoanController.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/LoanServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/CreateLoanRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/UpdateLoanRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/LoanStatusActionRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/LoanResponse.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/LoanTermsResponse.java`
- `src/main/java/org/example/iam_charity_backend/loans/mapper/LoanMapper.java`
- `api-doc.md`

## 1. Overview

Loan Applications manage the pre-disbursement loan record.

The backend supports saving a loan as a draft, editing it while it is still editable, submitting it for approval, returning it for correction, rejecting it, and deleting eligible application records.

Business objective:

Allow staff to capture borrower, branch, product, amount, purpose, economic sector, interest, term, repayment frequency, loan officer, first repayment preference, and notes while preserving a controlled approval workflow.

How it fits into the finance system:

Loan Applications are the entry point for lending. They do not release money and do not post accounting entries. Accounting starts later through disbursement, repayment, penalties, expenses, depreciation, and journal workflows.

Status:

Implemented.

------------------------------------------------------

## 2. Business Concepts

Loan Application:

A loan record before disbursement. In this backend, `POST /api/loans` creates a `DRAFT` loan application.

Draft:

The initial editable status. Draft validation is intentionally relaxed so incomplete applications can be saved.

Returned:

A loan that was sent back from the approval queue for correction. Returned loans are editable.

Pending Approval:

The status after a loan is submitted for review. The backend status is `PENDING_APPROVAL`.

Legacy Pending:

The backend also accepts legacy `PENDING` loans during submission compatibility logic.

Loan Number:

A system-generated loan identifier created by the number sequence service. The preview endpoint shows the next number without consuming it.

Loan Account:

A system-generated loan account reference based on the loan number.

Borrower:

The person or business requesting the loan.

Loan Product:

The product policy selected for the loan. Submission requires an active product and validates amount and term against product limits.

Loan Officer:

The officer responsible for the loan application.

First Repayment Date:

An optional date captured on the loan. Final schedule behavior depends on the disbursement workflow.

Maturity Date:

The final maturity date should come from the actual disbursement schedule. It is not trusted as a create-time loan application field in the current workflow.

Final Repayment Schedule:

The official schedule generated after disbursement. Schedule endpoints return an empty list for loans that do not yet have final schedule status.

------------------------------------------------------

## 3. Database Mapping

AI usage rule:

The AI assistant must not query the database directly. It should reason through business services, API endpoints, and trusted response DTOs.

Primary table:

- `loans`

Related tables:

- `borrowers`
- `branches`
- `loan_products`
- `loan_officers`
- `users`
- `disbursers`
- `loan_approval_history`
- `loan_repayment_schedules`
- `loan_disbursements`
- `loan_repayments`

Backend Business Service:

| Responsibility | Backend Service | Operation |
| -------------- | --------------- | --------- |
| Create draft loan | `LoanService` | `createLoan(request)` |
| Preview next loan number | `LoanService` | `getNextLoanNumber(borrowerId, branchId, loanOfficerId)` |
| List loans | `LoanService` | `getAllLoans(page, size)` |
| Get loan details | `LoanService` | `getLoanById(id)` |
| Get loan terms | `LoanService` | `getLoanTerms(id)` |
| Update editable loan | `LoanService` | `updateLoan(id, request)` |
| Delete eligible loan | `LoanService` | `deleteLoan(id)` |
| Submit loan for review | `LoanService` | `submitLoanForReview(id, request)` |
| Read approval history | `LoanService` | `getApprovalHistory(id, page, size)` |
| Read final repayment schedules | `LoanService` | `getRepaymentSchedules(id)` |
| Read disbursements | `LoanDisbursementService` | `getDisbursementsByLoanId(id)` |

Trusted Data Providers:

| AI Need | Backend Endpoint | Trusted Response |
| ------- | ---------------- | ---------------- |
| Preview next loan number | `GET /api/loans/next-loan-number` | `NextLoanNumberResponse` |
| Create draft application | `POST /api/loans` | `LoanResponse` |
| List loans | `GET /api/loans?page=0&size=10` | `PageResponse<LoanResponse>` |
| Get loan details | `GET /api/loans/{id}` | `LoanResponse` |
| Get loan terms | `GET /api/loans/{id}/terms` | `LoanTermsResponse` |
| Update loan | `PUT /api/loans/{id}` | `LoanResponse` |
| Delete loan | `DELETE /api/loans/{id}` | `ApiResponse<Void>` |
| Submit loan | `POST /api/loans/{id}/submit` | `LoanResponse` |
| Approval history | `GET /api/loans/{id}/approval-history` | `PageResponse<LoanApprovalHistoryResponse>` |
| Repayment schedule | `GET /api/loans/{id}/repayment-schedule` | `List<LoanRepaymentScheduleResponse>` |

AI Knowledge Relationship Map:

```text
Borrower
  |
  v
Loan Application Draft
  |
  v
Submit for Review
  |
  v
Pending Approval
  |
  v
Approval / Return / Rejection
  |
  v
Disbursement
  |
  v
Repayment Schedule and Accounting
```

Business meaning of relationships:

- Borrowers request loans.
- Branches own loans.
- Loan products define policy.
- Loan officers manage applications.
- Users submit, approve, reject, or return loans.
- Disbursers release approved loans later.
- Repayment schedules are final only after disbursement.

------------------------------------------------------

## 4. Entity Fields

Entity:

```text
Loan
```

Database table:

```text
loans
```

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | Yes | No | Auto-generated | Primary key. | Generated by database. | `1` |
| `branch` | `branch_id` | `Branch FK` | Yes | No | None | Owning branch. | Required on create and before submit. | `1` |
| `borrower` | `borrower_id` | `Borrower FK` | Yes | No | None | Borrower receiving loan. | Required on create and before submit. | `1` |
| `loanProduct` | `loan_product_id` | `LoanProduct FK` | No | Yes | `null` | Product policy selected for the loan. | Optional for draft, required and active before submit. | `1` |
| `loanNumber` | `loan_number` | `String(30)` | Yes | No | Generated | Unique loan number. | System-managed. | `1000002` |
| `loanAccount` | `loan_account` | `String(30)` | Yes | No | Generated | Unique account reference. | System-managed and unique. | `LA-1000002` |
| `loanPurpose` | `loan_purpose` | `TEXT` | No | Yes | `null` | Purpose of loan. | Required before submit. | `Purchase business inventory` |
| `economicSector` | `economic_sector` | `Enum/String(30)` | Yes | No | `OTHER` | Borrower's economic activity sector. | Defaults to `OTHER` if omitted. | `TRADE` |
| `appliedAmount` | `applied_amount` | `BigDecimal(15,2)` | No | Yes | `null` | Requested loan amount. | Optional for draft, positive if provided, required before submit. | `500000.00` |
| `approvedAmount` | `approved_amount` | `BigDecimal(15,2)` | No | Yes | `null` | Amount approved by approver. | Positive if provided. Usually set during approval. | `500000.00` |
| `disbursedAmount` | `disbursed_amount` | `BigDecimal(15,2)` | No | Yes | `null` | Released amount. | Positive if provided on update; normally set by disbursement. | `500000.00` |
| `interestRate` | `interest_rate` | `BigDecimal(5,2)` | No | Yes | `null` | Loan interest rate. | Optional for draft, positive if provided, required before submit. | `12.50` |
| `interestRateMethod` | `interest_rate_method` | `Enum/String(40)` | Yes | No | `REDUCING_BALANCE_EQUAL_INSTALLMENTS` | Interest calculation method. | Required before submit. | `REDUCING_BALANCE_EQUAL_INSTALLMENTS` |
| `currency` | `currency` | `String(3)` | No | Yes | `RWF` | Loan currency. | Uses default if blank on create. | `RWF` |
| `loanTermMonths` | `loan_term_months` | `Integer` | No | Yes | `null` | Loan term in months. | Optional for draft, positive if provided, required before submit. | `12` |
| `maturityDate` | `maturity_date` | `LocalDate` | No | Yes | `null` | Final maturity date. | Should be calculated from actual disbursement schedule. | `2027-07-07` |
| `repaymentFrequency` | `repayment_frequency` | `Enum/String(20)` | Yes | No | `MONTHLY` | Repayment cycle. | Required before submit. | `MONTHLY` |
| `status` | `status` | `Enum/String(30)` | Yes | No | `DRAFT` | Workflow status. | Status changes must use workflow endpoints. | `DRAFT` |
| `loanOfficer` | `loan_officer_id` | `LoanOfficer FK` | No | Yes | `null` | Responsible loan officer. | Required before submit. | `1` |
| `approvedBy` | `approved_by` | `User FK` | No | Yes | `null` | User who approved loan. | Set by approval workflow. | `2` |
| `submittedBy` | `submitted_by` | `User FK` | No | Yes | `null` | User who submitted loan. | Set by submit workflow. | `1` |
| `disbursedBy` | `disbursed_by` | `Disburser FK` | No | Yes | `null` | Disburser/source used for release. | Normally set by disbursement workflow. | `1` |
| `returnedBy` | `returned_by` | `User FK` | No | Yes | `null` | User who returned loan. | Set by return workflow. | `2` |
| `applicationDate` | `application_date` | `LocalDateTime` | Yes | No | Current timestamp | Application timestamp. | Set at create if absent. | `2026-08-04T10:15:30` |
| `approvalDate` | `approval_date` | `LocalDateTime` | No | Yes | `null` | Approval timestamp. | Set by approval workflow. | `2026-08-05T09:00:00` |
| `submittedAt` | `submitted_at` | `LocalDateTime` | No | Yes | `null` | Submission timestamp. | Set by submit workflow. | `2026-08-04T11:00:00` |
| `disbursementDate` | `disbursement_date` | `LocalDateTime` | No | Yes | `null` | Release timestamp. | Set by disbursement workflow. | `2026-08-06T14:00:00` |
| `returnedAt` | `returned_at` | `LocalDateTime` | No | Yes | `null` | Return timestamp. | Set by return workflow. | `2026-08-04T16:00:00` |
| `firstRepaymentDate` | `first_repayment_date` | `LocalDate` | No | Yes | `null` | Preferred or recorded first repayment date. | Maturity cannot be before first repayment date. | `2026-09-06` |
| `lastPaymentDate` | `last_payment_date` | `LocalDate` | No | Yes | `null` | Last repayment date. | Normally updated by repayment workflow. | `2026-10-06` |
| `loanBalance` | `loan_balance` | `BigDecimal(15,2)` | No | Yes | `null` | Outstanding balance. | Managed by disbursement/repayment workflows. | `450000.00` |
| `totalAmountPaid` | `total_amount_paid` | `BigDecimal(15,2)` | No | Yes | `0` | Total repaid. | Managed by repayment workflow. | `50000.00` |
| `principalBalance` | `principal_balance` | `BigDecimal(15,2)` | No | Yes | `null` | Outstanding principal. | Managed by disbursement/repayment workflows. | `400000.00` |
| `interestBalance` | `interest_balance` | `BigDecimal(15,2)` | No | Yes | `null` | Outstanding interest. | Managed by schedule/repayment workflows. | `50000.00` |
| `installmentsPaid` | `installments_paid` | `Integer` | Yes | No | `0` | Paid installment count. | Managed by repayment workflow. | `1` |
| `installmentsOutstanding` | `installments_outstanding` | `Integer` | Yes | No | `0` | Outstanding installment count. | Managed by schedule/repayment workflow. | `11` |
| `notes` | `notes` | `TEXT` | No | Yes | `null` | Internal notes. | Optional. | `First loan application` |
| `returnReason` | `return_reason` | `TEXT` | No | Yes | `null` | Reason for return. | Required when returning for correction. | `Missing collateral details` |
| `createdAt` | `created_at` | `LocalDateTime` | Yes | No | Current timestamp | Creation timestamp. | Set by `@PrePersist`. | `2026-08-04T10:15:30` |
| `updatedAt` | `updated_at` | `LocalDateTime` | Yes | No | Current timestamp | Last update timestamp. | Set by `@PreUpdate`. | `2026-08-04T10:20:30` |

Implemented loan statuses:

- `DRAFT`
- `PENDING`
- `PENDING_APPROVAL`
- `UNDER_REVIEW`
- `RETURNED`
- `APPROVED`
- `DISBURSED`
- `ACTIVE`
- `COMPLETED`
- `DEFAULTED`
- `REJECTED`
- `WRITTEN_OFF`

Implemented economic sectors:

- `AGRICULTURE`
- `MANUFACTURING`
- `TRADE`
- `SERVICES`
- `TRANSPORT`
- `CONSTRUCTION`
- `EDUCATION`
- `HEALTH`
- `OTHER`

------------------------------------------------------

## 5. Business Workflow

```mermaid
stateDiagram-v2
    [*] --> DRAFT: POST /api/loans
    DRAFT --> DRAFT: PUT /api/loans/{id}
    DRAFT --> PENDING_APPROVAL: POST /api/loans/{id}/submit
    RETURNED --> RETURNED: PUT /api/loans/{id}
    RETURNED --> PENDING_APPROVAL: POST /api/loans/{id}/submit
    PENDING --> PENDING_APPROVAL: POST /api/loans/{id}/submit legacy compatibility
    PENDING_APPROVAL --> APPROVED: POST /api/loans/{id}/approve
    PENDING_APPROVAL --> RETURNED: POST /api/loans/{id}/return
    PENDING_APPROVAL --> REJECTED: POST /api/loans/{id}/reject
    APPROVED --> DISBURSED: Disbursement workflow
```

Business Scenarios:

Scenario 1:

Loan officer creates an incomplete draft.

Steps:

1. Capture borrower and branch.
2. Save draft with partial information.
3. Continue collecting missing loan details later.

Expected Result:

The backend saves the loan as `DRAFT` if positive numeric values are valid.

Scenario 2:

Loan officer submits a complete application.

Steps:

1. Save or update draft.
2. Ensure borrower, branch, active product, officer, purpose, amount, interest rate, term, interest method, and repayment frequency exist.
3. Call submit endpoint.

Expected Result:

Loan moves to `PENDING_APPROVAL`, submit metadata is recorded, and approval history receives a `SUBMITTED` entry.

Scenario 3:

Approver returns a loan for correction.

Steps:

1. Loan is in `PENDING_APPROVAL`.
2. Approver provides return reason.
3. Backend sets status to `RETURNED`.

Expected Result:

Loan can be edited again.

Scenario 4:

User asks why schedule is missing before disbursement.

Expected Result:

AI explains that final schedules are generated after disbursement from the actual release date. Draft, pending approval, returned, approved, and rejected loans return an empty schedule list.

Scenario 5:

User tries to delete an approved loan.

Expected Result:

Backend rejects deletion because only `DRAFT`, `RETURNED`, or `REJECTED` loans can be hard deleted.

State model:

```text
Draft
  |
  v
Pending Approval
  |        \
  |         v
  |       Returned
  |         |
  |         v
  |       Pending Approval
  |
  v
Approved
  |
  v
Disbursed
```

------------------------------------------------------

## 6. Business Rules

Application creation rules:

- `POST /api/loans` always saves a loan as `DRAFT`.
- Loan number is generated by the backend.
- Loan account is generated by the backend from the loan number.
- Draft validation is relaxed.
- Numeric fields are rejected if they are zero or negative.
- Loan product is optional for draft creation.
- If a product is supplied during draft creation, product active status and amount/term limits are validated.
- Final maturity date should not be trusted at create time.

Update rules:

- Only `DRAFT` and `RETURNED` loans can be edited.
- Update request must not be null.
- Numeric fields must be positive when supplied.
- Status cannot be changed through `PUT /api/loans/{id}`.
- Workflow endpoints must be used for status changes.
- If a product is selected, product active status and amount/term limits are validated.

Submit rules:

- Only `DRAFT`, `RETURNED`, and legacy `PENDING` loans can be submitted.
- Submission moves the loan to `PENDING_APPROVAL`.
- Submission records `submittedBy` and `submittedAt`.
- Submission clears previous return metadata.
- Submission creates approval history with action `SUBMITTED`.
- Submission does not create accounting entries.
- Submission does not release money.

Delete rules:

- Only `DRAFT`, `RETURNED`, or `REJECTED` loans can be deleted.
- Loans with disbursement records cannot be deleted.
- Loans with repayment records cannot be deleted.
- Delete is hard delete for eligible application records.
- Dependent application data is removed before loan deletion.

Decision Rules:

```text
IF user creates a loan
THEN status becomes DRAFT.

IF user edits a loan
AND status is not DRAFT or RETURNED
THEN reject edit.

IF update request includes status
THEN reject and tell user to use workflow endpoints.

IF user submits a loan
AND status is DRAFT, RETURNED, or PENDING
THEN run full submission validation.

IF required submission field is missing
THEN reject submission with the specific backend message.

IF loan product is inactive
THEN reject submission.

IF applied amount is outside product limits
THEN reject submission.

IF loan term is outside product limits
THEN reject submission.

IF loan is DRAFT, RETURNED, or REJECTED
AND has no disbursement or repayment records
THEN loan can be deleted.

IF loan is APPROVED, DISBURSED, ACTIVE, COMPLETED, DEFAULTED, WRITTEN_OFF, or PENDING_APPROVAL
THEN hard delete is not allowed.
```

------------------------------------------------------

## 7. Validation Rules

Create draft validation messages:

| Condition | Message |
| --------- | ------- |
| Request is null | `Loan request is required` |
| Branch ID is null | `Branch is required` |
| Branch ID not found | `Branch not found` |
| Borrower ID is null | `Borrower is required` |
| Borrower ID not found | `Borrower not found` |
| Loan officer ID not found | `Loan officer not found` |
| Disburser ID not found | `Disburser not found` |
| Applied amount <= 0 | `Applied amount must be greater than 0` |
| Approved amount <= 0 | `Approved amount must be greater than 0` |
| Interest rate <= 0 | `Interest rate must be greater than 0` |
| Loan term <= 0 | `Loan term must be greater than 0` |
| Loan account collision | `Loan account already exists` |

Update validation messages:

| Condition | Message |
| --------- | ------- |
| Request is null | `Loan request is required` |
| Non-editable status | `Only draft or returned loans can be edited` |
| Status supplied in update request | `Use workflow endpoints to change loan status` |
| Disbursed amount <= 0 | `Disbursed amount must be greater than 0` |

Submission validation messages:

| Condition | Message |
| --------- | ------- |
| Already submitted or not eligible | `This loan has already been submitted` |
| Missing branch | `Branch is required before submitting a loan` |
| Missing borrower | `Borrower is required before submitting a loan` |
| Missing product | `Active loan product is required before submitting a loan` |
| Missing loan officer | `Loan officer is required before submitting a loan` |
| Missing purpose | `Loan purpose is required before submitting a loan` |
| Missing applied amount | `Applied amount is required before submitting a loan` |
| Missing interest rate | `Interest rate is required before submitting a loan` |
| Missing loan term | `Loan term is required before submitting a loan` |
| Missing interest method | `Interest method is required before submitting a loan` |
| Missing repayment frequency | `Repayment frequency is required before submitting a loan` |
| Inactive product | `Loan product is inactive` |
| Amount outside product limits | `Applied amount is outside loan product limits` |
| Term outside product limits | `Loan term is outside loan product limits` |
| Maturity before first repayment | `Loan maturity date cannot be before the first repayment date` |

Delete validation messages:

| Condition | Message |
| --------- | ------- |
| Status not deletable | `Only draft, returned, or rejected loans can be deleted` |
| Has disbursement records | `Loan cannot be deleted because it has disbursement records` |
| Has repayment records | `Loan cannot be deleted because it has repayment records` |

Frontend validation:

- Allow saving incomplete drafts.
- Prevent zero and negative numeric values.
- Require full submission fields before calling submit.
- Do not send custom `loanNumber` or `loanAccount`.
- Do not use edit endpoint for status transitions.
- Hide final repayment schedule until disbursement creates it.

------------------------------------------------------

## 8. Permissions

Relevant permissions:

- `loans.applications.create`
- `loans.applications.submit`
- `loans.applications.copy`
- `loans.records.view`
- `loans.records.update`
- `loans.records.delete`
- `loans.details.view`

Typical allowed users:

- Loan Officer
- Credit Manager
- Branch Manager
- Administrator

AI permission guidance:

If the user asks to create a loan, require create permission.

If the user asks to submit a loan, require submit permission.

If the user asks to edit a loan, require update permission and confirm the loan is editable.

If the user asks to delete a loan, require delete permission and verify status plus disbursement/repayment constraints.

------------------------------------------------------

## 9. Accounting Impact

No journal entry is posted when a loan is created, edited, submitted, returned, rejected, or deleted as an application record.

Accounting starts later:

- Loan disbursement posts loan receivable and cash/source movement.
- Repayments post cash, principal, interest, penalties, and related accounts.
- Penalties can generate receivables or income depending on implemented penalty accounting.

Important rule:

Loan Application is workflow and credit policy capture. It is not money movement.

------------------------------------------------------

## 10. API Documentation

### Preview Next Loan Number

```http
GET /api/loans/next-loan-number?borrowerId=1&branchId=1&loanOfficerId=1
Authorization: Bearer <token>
```

Response:

```json
{
  "success": true,
  "message": "Next loan number retrieved successfully",
  "data": {
    "loanNumber": "1000000"
  }
}
```

Important behavior:

The preview does not consume the number. The final number is generated again during `POST /api/loans`.

### Create Loan Application

```http
POST /api/loans
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "branchId": 1,
  "borrowerId": 1,
  "loanProductId": 1,
  "loanPurpose": "Purchase business inventory",
  "economicSector": "TRADE",
  "appliedAmount": 500000,
  "interestRate": 12.5,
  "interestRateMethod": "REDUCING_BALANCE_EQUAL_INSTALLMENTS",
  "currency": "RWF",
  "loanTermMonths": 12,
  "repaymentFrequency": "MONTHLY",
  "loanOfficerId": 1,
  "firstRepaymentDate": "2026-09-06",
  "notes": "First loan application"
}
```

Successful response shape:

```json
{
  "success": true,
  "message": "Loan application created successfully",
  "data": {
    "id": 1,
    "branchId": 1,
    "borrowerId": 1,
    "borrowerName": "Jean Ndayisaba",
    "borrowerClientNumber": "CL-0001",
    "loanProductId": 1,
    "loanProductName": "Small Business Loan",
    "loanNumber": "1000002",
    "loanAccount": "LA-1000002",
    "loanPurpose": "Purchase business inventory",
    "economicSector": "TRADE",
    "appliedAmount": 500000.00,
    "interestRate": 12.50,
    "interestRateMethod": "REDUCING_BALANCE_EQUAL_INSTALLMENTS",
    "currency": "RWF",
    "loanTermMonths": 12,
    "repaymentFrequency": "MONTHLY",
    "status": "DRAFT"
  }
}
```

### Loan CRUD

```http
GET /api/loans?page=0&size=10
GET /api/loans/{id}
GET /api/loans/{id}/terms
PUT /api/loans/{id}
DELETE /api/loans/{id}
Authorization: Bearer <token>
```

### Submit Loan For Review

```http
POST /api/loans/{id}/submit
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "performedById": 1,
  "remarks": "Application documents checked"
}
```

Successful behavior:

- Loan changes to `PENDING_APPROVAL`.
- `submittedBy` is set.
- `submittedAt` is set.
- Previous return metadata is cleared.
- Approval history receives `SUBMITTED`.

### Approval History

```http
GET /api/loans/{id}/approval-history?page=0&size=10
Authorization: Bearer <token>
```

### Final Repayment Schedule

```http
GET /api/loans/{id}/repayment-schedule
Authorization: Bearer <token>
```

Important behavior:

Returns an empty list before final schedule statuses:

- `DRAFT`
- `PENDING_APPROVAL`
- `RETURNED`
- `APPROVED`
- `REJECTED`

------------------------------------------------------

## 11. AI Tool Mapping

Recommended AI tools:

`previewNextLoanNumber(borrowerId, branchId, loanOfficerId)`

Purpose:

Show the next loan number for the Add Loan form without consuming it.

Use when:

The user starts creating a loan and wants the preview number.

`createLoanDraft(payload)`

Purpose:

Create a draft loan application.

Use when:

The user wants to save a new application, even if it is not ready for approval yet.

`updateLoanDraft(loanId, payload)`

Purpose:

Update an editable `DRAFT` or `RETURNED` loan.

Use when:

The user asks to correct or complete a draft or returned loan.

`submitLoanForReview(loanId, performedById, remarks)`

Purpose:

Move a complete loan application into the approval queue.

Use when:

The user says submit, send for approval, or review this application.

`getLoan(loanId)`

Purpose:

Retrieve full loan details and borrower summary fields.

Use when:

The user asks for loan details, loan status, borrower information in the loan header, or workflow status.

`getLoanTerms(loanId)`

Purpose:

Retrieve loan terms tab data.

Use when:

The user asks about loan terms, release date, interest method, principal amount, repayment cycle, or status history.

`deleteLoanApplication(loanId)`

Purpose:

Delete an eligible application record.

Use when:

The user explicitly asks to delete and the loan is `DRAFT`, `RETURNED`, or `REJECTED` with no disbursement or repayment records.

`explainLoanSubmissionBlocker(loanId)`

Purpose:

Explain why a loan cannot be submitted.

Use when:

The user asks why submit failed or why an application is not ready.

Status note:

The API endpoints are implemented. Tool names are AI business wrappers around existing services and endpoints.

------------------------------------------------------

## 12. Navigation

Frontend routes:

```text
/dashboard/loans
/dashboard/loans/application
/dashboard/loans/:loanId
```

Navigation context:

If user says:

```text
Open loans
```

AI should navigate to:

```text
/dashboard/loans
```

If user says:

```text
Create a loan application
```

AI should navigate to:

```text
/dashboard/loans/application
```

If user says:

```text
Open this loan
```

AI should navigate to:

```text
/dashboard/loans/:loanId
```

If user asks why a loan cannot be submitted, AI should retrieve and validate data first, then optionally provide the route.

------------------------------------------------------

## 13. Example User Questions

1. How do I create a loan application?
2. Create a draft loan for Jean.
3. Show the next loan number.
4. Why is my loan still draft?
5. How do I submit a loan for approval?
6. Why can't I submit this loan?
7. Which fields are missing before submission?
8. Why is this loan amount outside product limits?
9. Why is this loan term outside product limits?
10. Why is this product inactive?
11. Can I save an incomplete loan draft?
12. Can I edit this loan?
13. Why can't I edit this approved loan?
14. Why must I use workflow endpoints to change status?
15. Can I delete this loan?
16. Why can't I delete this loan?
17. Why is there no repayment schedule?
18. Why is maturity date missing?
19. When is maturity date calculated?
20. Does loan creation post accounting entries?
21. Does loan submission release money?
22. Who submitted this loan?
23. When was this loan submitted?
24. Show the approval history.
25. Show borrower details on the loan.
26. Show loan terms.
27. What is the repayment frequency?
28. What is the interest method?
29. Return this loan for correction.
30. Reject this loan.
31. What is the loan purpose?
32. Which branch owns this loan?
33. Which loan officer manages this loan?
34. What does `PENDING_APPROVAL` mean?
35. What does `RETURNED` mean?
36. What does `DRAFT` mean?
37. Can a draft loan have no product?
38. Can a submitted loan have no product?
39. Why is first repayment date important?
40. What happens after approval?

------------------------------------------------------

## 14. AI Reasoning Guide

When the user asks to create a loan application:

1. Collect borrower and branch first because the backend requires them.
2. Collect product, officer, amount, purpose, interest, term, and repayment frequency if the user wants to submit soon.
3. Use `createLoanDraft`.
4. Explain that the saved loan is `DRAFT`.
5. Offer submission only after checking readiness.

When the user asks why a loan cannot be submitted:

1. Retrieve the loan.
2. Check loan status.
3. Check branch.
4. Check borrower.
5. Check active product.
6. Check loan officer.
7. Check loan purpose.
8. Check applied amount.
9. Check interest rate.
10. Check loan term.
11. Check interest method.
12. Check repayment frequency.
13. Validate product amount and term limits.
14. Return the exact blocker and backend message.

When the user asks why there is no schedule:

1. Retrieve the loan status.
2. If status is before final schedule status, explain that the final schedule is generated after disbursement.
3. If status is `DISBURSED`, `ACTIVE`, `COMPLETED`, `DEFAULTED`, or `WRITTEN_OFF`, retrieve schedules.

AI Explanation Rules:

If user asks:

```text
Why can't I edit this loan?
```

AI should answer based on status:

```text
Only DRAFT and RETURNED loans can be edited. This loan is not in an editable status, so workflow actions must be used instead.
```

If user asks:

```text
Can I delete this loan?
```

AI should:

1. Check status.
2. Check disbursement records.
3. Check repayment records.
4. Answer yes or no with the backend rule.

If user asks:

```text
Why is maturity date not final?
```

AI should answer:

```text
Final maturity is calculated from the actual disbursement date and generated repayment schedule. Loan application creation does not finalize maturity.
```

AI Response Templates:

Template:

```text
Loan Application Summary
```

Response structure:

```text
Loan Number:
Loan Account:
Borrower:
Branch:
Loan Product:
Loan Officer:
Status:
Applied Amount:
Interest Rate:
Term:
Repayment Frequency:
Purpose:
Submission Readiness:
Available Actions:
```

Template:

```text
Submission Readiness Result
```

Response structure:

```text
Loan:
Current Status:
Missing Fields:
Product Status:
Amount Limit Check:
Term Limit Check:
Decision:
Backend Rule:
Recommended Fix:
```

Template:

```text
Deletion Eligibility Result
```

Response structure:

```text
Loan:
Current Status:
Has Disbursements:
Has Repayments:
Decision:
Reason:
Backend Rule:
Next Action:
```

Template:

```text
Loan Application Error Explanation
```

Response structure:

```text
Error:
Meaning:
Cause:
Affected Workflow:
Backend Service:
Resolution:
Next Action:
```

------------------------------------------------------

## 15. Related Modules

Related modules:

- Borrowers
- Branches
- Loan Products
- Loan Officers
- Loan Approval
- Loan Disbursement
- Repayments
- Loan Files
- Guarantors
- Collateral
- Loan Penalties
- Accounting

Relationship to other modules:

Borrowers:

Loan applications are created for borrowers.

Loan Products:

Product rules validate application amount, term, and active status.

Loan Approval:

Submitted loan applications move into approval workflow.

Loan Disbursement:

Approved loans are released through disbursement. Final maturity and repayment schedule are generated there.

Repayments:

Repayments occur after disbursement and schedule creation.

Accounting:

Accounting impact starts with financial transactions, not with application draft creation.

------------------------------------------------------

## 16. Keywords

Keywords:

- loan application
- loan draft
- draft loan
- submit loan
- submit for approval
- pending approval
- returned loan
- rejected loan
- loan number
- loan account
- loan purpose
- applied amount
- loan term
- interest rate
- repayment frequency
- loan officer
- first repayment date
- maturity date
- approval history
- loan terms
- delete loan
- submission validation

Synonyms:

- Loan request
- Credit application
- Borrower application
- Financing request
- Loan proposal
- Draft application
- Loan file
- Credit request
- Application record

------------------------------------------------------

## 17. FAQs

Does loan creation approve the loan?

No. `POST /api/loans` creates a `DRAFT`.

Can I save an incomplete draft?

Yes. Draft validation is relaxed, but zero or negative numeric values are rejected.

Can I submit an incomplete draft?

No. Submission requires branch, borrower, active product, loan officer, purpose, amount, interest rate, term, interest method, and repayment frequency.

Can I edit an approved loan?

No. Only `DRAFT` and `RETURNED` loans can be edited.

Can I change loan status with the update endpoint?

No. The backend rejects this and requires workflow endpoints.

When is the final schedule generated?

During disbursement, using the actual release date and repayment configuration.

Does submitting a loan release money?

No. Submission only sends the loan for approval.

Does loan application creation post accounting?

No. It is not a financial transaction.

------------------------------------------------------

## 18. Common Errors

Error:

```text
Only draft or returned loans can be edited
```

Cause:

User tried to edit a loan outside editable statuses.

Solution:

Use workflow actions or create a correction process appropriate for the current status.

Error:

```text
Use workflow endpoints to change loan status
```

Cause:

User supplied `status` in the update request.

Solution:

Use submit, approve, reject, return, disbursement, or repayment workflows.

Error:

```text
Active loan product is required before submitting a loan
```

Cause:

Loan has no selected product.

Solution:

Select an active loan product before submission.

Error:

```text
Applied amount is outside loan product limits
```

Cause:

Loan amount is lower than product minimum or higher than product maximum.

Solution:

Adjust amount or select a different product.

Error:

```text
Loan term is outside loan product limits
```

Cause:

Loan term is outside product min/max term.

Solution:

Adjust term or select a different product.

Error:

```text
Only draft, returned, or rejected loans can be deleted
```

Cause:

Loan status is not eligible for hard delete.

Solution:

Use the correct workflow action instead of deletion.

Error:

```text
Loan cannot be deleted because it has disbursement records
```

Cause:

Loan has already been connected to disbursement activity.

Solution:

Do not hard delete. Use operational correction procedures.

Error:

```text
Loan cannot be deleted because it has repayment records
```

Cause:

Loan has repayment history.

Solution:

Do not hard delete. Preserve financial audit history.

------------------------------------------------------

## 19. Developer Notes

Implementation notes:

- `LoanServiceImpl.createLoan` generates a unique loan number and loan account.
- `LoanServiceImpl.createLoan` sets status to `DRAFT`.
- `LoanServiceImpl.updateLoan` validates editable status before applying updates.
- `LoanServiceImpl.updateLoan` rejects direct status changes.
- `LoanServiceImpl.submitLoanForReview` moves eligible loans to `PENDING_APPROVAL`.
- `LoanServiceImpl.submitLoanForReview` records submit metadata and approval history.
- `LoanServiceImpl.getRepaymentSchedules` returns an empty list before final schedule statuses.
- `LoanServiceImpl.deleteLoan` validates deletion eligibility and removes dependent application data before deleting.
- `LoanServiceImpl.validateDraftLoanProductRules` checks product active status and product limits.
- `LoanServiceImpl.validateSubmissionReady` performs full readiness validation.

Business Events:

```text
Loan Number Previewed
↓
Number is shown without being consumed.

Loan Draft Created
↓
Application is saved as DRAFT.

Loan Draft Updated
↓
Editable details are changed.

Loan Submitted
↓
Status becomes PENDING_APPROVAL.

Loan Returned
↓
Status becomes RETURNED and reason is stored.

Loan Rejected
↓
Status becomes REJECTED.

Loan Deleted
↓
Eligible application record and dependent application data are removed.

Loan Approved
↓
Approval module takes ownership.

Loan Disbursed
↓
Disbursement module creates final schedule and maturity behavior.
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Loan Number Previewed | High | Implemented by `LoanServiceImpl.getNextLoanNumber`. |
| Loan Draft Created | High | Implemented by `LoanServiceImpl.createLoan`. |
| Loan Draft Updated | High | Implemented by `LoanServiceImpl.updateLoan`. |
| Loan Submitted | High | Implemented by `LoanServiceImpl.submitLoanForReview`. |
| Loan Returned | High | Implemented by `LoanServiceImpl.returnLoanForCorrection`. |
| Loan Rejected | High | Implemented by `LoanServiceImpl.rejectLoan`. |
| Loan Deleted | High | Implemented by `LoanServiceImpl.deleteLoan`. |
| Final Schedule Generated | High | Implemented outside application creation in disbursement/schedule workflow. |
| Custom Loan Number Input | Low | Future feature, not implemented. |

AI service boundary:

The AI should describe data access through service ownership:

```text
LoanService
↓
LoanResponse / LoanTermsResponse
↓
AI answer
```

It should not describe operational answers as direct SQL execution.

Sample Record:

The following is illustrative training data, not a guaranteed live database result.

```json
{
  "id": 1,
  "branchId": 1,
  "branchName": "Kigali Main Branch",
  "borrowerId": 1,
  "borrowerName": "Jean Ndayisaba",
  "borrowerClientNumber": "CL-0001",
  "loanProductId": 1,
  "loanProductName": "Small Business Loan",
  "loanNumber": "1000002",
  "loanAccount": "LA-1000002",
  "loanPurpose": "Purchase business inventory",
  "economicSector": "TRADE",
  "appliedAmount": 500000.00,
  "interestRate": 12.50,
  "interestRateMethod": "REDUCING_BALANCE_EQUAL_INSTALLMENTS",
  "currency": "RWF",
  "loanTermMonths": 12,
  "repaymentFrequency": "MONTHLY",
  "status": "DRAFT",
  "submittedAt": null,
  "approvalDate": null,
  "disbursementDate": null,
  "maturityDate": null
}
```

AI data quality guidance:

Do not invent a final schedule or final maturity date for a draft, returned, pending approval, approved, or rejected loan. Explain that final schedule behavior is created after disbursement.

------------------------------------------------------

## 20. Future Improvements

Future Feature:

Custom loan number workflow with explicit authorization and duplicate safeguards.

Future Feature:

Soft-delete or cancellation workflow for loans that cannot be hard deleted.

Future Feature:

Detailed submission readiness endpoint returning all missing fields at once.

Future Feature:

Application checklist scoring before submit.

Future Feature:

Loan application version history showing field-level changes.

Future Feature:

AI-assisted loan product recommendation during application creation.

Future Feature:

Branch-specific application approval routing.
