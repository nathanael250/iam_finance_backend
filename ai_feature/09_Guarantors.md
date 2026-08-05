# Guarantors

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Guarantors |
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

The guarantor module is implemented through `LoanGuarantorController`, `LoanGuarantorServiceImpl`, `LoanGuarantor`, `LoanGuarantorRepository`, `LoanGuarantorMapper`, and guarantor request/response DTOs. The implemented scope is guarantor CRUD, loan-based listing, optional document/photo file storage, and deletion. Advanced guarantor risk scoring, verification workflows, guarantee capacity management, and accounting enforcement are not implemented in the active Spring Boot guarantor service.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/loans/controller/LoanGuarantorController.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/LoanGuarantorService.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/LoanGuarantorServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/LoanGuarantor.java`
- `src/main/java/org/example/iam_charity_backend/loans/repository/LoanGuarantorRepository.java`
- `src/main/java/org/example/iam_charity_backend/loans/mapper/LoanGuarantorMapper.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/CreateLoanGuarantorRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/UpdateLoanGuarantorRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/LoanGuarantorResponse.java`
- `permissions-matrix.md`
- `api-doc.md`

Important source note:

The active Spring controller consumes `multipart/form-data` for guarantor create and update. `api-doc.md` currently shows JSON request examples for guarantors, but the controller accepts form parameters and optional multipart files. For AI answers and frontend integration, prefer the Spring controller behavior.

## 1. Overview

The Guarantors module records individuals who support a loan by acting as guarantors. A guarantor is linked to exactly one loan in the active Spring Boot implementation.

Business objective:

- Capture guarantor identity and contact information.
- Attach supporting guarantor details to a loan file.
- Allow loan officers and credit staff to view who is backing a loan.
- Support operational credit review without creating accounting entries.

Why it exists:

Guarantors are part of loan risk documentation. They help the institution record who may be contacted or reviewed when a borrower requires additional backing. In the current backend, this module stores guarantor information but does not automatically enforce guarantee capacity, legal liability, risk scores, or product-level guarantor requirements.

How it fits into the finance system:

```mermaid
flowchart TD
    A[Borrower] --> B[Loan Application]
    B --> C[Loan Record]
    C --> D[Guarantors]
    C --> E[Collateral]
    C --> F[Loan Files]
    C --> G[Approval Review]
```

The guarantor record belongs to a loan. It supports the loan application and monitoring workflows, but it is not itself a repayment, disbursement, or accounting object.

## 2. Business Concepts

Guarantor:

A person recorded as backing a specific loan. The active backend stores name, phone, optional identification, address, occupation, employer, relationship, photo path, description, file path, status, and audit timestamps.

Loan guarantor:

The system's persisted guarantor record in the `loan_guarantors` table. It is attached to one loan through `loan_id`.

Relationship to borrower:

A free-text description of how the guarantor relates to the borrower, such as spouse, brother, friend, employer, business partner, or parent. The backend does not validate this field against a controlled list.

National ID:

Optional identification number for the guarantor. The backend stores it as text and does not currently enforce uniqueness.

Phone:

Required contact number for the guarantor. The backend requires it on creation, but does not enforce a strict phone-number format.

Photo:

Optional uploaded file stored through `FileStorageService` under `guarantors/photos`. The database stores the resulting file path as text.

File:

Optional uploaded supporting document stored through `FileStorageService` under `guarantors/files`. The database stores the resulting file path as text.

Status:

Text value stored on the guarantor record. The entity default is `pending`. The create and update requests do not expose status, so status is not changed through the active guarantor API.

Guarantee:

Business concept meaning the guarantor is backing the loan. In the current Spring implementation, this is informational. No accounting entry or legal liability computation is created by guarantor CRUD.

## 3. Database Mapping

AI usage rule:

The AI assistant should not generate direct database queries for end users. It should use trusted backend services and endpoints. Database mapping is documented here so the AI understands relationships and field meaning, not so it can bypass the backend.

Primary table:

| Table | Purpose |
| ----- | ------- |
| `loan_guarantors` | Stores guarantor records attached to loans. |
| `loans` | Parent loan table. Each guarantor belongs to one loan. |

Relationship map:

| Relationship | Implemented As | Required | Notes |
| ------------ | -------------- | -------- | ----- |
| Loan to guarantors | `LoanGuarantor.loan` many-to-one to `Loan` | Yes | A guarantor cannot be created without a loan. |
| Guarantor to loan number | Mapper reads `guarantor.getLoan().getLoanNumber()` | Yes for response | Response exposes both `loanId` and `loanNumber`. |
| Guarantor to uploaded photo | Text path in `photo` | No | File is stored before service create/update when multipart file is provided. |
| Guarantor to uploaded file | Text path in `file` | No | File is stored before service create/update when multipart file is provided. |

Backend Business Service:

`LoanGuarantorService`

Operations:

| Operation | Implemented Method | Purpose |
| --------- | ------------------ | ------- |
| Create guarantor | `createGuarantor(CreateLoanGuarantorRequest)` | Validate required fields, verify loan, save guarantor. |
| List by loan | `getGuarantorsByLoanId(Long loanId)` | Verify loan exists, return guarantors for that loan newest first. |
| List all | `getAllGuarantors()` | Return all guarantors. |
| Get one | `getGuarantorById(Long id)` | Return one guarantor or not-found error. |
| Update | `updateGuarantor(Long id, UpdateLoanGuarantorRequest)` | Patch non-null fields. |
| Delete | `deleteGuarantor(Long id)` | Delete guarantor record. |

Trusted Data Providers:

| Data Need | Backend Provider | Endpoint |
| --------- | ---------------- | -------- |
| Create guarantor | `LoanGuarantorService.createGuarantor()` | `POST /api/guarantors` |
| Loan guarantor list | `LoanGuarantorService.getGuarantorsByLoanId()` | `GET /api/guarantors?loanId={loanId}` |
| All guarantors | `LoanGuarantorService.getAllGuarantors()` | `GET /api/guarantors` |
| Guarantor details | `LoanGuarantorService.getGuarantorById()` | `GET /api/guarantors/{id}` |
| Update guarantor | `LoanGuarantorService.updateGuarantor()` | `PUT /api/guarantors/{id}` |
| Delete guarantor | `LoanGuarantorService.deleteGuarantor()` | `DELETE /api/guarantors/{id}` |

Trusted Response:

`LoanGuarantorResponse`

AI Knowledge Relationship Map:

```mermaid
flowchart LR
    L[Loan] --> G[LoanGuarantor]
    G --> R[LoanGuarantorResponse]
    G --> P[Optional Photo Path]
    G --> F[Optional File Path]
