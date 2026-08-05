# Loan Approval

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Loan Approval |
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

Submit, approve, reject, return-for-correction, approval history, approval status validation, approved amount handling, return reason validation, and product penalty snapshot behavior are implemented directly in `LoanController`, `LoanServiceImpl`, `LoanApprovalHistory`, `LoanStatusActionRequest`, and `LoanApprovalHistoryResponse`.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/loans/controller/LoanController.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/LoanServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/Loan.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/LoanApprovalHistory.java`
- `src/main/java/org/example/iam_charity_backend/loans/repository/LoanApprovalHistoryRepository.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/LoanStatusActionRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/LoanApprovalHistoryResponse.java`
- `api-doc.md`

## 1. Overview

Loan Approval controls the review stage after a loan application has been submitted.

It allows authorized users to approve a submitted loan, reject it, return it for correction, and review approval history.

Business objective:

Prevent loans from moving directly from data entry to disbursement without a review decision.

How it fits into the finance system:

Loan Approval sits between Loan Applications and Loan Disbursement. It authorizes the loan for future release but does not release money, post accounting entries, or generate the final repayment schedule.

Status:

Implemented.

------------------------------------------------------

## 2. Business Concepts

Pending Approval:

The main approval queue status. Backend value: `PENDING_APPROVAL`.

Under Review:

A legacy or compatibility approval queue status accepted by approval actions. Backend value: `UNDER_REVIEW`.

Approved:

The reviewer has accepted the loan. Backend value: `APPROVED`.

Rejected:

The reviewer has declined the loan. Backend value: `REJECTED`.

Returned:

The reviewer sent the loan back for correction. Backend value: `RETURNED`.

Approved Amount:

The amount approved by the reviewer. If omitted during approval, the backend uses the loan's applied amount.

Approver:

The user who performed the approval action.

Return Reason:

The required remarks explaining why a loan was returned for correction.

Approval History:

An audit-style record of workflow actions such as `SUBMITTED`, `APPROVED`, `REJECTED`, and `RETURNED`.

Product Penalty Snapshot:

When a loan is approved, the backend ensures the applicable product penalty settings are snapshotted for that loan.

Final Repayment Schedule:

Not created during approval. It is generated during disbursement using the actual release date.

------------------------------------------------------

## 3. Database Mapping

AI usage rule:

The AI assistant must not query the database directly. It should reason through business services, API endpoints, and trusted response DTOs.

Primary tables:

- `loans`
- `loan_approval_history`

Related tables:

- `users`
- `loan_products`
- `loan_penalty_settings`
- `loan_product_penalty_settings`

Backend Business Service:

| Responsibility | Backend Service | Operation |
| -------------- | --------------- | --------- |
| Submit loan for review | `LoanService` | `submitLoanForReview(id, request)` |
| Approve loan | `LoanService` | `approveLoan(id, request)` |
| Reject loan | `LoanService` | `rejectLoan(id, request)` |
| Return loan for correction | `LoanService` | `returnLoanForCorrection(id, request)` |
| Read approval history | `LoanService` | `getApprovalHistory(loanId, page, size)` |
| Create history row | `LoanServiceImpl` | `createHistory(loan, action, remarks, performer)` |
| Ensure penalty snapshot | `LoanPenaltySettingsService` | `ensureProductSnapshotForLoan(loanId, performerId)` |

Trusted Data Providers:

| AI Need | Backend Endpoint | Trusted Response |
| ------- | ---------------- | ---------------- |
| Submit loan | `POST /api/loans/{id}/submit` | `LoanResponse` |
| Approve loan | `POST /api/loans/{id}/approve` | `LoanResponse` |
| Reject loan | `POST /api/loans/{id}/reject` | `LoanResponse` |
| Return loan | `POST /api/loans/{id}/return` | `LoanResponse` |
| Approval history | `GET /api/loans/{id}/approval-history?page=0&size=10` | `PageResponse<LoanApprovalHistoryResponse>` |
| Loan details | `GET /api/loans/{id}` | `LoanResponse` |
| Loan terms/status history | `GET /api/loans/{id}/terms` | `LoanTermsResponse` |

AI Knowledge Relationship Map:

```text
Loan Application
  |
  v