```

## 4. Entity Fields

Entity:

`LoanGuarantor`

Table:

`loan_guarantors`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | System | No | Auto-generated | Primary key. | Generated by database identity strategy. | `15` |
| `loan` | `loan_id` | `Loan` reference | Yes | No | None | Parent loan being guaranteed. | Create request must include `loanId`; service verifies loan exists. | `loanId=3` |
| `country` | `country` | `String(100)` | No | Yes | None | Guarantor country. | No strict backend validation. | `Rwanda` |
| `firstName` | `first_name` | `String(100)` | Yes | No | None | Guarantor first name. | Required on create; blank rejected. | `Patrick` |
| `lastName` | `last_name` | `String(100)` | Yes | No | None | Guarantor last name. | Required on create; blank rejected. | `Nkurunziza` |
| `nationalId` | `national_id` | `String(50)` | No | Yes | None | Optional national ID or identity number. | No uniqueness or format validation implemented. | `1199008877665544` |
| `phone` | `phone` | `String(20)` | Yes | No | None | Required phone contact. | Required on create; blank rejected. | `+250788111222` |
| `email` | `email` | `String(100)` | No | Yes | None | Optional email address. | No email annotation in DTO or entity. | `patrick@example.com` |
| `address` | `address` | `TEXT` | No | Yes | None | Physical address or location notes. | No strict backend validation. | `Kigali, Rwanda` |
| `occupation` | `occupation` | `String(100)` | No | Yes | None | Guarantor occupation. | No strict backend validation. | `Teacher` |
| `employerName` | `employer_name` | `String(200)` | No | Yes | None | Employer or business name. | No strict backend validation. | `Kigali Academy` |
| `relationshipToBorrower` | `relationship_to_borrower` | `String(100)` | No | Yes | None | Relationship between guarantor and borrower. | Free text. | `Brother` |
| `status` | `status` | `String(20)` | System | No | `pending` | Operational guarantor status. | Not exposed in create/update DTOs; entity default applies. | `pending` |
| `photo` | `photo` | `TEXT` | No | Yes | None | Stored path for guarantor photo. | Controller stores uploaded file if provided. | `/uploads/guarantors/photos/photo.jpg` |
| `description` | `description` | `TEXT` | No | Yes | None | Additional notes about guarantor. | No strict backend validation. | `Stable employment history.` |
| `file` | `file` | `TEXT` | No | Yes | None | Stored path for supporting guarantor file. | Controller stores uploaded file if provided. | `/uploads/guarantors/files/id.pdf` |
| `createdAt` | `created_at` | `LocalDateTime` | System | No | Current timestamp | Creation timestamp. | Set by `@PrePersist`. | `2026-08-04T10:30:00` |
| `updatedAt` | `updated_at` | `LocalDateTime` | System | No | Current timestamp | Last update timestamp. | Set by `@PrePersist` and `@PreUpdate`. | `2026-08-04T11:00:00` |

Create request fields:

| Field | Required | Notes |
| ----- | -------- | ----- |
| `loanId` | Yes | Must reference an existing loan. |
| `firstName` | Yes | Must not be blank. |
| `lastName` | Yes | Must not be blank. |
| `phone` | Yes | Must not be blank. |
| `country` | No | Optional. |
| `nationalId` | No | Optional. |
| `email` | No | Optional. |
| `address` | No | Optional. |
| `occupation` | No | Optional. |
| `employerName` | No | Optional. |
| `relationshipToBorrower` | No | Optional. |
| `description` | No | Optional. |
| `photo` | No | Multipart file accepted by controller; DTO also has JSON aliases but controller does not use JSON body. |
| `file` | No | Multipart file accepted by controller; DTO also has JSON aliases but controller does not use JSON body. |

Update request fields:

All update fields are optional. Only non-null fields are applied. The active update endpoint does not accept `loanId` and does not allow moving a guarantor from one loan to another.

## 5. Business Workflow

Create guarantor workflow:

```mermaid
flowchart TD
    A[User opens loan guarantor form] --> B[Submit multipart form]
    B --> C[Controller stores optional photo]
    C --> D[Controller stores optional file]
    D --> E[Service validates required fields]
    E --> F[Service verifies loan exists]
    F --> G[Save LoanGuarantor]
    G --> H[Return LoanGuarantorResponse]
```

List guarantors by loan workflow:

```mermaid
flowchart TD
    A[User opens loan guarantors] --> B[GET /api/guarantors?loanId]
    B --> C[Service verifies loan exists]
    C --> D[Repository loads guarantors newest first]
    D --> E[Mapper returns response list]
```

Update guarantor workflow:

```mermaid
flowchart TD
    A[User edits guarantor] --> B[PUT /api/guarantors/{id}]
    B --> C[Controller stores optional new files]
    C --> D[Service finds guarantor]
    D --> E[Apply only non-null fields]
    E --> F[Save updated guarantor]
    F --> G[Return updated response]
```

Delete guarantor workflow:

```mermaid
flowchart TD
    A[User deletes guarantor] --> B[DELETE /api/guarantors/{id}]
    B --> C[Service finds guarantor]
    C --> D[Repository deletes record]
    D --> E[Return success response]
```

Business Scenarios:

Scenario 1: Add a guarantor to a loan.

Steps:

1. User identifies the loan.
2. User enters guarantor first name, last name, and phone.
3. User optionally enters national ID, address, occupation, employer, relationship, description, photo, and supporting file.
4. Backend verifies the loan exists.
5. Backend saves the guarantor.

Expected Result:

The guarantor appears under the loan guarantor list with status `pending`.

Scenario 2: View guarantors for a loan.

Steps:

1. User opens a loan.
2. Frontend calls `GET /api/guarantors?loanId={loanId}`.
3. Backend verifies the loan exists.
4. Backend returns guarantors ordered by creation date descending.

Expected Result:

The user sees the guarantors attached to that loan.

Scenario 3: Update guarantor contact information.

Steps:

1. User edits phone, address, employer, or relationship details.
2. Frontend sends only changed fields.
3. Backend updates non-null fields.

Expected Result:

Updated fields are saved and unchanged fields remain intact.

Scenario 4: Replace guarantor photo or file.

Steps:

1. User uploads a new photo or supporting file.
2. Controller stores the new file.
3. Service sets the new stored path on the guarantor.

Expected Result:

The guarantor response returns the new `photo` or `file` path.

Scenario 5: Delete an incorrect guarantor.

Steps:

1. User selects a guarantor.
2. Backend finds the guarantor by ID.
3. Backend deletes the record.

Expected Result:

The guarantor no longer appears in the list. This does not affect loan balance or accounting.

State model:

```text
Created

↓

Pending status assigned by entity default

↓

Updated as needed

↓