Submitted
  |
  v
Approval Queue
  |      |        |
  |      |        v
  |      v      Returned
  v    Rejected
Approved
  |
  v
Disbursement Eligibility
```

Business meaning of relationships:

- Submitted loans enter the approval queue.
- Approval queue actions are approve, reject, or return.
- Returned loans go back to application correction.
- Approved loans can proceed to disbursement.
- Rejected loans do not proceed to disbursement.
- All workflow actions create approval history.

------------------------------------------------------

## 4. Entity Fields

Loan approval fields on `Loan`:

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `status` | `status` | `LoanStatus` | Yes | No | `DRAFT` | Current workflow state. | Approval actions require approval queue status. | `PENDING_APPROVAL` |
| `approvedAmount` | `approved_amount` | `BigDecimal(15,2)` | No | Yes | `null` | Amount approved by reviewer. | Must be greater than zero. Defaults to applied amount if omitted during approval. | `450000.00` |
| `approvedBy` | `approved_by` | `User FK` | No | Yes | `null` | User who approved the loan. | Set by approval workflow. | `1` |
| `approvalDate` | `approval_date` | `LocalDateTime` | No | Yes | `null` | Approval timestamp. | Set by approval workflow. | `2026-08-04T11:30:00` |
| `submittedBy` | `submitted_by` | `User FK` | No | Yes | `null` | User who submitted loan. | Set by submit workflow. | `1` |
| `submittedAt` | `submitted_at` | `LocalDateTime` | No | Yes | `null` | Submission timestamp. | Set by submit workflow. | `2026-08-04T10:30:00` |
| `returnedBy` | `returned_by` | `User FK` | No | Yes | `null` | User who returned loan. | Set by return workflow. | `2` |
| `returnedAt` | `returned_at` | `LocalDateTime` | No | Yes | `null` | Return timestamp. | Set by return workflow. | `2026-08-04T12:00:00` |
| `returnReason` | `return_reason` | `TEXT` | No | Yes | `null` | Reason for return. | Required when returning for correction. | `Missing collateral documents` |
| `firstRepaymentDate` | `first_repayment_date` | `LocalDate` | No | Yes | `null` | Optional date set during approval if provided. | Maturity date cannot be before this date. | `2026-09-01` |

Approval history entity:

```text
LoanApprovalHistory
```

Database table:

```text
loan_approval_history
```

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | Yes | No | Auto-generated | Primary key. | Generated by database. | `1` |
| `loan` | `loan_id` | `Loan FK` | Yes | No | None | Loan affected by approval action. | Loan must exist. | `5` |
| `action` | `action` | `LoanApprovalAction` | Yes | No | None | Workflow action. | Must be a valid approval action. | `APPROVED` |
| `remarks` | `remarks` | `TEXT` | No | Yes | `null` | Action comments. | Required for return action. | `Approved after review` |
| `performedBy` | `performed_by` | `User FK` | Yes | No | None | User who performed action. | Request must include existing `performedById`. | `1` |
| `createdAt` | `created_at` | `LocalDateTime` | Yes | No | Current timestamp | History creation time. | Set by `@PrePersist`. | `2026-08-04T11:30:00` |

Implemented approval actions:

- `SUBMITTED`
- `UNDER_REVIEW`
- `RETURNED`
- `APPROVED`
- `REJECTED`

------------------------------------------------------

## 5. Business Workflow

```mermaid
stateDiagram-v2
    DRAFT --> PENDING_APPROVAL: Submit
    RETURNED --> PENDING_APPROVAL: Resubmit
    PENDING --> PENDING_APPROVAL: Submit legacy compatibility
    PENDING_APPROVAL --> APPROVED: Approve
    UNDER_REVIEW --> APPROVED: Approve compatibility
    PENDING_APPROVAL --> REJECTED: Reject
    UNDER_REVIEW --> REJECTED: Reject compatibility
    PENDING_APPROVAL --> RETURNED: Return for correction
    UNDER_REVIEW --> RETURNED: Return compatibility
    APPROVED --> DISBURSED: Disbursement workflow