Deleted if removed
```

Implemented status transition note:

The active Spring API does not expose an approve, verify, activate, reject, or release endpoint for guarantor status. Status remains default `pending` unless changed outside the current guarantor API.

## 6. Business Rules

Implemented Rules:

- A guarantor must belong to an existing loan.
- `loanId` is required when creating a guarantor.
- `firstName` is required when creating a guarantor.
- `lastName` is required when creating a guarantor.
- `phone` is required when creating a guarantor.
- A guarantor is saved with default status `pending`.
- Optional photo upload is stored before the guarantor is created or updated.
- Optional supporting file upload is stored before the guarantor is created or updated.
- Listing by loan verifies the loan exists before returning guarantors.
- Updating a guarantor only changes fields that are non-null in the update request.
- Updating a guarantor does not allow changing the parent loan.
- Deleting a guarantor deletes the guarantor record.
- Guarantor CRUD does not post journal entries.

Decision Rules:

```text
IF guarantor create request is missing
THEN reject with "Guarantor request is required".
```

```text
IF loanId is missing on create
THEN reject with "Loan is required".
```

```text
IF loanId does not match an existing loan
THEN reject with "Loan not found".
```

```text
IF firstName is blank
THEN reject with "First name is required".
```

```text
IF lastName is blank
THEN reject with "Last name is required".
```

```text
IF phone is blank
THEN reject with "Phone is required".
```

```text
IF update field is null
THEN keep the existing value.
```

```text
IF update field is non-null
THEN replace the existing value with the new value.
```

```text
IF user asks whether guarantor affects accounting
THEN explain that current guarantor CRUD has no direct accounting impact.
```

Not Implemented Rules:

- Minimum number of guarantors per loan product is not enforced in the active Spring guarantor service.
- Guarantor income verification is not implemented.
- Guarantor risk scoring is not implemented.
- Guarantor legal consent approval is not implemented.
- Guarantee amount allocation is not implemented.
- Multiple-loan guarantor capacity tracking is not implemented.
- Automatic status workflow beyond default `pending` is not implemented.
- Guarantor-specific audit log is not implemented.

## 7. Validation Rules

Backend validations:

| Validation | Location | Error Message |
| ---------- | -------- | ------------- |
| Create request cannot be null | `LoanGuarantorServiceImpl.validateCreateRequest()` | `Guarantor request is required` |
| Loan is required | `LoanGuarantorServiceImpl.validateCreateRequest()` | `Loan is required` |
| First name is required | `LoanGuarantorServiceImpl.validateCreateRequest()` | `First name is required` |
| Last name is required | `LoanGuarantorServiceImpl.validateCreateRequest()` | `Last name is required` |
| Phone is required | `LoanGuarantorServiceImpl.validateCreateRequest()` | `Phone is required` |
| Loan must exist | `findLoanById()` | `Loan not found` |
| Guarantor must exist for get/update/delete | `findGuarantorById()` | `Loan guarantor not found` |

Database constraints:

| Constraint | Field |
| ---------- | ----- |
| Non-null parent loan | `loan_id` |
| Non-null first name | `first_name` |
| Non-null last name | `last_name` |
| Non-null phone | `phone` |
| Non-null status | `status` |
| Non-null created timestamp | `created_at` |
| Non-null updated timestamp | `updated_at` |

Frontend validation guidance:

- Require loan selection before creating a guarantor.
- Require first name, last name, and phone.
- Use multipart form submission when sending photo or file.
- Treat national ID, email, address, occupation, employer, relationship, and description as optional unless a future business rule changes this.

Data quality guidance:

- Ask for national ID when available because it improves identification, even though backend does not require it.
- Ask for relationship to borrower because it improves credit review usefulness.
- Ask for employer and occupation when available because they help the credit team assess contact reliability.

## 8. Permissions

Recommended permissions from `permissions-matrix.md`:

| Permission | Description | AI Interpretation |
| ---------- | ----------- | ----------------- |
| `loans.guarantors.view` | View guarantors. | User can list and inspect guarantors. |
| `loans.guarantors.create` | Add guarantor. | User can create a guarantor for a loan. |
| `loans.guarantors.update` | Edit guarantor. | User can update guarantor details. |
| `loans.guarantors.delete` | Delete guarantor. | User can remove guarantor records. |
| `loans.guarantors.upload_documents` | Upload guarantor documents. | User can upload guarantor photo or file where frontend enforces it. |

Implementation note:

The active `LoanGuarantorController` does not show method-level permission annotations. Access may be enforced globally through security configuration, frontend routing, or RBAC data. The AI should not promise that a specific role can perform an action unless the role-permission assignment is confirmed.

## 9. Accounting Impact

Accounting Impact:

No direct journal entry is posted when a guarantor is created, updated, listed, or deleted.

Reason:

A guarantor record is a risk-support and documentation object. It does not move cash, create a receivable, recognize income, recognize an expense, or change loan principal.

Accounting distinction:

| Event | Accounting Entry |
| ----- | ---------------- |
| Create guarantor | None |
| Update guarantor | None |
| Upload guarantor file | None |
| Delete guarantor | None |
| Loan disbursement | Accounting handled by Loan Disbursement module |
| Loan repayment | Accounting handled by Repayments module |

AI explanation:

If a user asks whether adding a guarantor changes the ledger, explain that guarantors support credit documentation only. The ledger changes when financial events occur, such as disbursement, repayment, fee posting, expense posting, or journal entry posting.

## 10. API Documentation

Security:

All guarantor endpoints are expected to use authenticated API access with `Authorization: Bearer <token>`.

Create Guarantor:

```http
POST /api/guarantors
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

| Field | Type | Required | Notes |
| ----- | ---- | -------- | ----- |
| `loanId` | Number | Yes | Existing loan ID. |
| `country` | Text | No | Country. |
| `firstName` | Text | Yes | Required. |
| `lastName` | Text | Yes | Required. |
| `nationalId` | Text | No | Optional identifier. |
| `phone` | Text | Yes | Required. |
| `email` | Text | No | Optional email. |
| `address` | Text | No | Optional address. |
| `occupation` | Text | No | Optional occupation. |
| `employerName` | Text | No | Optional employer. |
| `relationshipToBorrower` | Text | No | Optional relationship. |
| `description` | Text | No | Optional notes. |
| `photo` | File | No | Stored in `guarantors/photos`. |
| `file` | File | No | Stored in `guarantors/files`. |

Success response:

```json
{
  "success": true,
  "message": "Guarantor added successfully",
  "data": {
    "id": 1,
    "loanId": 3,
    "loanNumber": "LN-2026-0003",
    "country": "Rwanda",
    "firstName": "Patrick",
    "lastName": "Nkurunziza",
    "nationalId": "1199008877665544",
    "phone": "+250788111222",
    "email": "patrick@example.com",
    "address": "Kigali, Rwanda",
    "occupation": "Teacher",
    "employerName": "Kigali Academy",
    "relationshipToBorrower": "Brother",
    "status": "pending",
    "photo": "/uploads/guarantors/photos/photo.jpg",
    "description": "Guarantor is a school teacher with stable income",
    "file": "/uploads/guarantors/files/documents.pdf",
    "createdAt": "2026-08-04T10:00:00",
    "updatedAt": "2026-08-04T10:00:00"
  }
}
```

List Guarantors:

```http
GET /api/guarantors
Authorization: Bearer <token>
```

Returns all guarantors.

List Guarantors By Loan:

```http
GET /api/guarantors?loanId=3
Authorization: Bearer <token>
```

Returns guarantors for one loan. The service verifies that the loan exists first.

Get Guarantor By ID:

```http
GET /api/guarantors/{id}
Authorization: Bearer <token>
```

Update Guarantor:

```http
PUT /api/guarantors/{id}
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Notes:

- Only non-null fields are updated.
- `loanId` is not accepted on update.
- `status` is not accepted on update.
- Optional `photo` and `file` multipart uploads replace the stored path when provided.

Delete Guarantor:

```http
DELETE /api/guarantors/{id}
Authorization: Bearer <token>
```

Common errors:

| Condition | Expected Error |
| --------- | -------------- |
| Missing loan on create | `Loan is required` |
| Unknown loan | `Loan not found` |
| Missing first name | `First name is required` |
| Missing last name | `Last name is required` |
| Missing phone | `Phone is required` |
| Unknown guarantor | `Loan guarantor not found` |
| Invalid multipart file storage | File storage exception from storage layer |

## 11. AI Tool Mapping

AI tools should represent business capabilities, not database operations.

| Tool | Purpose | Inputs | Outputs | Use When |
| ---- | ------- | ------ | ------- | -------- |
| `createLoanGuarantor()` | Add a guarantor to a loan. | `loanId`, guarantor details, optional photo/file. | `LoanGuarantorResponse`. | User says add/register guarantor for a loan. |
| `getLoanGuarantors()` | Retrieve guarantors attached to a loan. | `loanId`. | List of `LoanGuarantorResponse`. | User asks who guarantees a specific loan. |
| `listGuarantors()` | Retrieve all guarantors. | Optional filters if future API supports them. | List of `LoanGuarantorResponse`. | User asks to show guarantors generally. |
| `getGuarantor()` | Retrieve one guarantor. | `guarantorId`. | `LoanGuarantorResponse`. | User asks about a specific guarantor. |
| `updateLoanGuarantor()` | Patch guarantor details. | `guarantorId`, changed fields, optional photo/file. | Updated `LoanGuarantorResponse`. | User wants to correct phone, address, employer, relationship, or files. |
| `deleteLoanGuarantor()` | Remove a guarantor record. | `guarantorId`. | Success/failure response. | User explicitly asks to delete/remove a guarantor. |
| `explainGuarantorRequirements()` | Explain what the current system requires. | Optional loan/product context. | Plain-language explanation. | User asks whether guarantors are mandatory. |
| `prepareGuarantorSummary()` | Build a human-readable guarantor card. | `LoanGuarantorResponse`. | Summary text/card. | User asks to summarize guarantor information. |

Tool Call Rules:

- Use `getLoanGuarantors()` when the user gives a loan ID or loan number and asks for guarantors.
- Use `listGuarantors()` only when the user asks for all guarantors.
- Use `createLoanGuarantor()` only after required fields are available: loan, first name, last name, and phone.
- Use `updateLoanGuarantor()` for corrections; do not use create for edits.
- Use `deleteLoanGuarantor()` only when the user clearly asks to remove a guarantor.
- Use `explainGuarantorRequirements()` when the user asks about policy or mandatory guarantor rules.

## 12. Navigation

Known frontend routes from `permissions-matrix.md`:

| Screen | Route | Purpose |
| ------ | ----- | ------- |
| Guarantors List | `/dashboard/guarantors` | View guarantor records. |
| Add Guarantor | `/dashboard/add-guarantor` | Create a guarantor. |

Related navigation:

| Screen | Route Pattern | Purpose |
| ------ | ------------- | ------- |
| Loan Details | `/dashboard/loans/:loanId` | View loan context and related guarantors where frontend supports it. |

Navigation Context:

| If User Says | AI Should Navigate To |
| ------------ | --------------------- |
| `Open guarantors` | `/dashboard/guarantors` |
| `Add guarantor` | `/dashboard/add-guarantor` |
| `Open this loan's guarantors` | Loan details screen or guarantors screen filtered by loan, depending on frontend support. |