```

Business Scenarios:

Scenario 1:

Loan officer submits a draft for approval.

Expected Result:

Loan status becomes `PENDING_APPROVAL`, submitted metadata is set, and approval history records `SUBMITTED`.

Scenario 2:

Approver approves a loan with an explicit approved amount.

Expected Result:

Loan status becomes `APPROVED`, `approvedAmount` uses the requested approved amount, approver metadata is set, product penalty snapshot is ensured, and history records `APPROVED`.

Scenario 3:

Approver approves without entering approved amount.

Expected Result:

Backend uses the loan's `appliedAmount` as `approvedAmount`.

Scenario 4:

Approver rejects a loan.

Expected Result:

Loan status becomes `REJECTED`, history records `REJECTED`, and the loan cannot proceed to disbursement.

Scenario 5:

Approver returns a loan for correction.

Expected Result:

Loan status becomes `RETURNED`, return metadata is saved, return reason is stored, and the loan becomes editable in the application workflow.

Scenario 6:

User expects schedule after approval.

Expected Result:

AI explains that approval does not create the final repayment schedule. The final schedule and maturity date are calculated during disbursement.

State model:

```text
Submitted
  |
  v
Pending Approval
  |       |       |
  |       |       v
  |       v     Returned
  v     Rejected
Approved
  |
  v
Ready for Disbursement
```

------------------------------------------------------

## 6. Business Rules

Submit rules:

- Only `DRAFT`, `RETURNED`, and legacy `PENDING` loans can be submitted.
- Submission validates the loan is ready before changing status.
- Submission sets `submittedBy`.
- Submission sets `submittedAt`.
- Submission clears `returnedBy`, `returnedAt`, and `returnReason`.
- Submission creates a `SUBMITTED` approval-history row.

Approval rules:

- Only `PENDING_APPROVAL` and legacy `UNDER_REVIEW` loans can be approved.
- Approval request must include an existing performer user.
- If `approvedAmount` is missing, the backend uses `appliedAmount`.
- Approved amount must be greater than zero.
- Approval sets status to `APPROVED`.
- Approval sets `approvedBy`.
- Approval sets `approvalDate`.
- Approval optionally updates `firstRepaymentDate`.
- Approval validates date order.
- Approval ensures product penalty snapshot for the loan.
- Approval creates an `APPROVED` approval-history row.
- Approval does not disburse money.
- Approval does not create final repayment schedule.
- Approval does not set final maturity date.

Return rules:

- Only `PENDING_APPROVAL` and legacy `UNDER_REVIEW` loans can be returned.
- Return requires non-blank remarks.
- Return sets status to `RETURNED`.
- Return sets `returnedBy`.
- Return sets `returnedAt`.
- Return sets `returnReason`.
- Return creates a `RETURNED` approval-history row.

Reject rules:

- Only `PENDING_APPROVAL` and legacy `UNDER_REVIEW` loans can be rejected.
- Reject sets status to `REJECTED`.
- Reject creates a `REJECTED` approval-history row.

Decision Rules:

```text
IF loan status is PENDING_APPROVAL or UNDER_REVIEW
THEN approve, reject, or return actions are allowed.

IF loan status is not PENDING_APPROVAL or UNDER_REVIEW
THEN approval queue action is rejected.

IF approve request approvedAmount is missing
THEN use loan appliedAmount.

IF approvedAmount <= 0
THEN reject approval.