## 13. Example User Questions

1. How do I add a guarantor to a loan?
2. Show guarantors for loan 3.
3. Who guarantees loan LN-2026-0003?
4. Add Patrick as a guarantor.
5. What information is required to create a guarantor?
6. Is phone required for guarantors?
7. Is national ID required for guarantors?
8. Can I create a guarantor without a loan?
9. Why did guarantor creation fail?
10. Why does the system say Loan is required?
11. Why does the system say First name is required?
12. Why does the system say Last name is required?
13. Why does the system say Phone is required?
14. What does Loan guarantor not found mean?
15. Can I upload a guarantor photo?
16. Can I upload guarantor documents?
17. Where are guarantor files stored?
18. Can I update guarantor phone number?
19. Can I update guarantor address?
20. Can I update guarantor employer?
21. Can I update relationship to borrower?
22. Can I move a guarantor to another loan?
23. Can I delete a guarantor?
24. Does deleting a guarantor affect the loan balance?
25. Does adding a guarantor post a journal entry?
26. Does guarantor information affect disbursement?
27. Is guarantor approval implemented?
28. Is guarantor verification implemented?
29. What is guarantor status?
30. Why is guarantor status pending?
31. Can I change guarantor status?
32. Can one guarantor guarantee many loans?
33. Does the system check guarantor income?
34. Does the system calculate guarantor capacity?
35. Does the system validate guarantor national ID uniqueness?
36. Show all guarantors.
37. Show recently added guarantors for this loan.
38. Summarize this guarantor.
39. Which loan is this guarantor attached to?
40. What is the guarantor's relationship to the borrower?
41. What documents are attached to this guarantor?
42. What should I enter in employer name?
43. What should I enter in occupation?
44. Can a guarantor be created from JSON?
45. Why is my JSON guarantor request not working?
46. What content type should I use for guarantor creation?
47. What permissions are needed to view guarantors?
48. What permissions are needed to add guarantors?
49. What permissions are needed to edit guarantors?
50. What permissions are needed to delete guarantors?
51. Can I export guarantors?
52. Can I search guarantors by phone?
53. Can I search guarantors by national ID?
54. What are common guarantor data mistakes?
55. How does guarantor relate to collateral?
56. How does guarantor relate to loan approval?
57. Can a loan have no guarantor?
58. Is guarantor mandatory for every loan product?
59. What happens when I delete a loan with guarantors?
60. Can guarantors have audit logs?

## 14. AI Reasoning Guide

AI Explanation Rules:

If user asks:

`Show guarantors for this loan.`

AI should:

1. Resolve the loan ID from context or search by loan number if a tool exists.
2. Call `getLoanGuarantors(loanId)`.
3. Return guarantor names, phone numbers, relationships, and status.
4. Mention if no guarantors are found.

If user asks:

`Add a guarantor.`

AI should:

1. Ask for the loan if not known.
2. Ask for first name, last name, and phone.
3. Optionally ask for national ID, relationship, address, occupation, employer, photo, and file.
4. Call `createLoanGuarantor()` only when required fields are present.
5. Return the created guarantor summary.

If user asks:

`Why can't I create this guarantor?`

AI should:

1. Check missing required fields.
2. Check whether the loan exists.
3. Check whether the request was sent as `multipart/form-data`.
4. Explain the exact backend error when available.

If user asks:

`Does guarantor affect accounting?`

AI should:

1. Explain that guarantor CRUD does not create journal entries.
2. Explain that accounting is affected by disbursements, repayments, fees, penalties, expenses, and journal entries.
3. Avoid implying the guarantor changes loan balance.

If user asks:

`Is guarantor required for approval?`

AI should:

1. State that the active Spring guarantor service supports recording guarantors.
2. State that product-level guarantor enforcement is not confirmed in this module.
3. Recommend checking the loan product and approval rules if the user needs policy enforcement.

AI Response Templates:

Guarantor Summary:

```text
Guarantor Summary

Name: {firstName} {lastName}
Loan: {loanNumber}
Phone: {phone}
Relationship: {relationshipToBorrower or "Not recorded"}
National ID: {nationalId or "Not recorded"}
Occupation: {occupation or "Not recorded"}
Employer: {employerName or "Not recorded"}
Status: {status}
Photo: {photo or "No photo uploaded"}
File: {file or "No file uploaded"}
```

Loan Guarantor List:

```text
Guarantors for {loanNumber}

1. {firstName} {lastName}
   Phone: {phone}
   Relationship: {relationshipToBorrower}
   Status: {status}
```

Create Guarantor Missing Data:

```text
I need these required fields before creating the guarantor:

- Loan
- First name
- Last name
- Phone
```

Guarantor Error Explanation:

```text
The guarantor could not be saved because {errorMessage}.

What to check:
- The loan exists.
- First name, last name, and phone are provided.
- The request uses multipart/form-data when uploading files.
```

Dataset Generation Patterns:

User:

`Add Patrick Nkurunziza as guarantor for loan LN-2026-0003. His phone is +250788111222.`

AI Reasoning:

```text
Resolve loan number to loanId
Validate first name, last name, phone
Create guarantor
Return summary
```

User:

`Why did adding guarantor fail with Loan not found?`

AI Reasoning:

```text
Explain that loanId did not match an existing loan
Ask user to verify loan number or create/select the loan first
```

## 15. Related Modules

| Module | Relationship |
| ------ | ------------ |
| Borrowers | Guarantors support borrower loan applications but are not borrower records. |
| Loan Applications | Guarantors may be attached to loans during application preparation or review. |
| Loan Approval | Guarantor information may support credit decision-making. Current approval code does not enforce a guarantor count in this module. |
| Loan Disbursement | Guarantors do not post disbursement entries and do not directly change disbursement logic. |
| Collateral | Both guarantors and collateral support loan risk documentation. Collateral has separate tables and workflows. |
| Loan Files | Guarantor files are stored as paths on the guarantor record; loan files are a separate document module. |
| Accounting | Guarantors have no direct accounting impact. |
| User Roles | Permissions define who may view, create, update, delete, or upload guarantor documents. |

Relationship to Other Risk Support:

```text
Guarantor
Supports repayment assurance through a person.

Collateral
Supports repayment assurance through pledged property or assets.

Loan Files
Stores supporting documentation.
```

## 16. Keywords

Primary keywords:

guarantor, loan guarantor, guarantee, surety, co-signer, signer, supporter, borrower guarantor, loan backing, guarantor details, guarantor phone, guarantor document, guarantor photo.

Synonyms:

| System Term | User Synonyms |
| ----------- | ------------- |
| Guarantor | Co-signer, surety, sponsor, backer, supporter, witness, reference person |
| Loan guarantor | Person guaranteeing loan, loan supporter, repayment guarantor |
| Relationship to borrower | Connection, relation, family link, how they know borrower |
| National ID | ID number, identity number, NID, document number |
| Phone | Mobile, contact, telephone, phone number |
| File | Document, attachment, form, proof, supporting document |
| Photo | Picture, image, guarantor picture |

Search phrases:

- add guarantor
- update guarantor
- delete guarantor
- show loan guarantors
- guarantor for loan
- guarantor phone number
- guarantor required fields
- guarantor document upload
- guarantor photo upload
- guarantor not found
- loan not found guarantor
- guarantor accounting impact
- guarantor status pending

## 17. FAQs

Q: What is a guarantor?

A: A guarantor is a person recorded as backing a loan. The system stores their identity, contact, relationship, and optional supporting files.

Q: Is a guarantor required?

A: The guarantor create API requires a loan, first name, last name, and phone. The active Spring guarantor service does not enforce that every loan must have a guarantor.

Q: Can a guarantor be created without a loan?

A: No. `loanId` is required and must refer to an existing loan.

Q: What fields are required?

A: `loanId`, `firstName`, `lastName`, and `phone`.

Q: Can I upload a photo?

A: Yes. The create and update endpoints accept an optional multipart `photo` file.

Q: Can I upload a document?

A: Yes. The create and update endpoints accept an optional multipart `file`.

Q: Does adding a guarantor create accounting entries?

A: No. Guarantor CRUD does not post journal entries.

Q: Can I change a guarantor's loan?

A: Not through the active update API. The update request does not accept `loanId`.

Q: Can I change guarantor status?

A: Not through the active guarantor create/update endpoints. The entity default is `pending`.

Q: Why does the system say Loan not found?

A: The supplied `loanId` does not match an existing loan.

Q: Why does my JSON request fail?

A: The active Spring controller consumes `multipart/form-data`, not JSON, for create and update.

Q: Does the system validate national ID uniqueness?

A: Not in the active Spring implementation.

Q: Does the system check guarantor income?

A: No implemented income verification logic was found in the active Spring guarantor service.

Q: Can one guarantor guarantee multiple loans?

A: The current `loan_guarantors` record belongs to one loan. Cross-loan guarantor capacity is not implemented in the active Spring service.

## 18. Common Errors

Error:

`Loan is required`

Cause:

The create request did not include `loanId`.

Resolution:

Select or resolve the loan first, then create the guarantor with `loanId`.

Error:

`Loan not found`

Cause:

The provided `loanId` does not exist.

Resolution:

Verify the loan ID or search by loan number before creating/listing guarantors.

Error:

`First name is required`

Cause:

The create request has a missing or blank `firstName`.

Resolution:

Provide the guarantor's first name.

Error:

`Last name is required`

Cause:

The create request has a missing or blank `lastName`.

Resolution:

Provide the guarantor's last name.

Error:

`Phone is required`

Cause:

The create request has a missing or blank `phone`.

Resolution:

Provide the guarantor's phone number.

Error:

`Loan guarantor not found`