IF return remarks are blank
THEN reject return action.

IF loan is approved
THEN it becomes eligible for disbursement but is not disbursed automatically.

IF loan is returned
THEN it becomes editable through the loan application workflow.

IF loan is rejected
THEN it cannot proceed to disbursement.
```

------------------------------------------------------

## 7. Validation Rules

Action request validation:

| Condition | Message |
| --------- | ------- |
| Request is null | `Loan action request is required` |
| `performedById` missing | `Performed by user is required` |
| Performer user not found | `User not found` |
| Loan not found | `Loan not found` |

Approval validation:

| Condition | Message |
| --------- | ------- |
| Loan not in approval queue | `Only loans pending approval can be approved` |
| Approved amount missing and applied amount missing | `Approved amount must be greater than 0` |
| Approved amount <= 0 | `Approved amount must be greater than 0` |
| Maturity before first repayment | `Loan maturity date cannot be before the first repayment date` |

Return validation:

| Condition | Message |
| --------- | ------- |
| Loan not in approval queue | `Only loans pending approval can be returned for correction` |
| Remarks missing | `Return reason is required` |

Reject validation:

| Condition | Message |
| --------- | ------- |
| Loan not in approval queue | `Only loans pending approval can be rejected` |

Frontend validation:

- Require performer user for all approval actions.
- Require remarks for return.
- Require positive approved amount if approver enters one.
- Do not show approval actions for non-approval-queue loans.
- Do not show final schedule as an approval result.

------------------------------------------------------

## 8. Permissions

Relevant permissions:

- `loans.approvals.view`
- `loans.approvals.approve`
- `loans.approvals.reject`
- `loans.applications.submit`

Typical allowed users:

- Credit Manager
- Branch Manager
- Administrator
- Authorized approver role

AI permission guidance:

If the user asks to approve, require approve permission.

If the user asks to reject, require reject permission.

If the user asks to return for correction, require approval workflow permission.

If the user asks to view approval history, require approval view or loan details permission.

------------------------------------------------------

## 9. Accounting Impact

No journal entry is posted during submit, approve, reject, or return.

Approval authorizes future disbursement but does not itself move money.

Accounting starts later:

- Disbursement posts principal release and related accounts.
- Repayment posts cash, principal, interest, and penalties.

Important rule:

Approval is a credit decision workflow, not a financial transaction.

------------------------------------------------------

## 10. API Documentation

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

- Status becomes `PENDING_APPROVAL`.
- `submittedBy` is set.
- `submittedAt` is set.
- Return metadata is cleared.
- `SUBMITTED` history is created.

### Approve Loan

```http
POST /api/loans/{id}/approve
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "performedById": 1,
  "approvedAmount": 450000,
  "firstRepaymentDate": "2026-07-25",
  "remarks": "Approved after review"
}
```

Successful behavior:

- Status becomes `APPROVED`.
- Approved amount is recorded.
- Approver and approval date are recorded.
- Optional first repayment date is recorded.
- Product penalty snapshot is ensured.
- `APPROVED` history is created.

### Reject Loan

```http
POST /api/loans/{id}/reject
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "performedById": 1,
  "remarks": "Borrower does not meet eligibility requirements"
}
```

Successful behavior:

- Status becomes `REJECTED`.
- `REJECTED` history is created.

### Return Loan For Correction

```http
POST /api/loans/{id}/return
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "performedById": 1,
  "remarks": "Please add missing collateral documents"
}
```

Successful behavior:

- Status becomes `RETURNED`.
- `returnedBy` is set.
- `returnedAt` is set.
- `returnReason` is set.
- `RETURNED` history is created.

### Approval History

```http
GET /api/loans/{id}/approval-history?page=0&size=10
Authorization: Bearer <token>
```

Successful response shape:

```json
{
  "success": true,
  "message": "Loan approval history retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "loanId": 5,
        "loanNumber": "1000002",
        "action": "APPROVED",
        "remarks": "Approved after review",
        "performedById": 1,
        "performedByName": "Admin User",
        "createdAt": "2026-08-04T11:30:00"
      }
    ],
    "page": 0,
    "size": 10,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true,
    "empty": false
  }
}
```

------------------------------------------------------

## 11. AI Tool Mapping

Recommended AI tools:

`submitLoanForReview(loanId, performedById, remarks)`

Purpose:

Move an eligible draft, returned, or legacy pending loan into the approval queue.

Use when:

The user says submit, send for approval, or move this loan to review.

`approveLoan(loanId, performedById, approvedAmount, firstRepaymentDate, remarks)`

Purpose:

Approve a submitted loan.

Use when:

The user asks to approve a loan and has approval permission.

`rejectLoan(loanId, performedById, remarks)`

Purpose:

Reject a submitted loan.

Use when:

The user decides the borrower or application should not proceed.

`returnLoanForCorrection(loanId, performedById, remarks)`

Purpose:

Return a submitted loan to the application workflow for correction.

Use when:

The application is incomplete or incorrect but should not be rejected.

`getApprovalHistory(loanId, page, size)`

Purpose:

Retrieve submitted, approved, rejected, and returned actions for a loan.

Use when:

The user asks who approved, who returned, when a decision happened, or why the loan was returned.

`explainApprovalBlocker(loanId)`

Purpose:

Explain why approval, rejection, or return failed.

Use when:

The user provides an approval workflow error.

Status note:

The endpoints are implemented. Tool names are AI business wrappers around existing service operations.

------------------------------------------------------

## 12. Navigation

Frontend routes:

```text
/dashboard/approve-loans
/dashboard/loans/:loanId
```

Navigation context:

If user says:

```text
Open approval queue
```

AI should navigate to:

```text
/dashboard/approve-loans
```

If user says:

```text
Open this loan for approval
```

AI should navigate to:

```text
/dashboard/loans/:loanId
```

If user asks why approval failed, AI should retrieve loan status and validation context before navigating.

------------------------------------------------------

## 13. Example User Questions

1. Why can't I approve this loan?
2. Approve this loan.
3. Reject this loan.
4. Return this loan for correction.
5. Who approved this loan?
6. When was this loan approved?
7. Who submitted this loan?
8. Why was this loan returned?
9. What remarks did the approver leave?
10. Does approval disburse money?
11. Does approval create a repayment schedule?
12. Why is maturity date still empty after approval?
13. What happens after approval?
14. Can I approve a draft loan?
15. Can I approve a rejected loan?
16. Can I return an approved loan?
17. Can I reject a returned loan?
18. Why does return require remarks?
19. What approved amount was recorded?
20. What happens if approved amount is blank?
21. Can approved amount be zero?
22. Can approved amount be different from applied amount?
23. What is approval history?
24. Show approval history for this loan.
25. Which loans are pending approval?
26. Can I approve twice?
27. Does approval affect accounting?
28. What is `PENDING_APPROVAL`?
29. What is `UNDER_REVIEW`?
30. What is product penalty snapshot?
31. What happens to penalty settings at approval?
32. What status is required before disbursement?
33. Why is approval separate from disbursement?
34. Who can approve loans?
35. What permissions are required for approval?

------------------------------------------------------

## 14. AI Reasoning Guide

When the user asks to approve a loan:

1. Retrieve the loan.
2. Check whether status is `PENDING_APPROVAL` or `UNDER_REVIEW`.
3. Confirm approver identity and permission.
4. If approved amount is supplied, ensure it is greater than zero.
5. If approved amount is missing, explain that backend uses applied amount.
6. Call approval endpoint.
7. Explain that disbursement is still separate.

When the user asks why approval failed:

1. Retrieve the loan.
2. Check current status.
3. Check action request fields.
4. Check performer user.
5. Check approved amount if approving.
6. Check return remarks if returning.
7. Return the exact backend rule and correction.

When the user asks what happened to a loan:

1. Retrieve loan details.
2. Retrieve approval history.
3. Read action sequence.
4. Summarize submit, approve, reject, or return events.
5. Mention performer, remarks, and timestamps when available.

AI Explanation Rules:

If user asks:

```text
Why is repayment schedule not generated after approval?
```

AI should answer:

```text
Approval is only a review decision. The final repayment schedule and maturity date are generated during disbursement using the actual release date.
```

If user asks:

```text
Why can't I approve this loan?
```

AI should check:

1. Is status `PENDING_APPROVAL` or `UNDER_REVIEW`?
2. Is `performedById` present?
3. Does performer user exist?
4. Is approved amount positive if supplied?

AI Response Templates:

Template:

```text
Approval Decision Summary
```

Response structure:

```text
Loan Number:
Borrower:
Previous Status:
Decision:
Approved Amount:
Performed By:
Decision Time:
Remarks:
Next Step:
```

Template:

```text
Approval Blocker Explanation
```

Response structure:

```text
Loan:
Current Status:
Requested Action:
Allowed Statuses:
Missing Fields:
Backend Rule:
Resolution:
```

Template:

```text
Return For Correction Summary
```

Response structure:

```text
Loan:
Returned By:
Returned At:
Return Reason:
Editable Again:
Next Action:
```

Template:

```text
Approval History Summary
```

Response structure:

```text
Loan Number:
Timeline:
Action:
Performed By:
Remarks:
Created At:
Current Status:
```

------------------------------------------------------

## 15. Related Modules

Related modules:

- Loan Applications
- Loan Products
- Loan Penalties
- Loan Disbursement
- Repayments
- User Roles
- Audit/History
- Accounting

Relationship to other modules:

Loan Applications:

Create and submit loans into the approval queue.

Loan Products:

Provide policy and penalty settings that can be snapshotted on approval.

Loan Penalties:

Product penalty snapshot is ensured when the loan is approved.

Loan Disbursement:

Approved loans can proceed to disbursement, where money is released and the final schedule is generated.

Accounting:

Approval itself has no accounting posting.

------------------------------------------------------

## 16. Keywords

Keywords:

- loan approval
- approve loan
- reject loan
- return loan
- return for correction
- pending approval
- under review
- approved amount
- approver
- approval date
- approval history
- submitted loan
- approval remarks
- return reason
- product penalty snapshot
- credit decision
- approval queue

Synonyms:

- Credit approval
- Loan review
- Approver decision
- Approval workflow
- Review queue
- Loan decision
- Credit decision
- Returned application
- Declined loan
- Accepted loan

------------------------------------------------------

## 17. FAQs

Does approval disburse money?

No. Disbursement is separate.

Does approval create a repayment schedule?

No. Final repayment schedule is generated at disbursement.

Does approval set final maturity date?

No. Final maturity date is calculated during disbursement from the actual release date and schedule.

What happens if approved amount is omitted?

The backend uses the loan's applied amount.

Can returned loans be edited?

Yes. Returned loans are editable through the loan application workflow.

Can rejected loans be disbursed?

No. Rejected loans do not proceed to disbursement.

Why does return require remarks?

Because the borrower or loan officer needs a clear correction reason.

------------------------------------------------------

## 18. Common Errors

Error:

```text
Loan action request is required
```

Cause:

The request body is missing.

Solution:

Send a valid action request.

Error:

```text
Performed by user is required
```

Cause:

`performedById` was not provided.

Solution:

Provide the ID of the user performing the action.

Error:

```text
Only loans pending approval can be approved
```

Cause:

Loan is not in `PENDING_APPROVAL` or `UNDER_REVIEW`.

Solution:

Submit the loan first or choose the correct workflow action.

Error:

```text
Approved amount must be greater than 0
```

Cause:

Approved amount is zero, negative, or the backend could not fall back to a valid applied amount.

Solution:

Provide a positive approved amount or ensure applied amount is valid.

Error:

```text
Only loans pending approval can be returned for correction
```

Cause:

Loan is not in approval queue.

Solution:

Only return loans currently pending approval or under review.

Error:

```text
Return reason is required
```

Cause:

Return action did not include remarks.

Solution:

Provide a clear correction reason.

Error:

```text
Only loans pending approval can be rejected
```

Cause:

Loan is not in approval queue.

Solution:

Only reject loans currently pending approval or under review.

------------------------------------------------------

## 19. Developer Notes

Implementation notes:

- `LoanServiceImpl.isApprovalQueueStatus` accepts `PENDING_APPROVAL` and `UNDER_REVIEW`.
- `LoanServiceImpl.approveLoan` falls back to `appliedAmount` when `approvedAmount` is null.
- `LoanServiceImpl.approveLoan` calls `loanPenaltySettingsService.ensureProductSnapshotForLoan`.
- `LoanServiceImpl.approveLoan` creates `APPROVED` history.
- `LoanServiceImpl.returnLoanForCorrection` requires remarks and stores return metadata.
- `LoanServiceImpl.rejectLoan` creates `REJECTED` history.
- `LoanServiceImpl.submitLoanForReview` creates `SUBMITTED` history.
- `LoanApprovalHistory.createdAt` is set by `@PrePersist`.
- `LoanMapper.toHistoryResponse` exposes performer ID, performer name, action, remarks, and timestamp.

Business Events:

```text
Loan Submitted
↓
Status becomes PENDING_APPROVAL.