Cause:

The requested guarantor ID does not exist.

Resolution:

Refresh the guarantor list or confirm the guarantor ID.

Error:

`Unsupported Media Type`

Cause:

The client may be sending JSON to an endpoint that consumes `multipart/form-data`.

Resolution:

Send form data. Include text fields as form fields and files as multipart file parts.

Error:

Photo or file is not saved.

Cause:

The multipart field name may be wrong or the uploaded file may be empty.

Resolution:

Use field name `photo` for photo uploads and `file` for supporting documents.

## 19. Developer Notes

Implementation Notes:

- `LoanGuarantorController` uses `@RequestParam` fields and `MultipartFile` uploads.
- Create endpoint consumes `MediaType.MULTIPART_FORM_DATA_VALUE`.
- Update endpoint consumes `MediaType.MULTIPART_FORM_DATA_VALUE`.
- `photo` files are stored with `fileStorageService.storeFile(photo, "guarantors/photos")`.
- `file` documents are stored with `fileStorageService.storeFile(file, "guarantors/files")`.
- `LoanGuarantorServiceImpl.createGuarantor()` validates only request presence, loan ID, first name, last name, and phone.
- `getGuarantorsByLoanId()` verifies loan existence before loading guarantors.
- `LoanGuarantorRepository.findByLoanIdOrderByCreatedAtDesc()` returns loan guarantors newest first.
- `updateGuarantor()` applies non-null patch semantics.
- `deleteGuarantor()` deletes the entity returned by `findGuarantorById()`.
- The entity default for `status` is `pending`.
- `createdAt` and `updatedAt` are managed by entity lifecycle callbacks, not by DTO input.

Business Events:

```text
Guarantor Created

↓

Guarantor Listed

↓

Guarantor Viewed

↓

Guarantor Updated

↓

Guarantor Deleted
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Guarantor Created | High | Implemented by `POST /api/guarantors`. |
| Guarantor Listed | High | Implemented by `GET /api/guarantors` with optional `loanId`. |
| Guarantor Viewed | High | Implemented by `GET /api/guarantors/{id}`. |
| Guarantor Updated | High | Implemented by `PUT /api/guarantors/{id}`. |
| Guarantor Deleted | High | Implemented by `DELETE /api/guarantors/{id}`. |
| Guarantor Verified | Low | Not implemented in active Spring service. |
| Guarantee Activated | Low | Not implemented in active Spring service. |
| Guarantee Released | Low | Not implemented in active Spring service. |

AI service boundary:

The AI should call guarantor tools backed by `LoanGuarantorService` and API endpoints. It should not infer hidden guarantor risk rules from old Node.js files or direct database structures unless those rules are implemented in the active Spring Boot service.

Sample Record:

```json
{
  "id": 1,
  "loanId": 3,
  "loanNumber": "LN-2026-0003",
  "country": "Rwanda",
  "firstName": "Patrick",
  "lastName": "Nkurunziza",
  "nationalId": "1199008877665544",
  "phone": "+250788111222",
  "email": "patrick@example.com",
  "address": "Kigali, Rwanda",
  "occupation": "Teacher",
  "employerName": "Kigali Academy",
  "relationshipToBorrower": "Brother",
  "status": "pending",
  "photo": "/uploads/guarantors/photos/photo.jpg",
  "description": "Guarantor is a school teacher with stable income",
  "file": "/uploads/guarantors/files/documents.pdf",
  "createdAt": "2026-08-04T10:00:00",
  "updatedAt": "2026-08-04T10:00:00"
}
```

AI data quality guidance:

- Prefer showing `loanNumber` with guarantor summaries because users understand loan numbers better than internal IDs.
- If `relationshipToBorrower` is missing, say `Relationship not recorded` instead of guessing.
- If `photo` or `file` is missing, say no file/photo is uploaded.
- If user asks for guarantor verification, state that verification is not implemented in this Spring module.
- If user asks for guarantor capacity, state that capacity tracking is not implemented in this Spring module.

Known documentation issue:

`api-doc.md` shows `Content-Type: application/json` for guarantor create/update examples, but the active controller consumes `multipart/form-data`. Future API documentation should be corrected to match the implementation.

## 20. Future Improvements

Future Feature:

Guarantor verification workflow with statuses such as pending, verified, rejected, and released.

Future Feature:

Product-level rule requiring a minimum number of guarantors before approval or disbursement.

Future Feature:

Guarantor income and employment verification.

Future Feature:

Guarantor national ID uniqueness checks.

Future Feature:

Guarantor search by name, phone, national ID, loan number, or borrower.

Future Feature:

Guarantor capacity management across multiple loans.

Future Feature:

Guarantee amount allocation and release tracking.

Future Feature:

Guarantor document categories, expiration tracking, and verification status.

Future Feature:

Dedicated guarantor audit log.

Future Feature:

Guarantor risk score and performance history.

Future Feature:

Separate file-management endpoints for adding, replacing, previewing, and deleting guarantor documents.