Loan Approved
↓
Status becomes APPROVED and approved amount is recorded.

Product Penalty Snapshot Ensured
↓
Loan receives stable penalty settings behavior.

Loan Rejected
↓
Status becomes REJECTED.

Loan Returned
↓
Status becomes RETURNED and return reason is stored.

Approval History Created
↓
Action timeline is available for audit and AI explanation.
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Loan Submitted | High | Implemented by `LoanServiceImpl.submitLoanForReview`. |
| Loan Approved | High | Implemented by `LoanServiceImpl.approveLoan`. |
| Product Penalty Snapshot Ensured | High | Implemented by approval service call to penalty settings service. |
| Loan Rejected | High | Implemented by `LoanServiceImpl.rejectLoan`. |
| Loan Returned | High | Implemented by `LoanServiceImpl.returnLoanForCorrection`. |
| Approval History Created | High | Implemented by `LoanServiceImpl.createHistory`. |
| Multi-level Approval | Low | Future feature, not implemented. |

AI service boundary:

The AI should describe data access through service ownership:

```text
LoanService
↓
LoanResponse / LoanApprovalHistoryResponse
↓
AI answer
```

It should not describe operational answers as direct SQL execution.

Sample Record:

The following is illustrative training data, not a guaranteed live database result.

```json
{
  "loanId": 5,
  "loanNumber": "1000002",
  "previousStatus": "PENDING_APPROVAL",
  "decision": "APPROVED",
  "approvedAmount": 450000.00,
  "performedById": 1,
  "performedByName": "Admin User",
  "remarks": "Approved after review",
  "createdAt": "2026-08-04T11:30:00",
  "nextStep": "Disbursement"
}
```

AI data quality guidance:

Do not say that approval releases funds, posts accounting entries, creates the final schedule, or finalizes maturity. Those belong to disbursement and later financial workflows.

------------------------------------------------------

## 20. Future Improvements

Future Feature:

Multi-level approval workflow.

Future Feature:

Approval limits by role, branch, product, or amount.

Future Feature:

Approval delegation and escalation.

Future Feature:

Risk-score-assisted approval recommendations.

Future Feature:

Checklist enforcement before approval.

Future Feature:

Approval SLA tracking and overdue approval alerts.

Future Feature:

Digital approval signatures.
