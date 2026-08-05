# Borrowers

Source status: Implemented in the Spring Boot backend.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/borrowers/entity/Borrower.java`
- `src/main/java/org/example/iam_charity_backend/borrowers/controller/BorrowerController.java`
- `src/main/java/org/example/iam_charity_backend/borrowers/service/BorrowerServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/borrowers/mapper/BorrowerMapper.java`
- `src/main/java/org/example/iam_charity_backend/borrowers/repository/BorrowerRepository.java`
- `api-doc.md`
- `permissions-matrix.md`
- `permissions_rbac.sql`

## 1. Overview

The Borrowers module manages customer records for people or businesses that can apply for loans. A borrower record stores identity information, contact details, branch ownership, optional loan officer assignment, employment or business profile, status, and uploaded photo/document references.

Business objective:

The module gives IAM Finance a central borrower profile that can later be used by loan applications, borrower groups, borrower documents, loan monitoring, collection sheets, guarantors, collateral, and reporting.

Why it exists:

Loans are not created directly against free text customer names. They reference a borrower record through `borrower_id`, allowing the system to reuse borrower identity and contact information across the lending lifecycle.

How it fits into the finance system:

Borrower registration is an upstream workflow. A borrower can be created first, optionally assigned to a loan officer, attached to a branch, given documents, placed into borrower groups, and then selected during loan application creation.

## 2. Business Concepts

Borrower:

A registered customer or client who can apply for one or more loans. In the backend, this is the `Borrower` entity mapped to the `borrowers` table.

Client number:

A unique borrower identifier stored in `client_number`. It may be submitted by the frontend or generated automatically from the `BORROWER` number sequence when omitted.

Branch:

The organizational branch that owns the borrower record. `branch_id` is required when creating a borrower.

Assigned loan officer:

The loan officer responsible for the borrower. This is optional and stored through `assigned_loan_officer_id`.

Borrower photo:

An optional stored image path. The backend accepts an already stored path in JSON or an uploaded image file in multipart requests.

Borrower document:

A related document record created through the borrower documents module. Multipart borrower creation can upload up to three documents and create document metadata after the borrower is saved.

Borrower status:

The current state of the borrower record. Implemented values are `ACTIVE`, `INACTIVE`, `SUSPENDED`, and `PENDING_APPROVAL`.

Working status:

Employment status of the borrower. Implemented values are `EMPLOYED`, `SELF_EMPLOYED`, `UNEMPLOYED`, `STUDENT`, and `RETIRED`.

## 3. Database Mapping

Primary table:

`borrowers`

Primary key:

`id`

Important relationships:

| Relationship | Column | Target Table | Required | Backend Mapping |
|---|---|---|---|---|
| Borrower belongs to branch | `branch_id` | `branches.id` | Yes | `@ManyToOne(optional = false)` |
| Borrower assigned to loan officer | `assigned_loan_officer_id` | `loan_officers.id` | No | `@ManyToOne` |
| Borrower created by user | `created_by` | `users.id` | No | `@ManyToOne` |
| Borrower may have documents | `borrower_documents.borrower_id` | `borrowers.id` | Yes on document | Separate module |
| Borrower may have loans | `loans.borrower_id` | `borrowers.id` | Yes on loan | Separate module |
| Borrower may belong to groups | `borrower_group_members.borrower_id` | `borrowers.id` | Yes on membership | Separate module |

Unique constraints:

| Constraint | Column |
|---|---|
| `uk_borrowers_client_number` | `client_number` |

Repository methods:

- `findByClientNumber(String clientNumber)`
- `existsByClientNumber(String clientNumber)`
- `existsByClientNumberAndIdNot(String clientNumber, Long id)`

Notes:

The entity maps `identification_number`. Some older SQL dumps also contain `assigned_officer` or `unique_number`; the active Java entity uses `assigned_loan_officer_id` and `identification_number`.

SQL relationship understanding:

These examples are for AI reasoning and developer understanding. They describe where borrower-related data comes from; they are not a recommendation that the assistant should execute SQL directly.

Borrower with branch:

```sql
SELECT b.id,
       b.client_number,
       b.first_name,
       b.last_name,
       br.name AS branch_name
FROM borrowers b
JOIN branches br ON br.id = b.branch_id
WHERE b.id = :borrowerId;
```

Borrower with assigned loan officer:

```sql
SELECT b.id,
       b.client_number,
       b.first_name,
       b.last_name,
       lo.first_name AS officer_first_name,
       lo.last_name AS officer_last_name
FROM borrowers b
LEFT JOIN loan_officers lo ON lo.id = b.assigned_loan_officer_id
WHERE b.id = :borrowerId;
```

Borrower loans:

```sql
SELECT b.id AS borrower_id,
       b.client_number,
       l.id AS loan_id,
       l.loan_number,
       l.status,
       l.loan_balance
FROM borrowers b
JOIN loans l ON l.borrower_id = b.id
WHERE b.id = :borrowerId;
```

Borrower documents:

```sql
SELECT b.id AS borrower_id,
       b.client_number,
       bd.id AS document_id,
       bd.document_name,
       bd.file_path,
       bd.status
FROM borrowers b
JOIN borrower_documents bd ON bd.borrower_id = b.id
WHERE b.id = :borrowerId;
```

## 4. Entity Fields

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | `Long` | System | No | Auto increment | Primary key | Generated by database | `1` |
| `branch` | `branch_id` | `Branch` | Yes | No | None | Branch that owns borrower | Create requires branch lookup; missing branch throws `Branch is required`; unknown branch throws `Branch not found` | `1` |
| `clientNumber` | `client_number` | `String(20)` | Yes | No | Generated if omitted | Unique borrower number | If supplied on create, must be unique; update cannot be blank and must be unique excluding current borrower | `BRW-100001` |
| `title` | `title` | Enum/string(20) | No | Yes | `null` | Borrower title | Supported values: `MR`, `MRS`, `MISS`, `DR`, `PROF`, `CHIEF`, `ALHAJI`, `ALHAJA`; multipart also accepts database labels such as `Mr` | `MR` |
| `firstName` | `first_name` | `String(100)` | Yes | No | None | First name | Create requires nonblank; update cannot set blank | `Jean` |
| `middleName` | `middle_name` | `String(100)` | No | Yes | `null` | Middle name | No explicit backend validation | `Paul` |
| `lastName` | `last_name` | `String(100)` | Yes | No | None | Last name | Create requires nonblank; update cannot set blank | `Ndayisaba` |
| `borrowerPhoto` | `borrower_photo` | `String(500)` | No | Yes | `null` | Stored file path for borrower photo | Multipart upload must have content type starting with `image/` | `/uploads/borrowers/photos/file.png` |
| `gender` | `gender` | Enum/string(20) | Yes | No | None | Borrower gender | Create requires value; supported values: `MALE`, `FEMALE`, `OTHER`; multipart also accepts `male`, `female`, `other` | `MALE` |
| `maritalStatus` | `marital_status` | Enum/string(20) | No | Yes | `null` | Marital status | Supported values: `SINGLE`, `MARRIED`, `DIVORCED`, `WIDOWED`, `SEPARATED` | `MARRIED` |
| `dateOfBirth` | `date_of_birth` | `LocalDate` | No | Yes | `null` | Date of birth | Expected format `yyyy-MM-dd`; no age validation implemented | `1990-03-15` |
| `IdentificationNumber` | `identification_number` | `String(50)` | No | Yes | `null` | National or identity number | No uniqueness validation implemented | `1199080000000000` |
| `mobile` | `mobile` | `String(15)` | Yes | No | None | Primary mobile number | Create requires nonblank; update cannot set blank | `+250788123456` |
| `telephone` | `telephone` | `String(15)` | No | Yes | `null` | Secondary phone | No explicit backend validation | `+250788123456` |
| `email` | `email` | `String(100)` | No | Yes | `null` | Email address | No email format validation implemented | `jean@example.com` |
| `address` | `address` | `TEXT` | No | Yes | `null` | Physical address | No explicit backend validation | `Kigali` |
| `city` | `city` | `String(100)` | No | Yes | `null` | City | No explicit backend validation | `Kigali` |
| `provinceState` | `province_state` | `String(100)` | No | Yes | `null` | Province or state | No explicit backend validation | `Kigali` |
| `country` | `country` | `String(100)` | No | Yes | `Rwanda` | Country | Create uses default `Rwanda` when request country is blank; update can set provided value | `Rwanda` |
| `zipcode` | `zipcode` | `String(20)` | No | Yes | `null` | Postal or ZIP code | No explicit backend validation | `00000` |
| `businessName` | `business_name` | `String(200)` | No | Yes | `null` | Borrower's business name | No explicit backend validation | `Jean Shop` |
| `workingStatus` | `working_status` | Enum/string(30) | No | Yes | `null` | Employment status | Supported values: `EMPLOYED`, `SELF_EMPLOYED`, `UNEMPLOYED`, `STUDENT`, `RETIRED` | `SELF_EMPLOYED` |
| `occupation` | `occupation` | `String(100)` | No | Yes | `null` | Job or business activity | No explicit backend validation | `Trader` |
| `monthlyIncome` | `monthly_income` | `BigDecimal(15,2)` | No | Yes | `null` | Monthly income | No positive-number validation implemented | `250000.00` |
| `employerName` | `employer_name` | `String(200)` | No | Yes | `null` | Employer name | No explicit backend validation | `NBG Ltd` |
| `employerAddress` | `employer_address` | `TEXT` | No | Yes | `null` | Employer address | No explicit backend validation | `Kigali` |
| `description` | `description` | `TEXT` | No | Yes | `null` | Notes about borrower | No explicit backend validation | `Retail borrower` |
| `status` | `status` | Enum/string(30) | Yes | No | `PENDING_APPROVAL` | Borrower status | If omitted on create, default remains `PENDING_APPROVAL` | `PENDING_APPROVAL` |
| `assignedOfficer` | `assigned_loan_officer_id` | `LoanOfficer` | No | Yes | `null` | Responsible loan officer | If provided, loan officer must exist | `1` |
| `createdBy` | `created_by` | `User` | No | Yes | `null` | User who created borrower | If provided, user must exist | `1` |
| `createdAt` | `created_at` | `LocalDateTime` | System | No | Current timestamp | Creation timestamp | Set by `@PrePersist` | `2026-07-23T10:00:00` |
| `updatedAt` | `updated_at` | `LocalDateTime` | System | No | Current timestamp | Last update timestamp | Set by `@PrePersist` and `@PreUpdate` | `2026-07-23T10:00:00` |

DTO naming caution:

The Java field is named `IdentificationNumber` with an uppercase `I`, so Lombok generates `getIdentificationNumber()` and `setIdentificationNumber(...)`. JSON examples in `api-doc.md` use `identificationNumber`. Multipart controller parameters are named `IdentificationNumber`.

Sample borrower records:

Sample JSON record:

```json
{
  "id": 1,
  "branchId": 2,
  "branchName": "Kigali Main Branch",
  "clientNumber": "BRW-0001",
  "title": "MR",
  "firstName": "Jean",
  "middleName": "Paul",
  "lastName": "Ndayisaba",
  "gender": "MALE",
  "maritalStatus": "MARRIED",
  "dateOfBirth": "1990-03-15",
  "identificationNumber": "1199080000000000",
  "mobile": "+250788123456",
  "email": "jean@example.com",
  "address": "Kigali",
  "city": "Kigali",
  "country": "Rwanda",
  "businessName": "Jean Shop",
  "workingStatus": "SELF_EMPLOYED",
  "occupation": "Trader",
  "monthlyIncome": 250000.00,
  "status": "PENDING_APPROVAL",
  "assignedOfficerId": 1,
  "assignedOfficerName": "Jean Bizimana"
}
```

Synthetic dataset seed example:

| Field | Value |
|---|---|
| Borrower number | `BRW-100001` |
| Full name | `Jean Paul Ndayisaba` |
| Phone | `+250788123456` |
| Branch | `Kigali Main Branch` |
| Loan officer | `Jean Bizimana` |
| Working status | `SELF_EMPLOYED` |
| Business | `Jean Shop` |
| Monthly income | `250000.00` |
| Status | `PENDING_APPROVAL` |

## 5. Business Workflow

Standard borrower registration workflow:

```mermaid
flowchart TD
    A[Start borrower registration] --> B[Submit JSON or multipart request]
    B --> C{Required fields present?}
    C -- No --> D[Return BadRequestException]
    C -- Yes --> E{Client number supplied?}
    E -- No --> F[Generate client number from BORROWER sequence]
    E -- Yes --> G{Client number unique?}
    G -- No --> H[Return duplicate client number error]
    G -- Yes --> I[Resolve branch, loan officer, created by user]
    F --> I
    I --> J[Save borrower]
    J --> K{Multipart documents provided?}
    K -- No --> L[Return borrower response]
    K -- Yes --> M[Validate document name and type]
    M --> N[Store document file and create borrower document]
    N --> L
```

Update workflow:

```mermaid
flowchart TD
    A[Load borrower by ID] --> B{Borrower exists?}
    B -- No --> C[ResourceNotFoundException]
    B -- Yes --> D[Validate nonblank protected fields]
    D --> E[Apply only non-null request fields]
    E --> F[Resolve changed branch, officer, or user if provided]
    F --> G[Save borrower]
    G --> H[Return borrower response]
```

Delete workflow:

```mermaid
flowchart TD
    A[DELETE /api/borrowers/{id}] --> B[Load borrower]
    B --> C{Exists?}
    C -- No --> D[ResourceNotFoundException]
    C -- Yes --> E[Repository delete]
    E --> F[Return success]
```

Status note:

The backend stores borrower status but does not implement a dedicated borrower approval workflow endpoint. Status can be set through create or update if the caller has access to those APIs.

Borrower status state model:

The backend currently stores borrower status and allows create/update to set it. It does not enforce a dedicated transition endpoint.

```mermaid
stateDiagram-v2
    [*] --> PENDING_APPROVAL: Default on create
    PENDING_APPROVAL --> ACTIVE: Status changed through update/create payload
    PENDING_APPROVAL --> INACTIVE: Status changed through update/create payload
    PENDING_APPROVAL --> SUSPENDED: Status changed through update/create payload
    ACTIVE --> INACTIVE: Status changed through update payload
    ACTIVE --> SUSPENDED: Status changed through update payload
    INACTIVE --> ACTIVE: Status changed through update payload
    SUSPENDED --> ACTIVE: Status changed through update payload
```

Implemented transition rule:

The service does not restrict status transitions. Any supported `BorrowerStatus` can be supplied on create or update.

Not implemented:

- No borrower approval action endpoint.
- No blacklist status.
- No backend rule preventing loan application for inactive or suspended borrowers was found in this module.

Business scenarios:

Scenario 1: Register a new borrower with required fields only.

Steps:

1. User opens borrower registration.
2. User enters branch, first name, last name, gender, and mobile.
3. User leaves client number blank.
4. Backend generates a client number using the `BORROWER` sequence.
5. Backend saves the borrower with default status `PENDING_APPROVAL`.

Expected result:

The borrower record is created and can be retrieved from `GET /api/borrowers/{id}`.

Scenario 2: Register a borrower with photo and identity documents.

Steps:

1. User submits multipart `POST /api/borrowers`.
2. User includes an image file as `borrowerPhoto`, `photo`, or `image`.
3. User includes `document1`, `document1Name`, and `document1TypeId`.
4. Backend stores the photo under `borrowers/photos`.
5. Backend saves the borrower.
6. Backend stores the document under `borrower-documents`.
7. Backend creates the borrower document record.

Expected result:

The borrower response includes the stored photo path, and document metadata is created through the borrower documents service.

Scenario 3: Update borrower branch or loan officer.

Steps:

1. User opens borrower edit page.
2. User changes `branchId` or `assignedOfficerId`.
3. Backend verifies the branch or loan officer exists.
4. Backend updates only the non-null submitted fields.

Expected result:

Borrower branch or assigned loan officer changes without overwriting omitted fields.

Scenario 4: Try to create a borrower with an existing client number.

Steps:

1. User submits `clientNumber` already used by another borrower.
2. Backend checks `existsByClientNumber`.
3. Backend rejects the request.

Expected result:

The API returns `Borrower client number already exists`.

Scenario 5: Try to delete a borrower that has related records.

Steps:

1. User calls `DELETE /api/borrowers/{id}`.
2. Backend calls repository delete.
3. Database checks foreign keys.

Expected result:

If child records exist, the database may reject deletion with a constraint error. The borrower service does not currently convert that dependency failure into a custom business message.

## 6. Business Rules

- A borrower must belong to an existing branch.
- A borrower must have a first name.
- A borrower must have a last name.
- A borrower must have a gender.
- A borrower must have a mobile number.
- A borrower must have a unique client number.
- If no client number is provided, the backend attempts to generate one from the `BORROWER` number sequence.
- The backend attempts client number generation up to five times before throwing `Unable to generate a unique client number`.
- A supplied `createdById` must reference an existing user.
- A supplied `assignedOfficerId` must reference an existing loan officer.
- Multipart borrower photo upload must be an image file.
- Multipart borrower creation can create up to three borrower documents after borrower creation.
- If a multipart document file is provided, its document name and document type ID are required.
- Borrower delete is implemented as a direct repository delete. No custom service-level dependency cleanup is implemented in the borrower service.
- Borrower status defaults to `PENDING_APPROVAL` when not provided.

Decision rules:

These rules separate implemented backend behavior from recommended AI reasoning.

Implemented:

| IF | THEN |
|---|---|
| `branchId` is missing during create | Reject with `Branch is required` |
| `branchId` does not match an existing branch | Reject with `Branch not found` |
| `firstName` is blank during create | Reject with `Borrower first name is required` |
| `lastName` is blank during create | Reject with `Borrower last name is required` |
| `gender` is missing during create | Reject with `Borrower gender is required` |
| `mobile` is blank during create | Reject with `Borrower mobile is required` |
| `clientNumber` is missing or blank during create | Generate a client number from the `BORROWER` sequence |
| Supplied `clientNumber` already exists | Reject with `Borrower client number already exists` |
| Update includes blank `clientNumber` | Reject with `Borrower client number cannot be empty` |
| Update includes blank `firstName` | Reject with `Borrower first name cannot be empty` |
| Update includes blank `lastName` | Reject with `Borrower last name cannot be empty` |
| Update includes blank `mobile` | Reject with `Borrower mobile cannot be empty` |
| Multipart photo is not an image | Reject with `Borrower photo must be an image file` |
| Multipart document file is provided without document name | Reject with `Document name is required when document file is provided` |
| Multipart document file is provided without document type ID | Reject with `Document type ID is required when document file is provided` |

Not implemented in this module:

| Proposed Rule | Current Status |
|---|---|
| IF national ID already exists, reject duplicate borrower | Not implemented; `identification_number` has no unique validation in borrower service |
| IF borrower is inactive, prevent loan application | Not implemented in borrower service |
| IF borrower is suspended, prevent approval | Not implemented in borrower service |
| IF borrower is blacklisted, prevent workflow | Not implemented; no `BLACKLISTED` borrower status exists |
| IF borrower documents are incomplete, block loan application | Not implemented in borrower service |

## 7. Validation Rules

Backend validations implemented in `BorrowerServiceImpl`:

| Operation | Rule | Error Message |
|---|---|---|
| Create | Request body must not be null | `Borrower request is required` |
| Create | First name must not be blank | `Borrower first name is required` |
| Create | Last name must not be blank | `Borrower last name is required` |
| Create | Gender must not be null | `Borrower gender is required` |
| Create | Mobile must not be blank | `Borrower mobile is required` |
| Create | Supplied client number must be unique | `Borrower client number already exists` |
| Create | Branch ID is required and branch must exist | `Branch is required`, `Branch not found` |
| Create/update | Supplied loan officer must exist | `Loan officer not found` |
| Create/update | Supplied user must exist | `User not found` |
| Update | Request body must not be null | `Borrower request is required` |
| Update | Client number cannot be changed to blank | `Borrower client number cannot be empty` |
| Update | Client number must remain unique | `Borrower client number already exists` |
| Update | First name cannot be changed to blank | `Borrower first name cannot be empty` |
| Update | Last name cannot be changed to blank | `Borrower last name cannot be empty` |
| Update | Mobile cannot be changed to blank | `Borrower mobile cannot be empty` |
| Multipart photo | Photo content type must start with `image/` | `Borrower photo must be an image file` |
| Multipart documents | Document name required when file provided | `Document name is required when document file is provided` |
| Multipart documents | Document type ID required when file provided | `Document type ID is required when document file is provided` |

Database constraints:

- `branch_id` is non-null.
- `client_number` is non-null and unique.
- `first_name` is non-null.
- `last_name` is non-null.
- `gender` is non-null.
- `mobile` is non-null.
- `status` is non-null.
- `created_at` and `updated_at` are non-null in the entity lifecycle.

Frontend validations:

Status: Partially documented outside this backend. The backend supports required fields and enum parsing; frontend-specific form validations should mirror backend rules.

## 8. Permissions

The permission catalog defines borrower record permissions. Backend endpoint annotations were not found in the borrower controller, so enforcement may be global, interceptor-based, frontend-based, or pending depending on the current security implementation.

Borrower record permissions from `permissions-matrix.md`:

| Permission | Description |
|---|---|
| `borrowers.records.view` | View borrower list |
| `borrowers.records.create` | Register borrower |
| `borrowers.records.update` | Edit borrower |
| `borrowers.records.delete` | Delete borrower |
| `borrowers.records.view_details` | Open borrower profile/details |
| `borrowers.records.upload_photo` | Upload borrower photo |
| `borrowers.records.upload_required_documents` | Upload borrower required registration documents |
| `borrowers.records.move_branch` | Move borrower to another branch |
| `borrowers.records.restrict` | Add borrower restrictions |
| `borrowers.records.export` | Export borrower list |

Permissions seeded by `permissions_rbac.sql`:

The core SQL generates basic CRUD permissions for the `borrowers.records` feature using `view`, `create`, `update`, and `delete` actions. The extended permissions in the matrix should be treated as documented permission intentions unless confirmed in the database seed.

Role mapping:

Status: Not fully documented in backend source for this module. Roles receive permissions through RBAC tables: `permission_modules`, `permission_features`, `permission_actions`, `permissions`, `role_permissions`, `user_roles`, and `user_permission_overrides`.

## 9. Accounting Impact

Status: No direct accounting journal entry is implemented for borrower creation, update, or deletion.

Borrower records are master data. They do not debit or credit accounts by themselves. Accounting impact begins later when borrower-linked loan workflows occur, such as loan disbursement, repayment, penalties, expense posting, or journal entries.

AI guidance:

Do not tell users that registering a borrower creates accounting entries. It does not.

## 10. API Documentation

Base URL:

`http://localhost:8080`

Security:

All borrower endpoints require `Authorization: Bearer <token>` according to `api-doc.md`.

Response wrapper:

```json
{
  "success": true,
  "message": "Message here",
  "data": {}
}
```

### Create Borrower - JSON

```http
POST /api/borrowers
Authorization: Bearer <token>
Content-Type: application/json
```

Request body:

```json
{
  "branchId": 1,
  "clientNumber": "BRW-0001",
  "title": "MR",
  "firstName": "Jean",
  "middleName": "Paul",
  "lastName": "Ndayisaba",
  "borrowerPhoto": "/uploads/borrowers/photos/example.jpg",
  "gender": "MALE",
  "maritalStatus": "MARRIED",
  "dateOfBirth": "1990-03-15",
  "identificationNumber": "1199080000000000",
  "mobile": "+250788123456",
  "telephone": "+250788123456",
  "email": "jean@example.com",
  "address": "Kigali",
  "city": "Kigali",
  "provinceState": "Kigali",
  "country": "Rwanda",
  "zipcode": null,
  "businessName": "Jean Shop",
  "workingStatus": "SELF_EMPLOYED",
  "occupation": "Trader",
  "monthlyIncome": 250000.00,
  "employerName": null,
  "employerAddress": null,
  "description": "Retail borrower",
  "status": "PENDING_APPROVAL",
  "assignedOfficerId": 1,
  "createdById": 1
}
```

Response:

```json
{
  "success": true,
  "message": "Borrower created successfully",
  "data": {
    "id": 1,
    "branchId": 1,
    "branchName": "Kigali Main Branch",
    "clientNumber": "BRW-100001",
    "title": "MR",
    "firstName": "Jean",
    "middleName": "Paul",
    "lastName": "Ndayisaba",
    "borrowerPhoto": "/uploads/borrowers/photos/example.jpg",
    "gender": "MALE",
    "maritalStatus": "MARRIED",
    "dateOfBirth": "1990-03-15",
    "identificationNumber": "1199080000000000",
    "mobile": "+250788123456",
    "telephone": "+250788123456",
    "email": "jean@example.com",
    "address": "Kigali",
    "city": "Kigali",
    "provinceState": "Kigali",
    "country": "Rwanda",
    "zipcode": null,
    "businessName": "Jean Shop",
    "workingStatus": "SELF_EMPLOYED",
    "occupation": "Trader",
    "monthlyIncome": 250000.00,
    "employerName": null,
    "employerAddress": null,
    "description": "Retail borrower",
    "status": "PENDING_APPROVAL",
    "assignedOfficerId": 1,
    "assignedOfficerName": "Jean Bizimana",
    "createdById": 1,
    "createdByName": "Jane Admin",
    "createdAt": "2026-07-23T10:00:00",
    "updatedAt": "2026-07-23T10:00:00"
  }
}
```

### Create Borrower - Multipart With Photo And Documents

```http
POST /api/borrowers
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Borrower form fields:

- `branchId`
- `clientNumber`
- `title`
- `firstName`
- `middleName`
- `lastName`
- `gender`
- `maritalStatus`
- `dateOfBirth`
- `IdentificationNumber`
- `mobile`
- `telephone`
- `email`
- `address`
- `city`
- `provinceState`
- `country`
- `zipcode`
- `businessName`
- `workingStatus`
- `occupation`
- `monthlyIncome`
- `employerName`
- `employerAddress`
- `description`
- `status`
- `assignedOfficerId`
- `createdById`

Photo fields:

The backend accepts the first non-empty file among:

- `borrowerPhoto`
- `photo`
- `image`

Document fields:

- `document1`, `document1Name`, `document1TypeId`
- `document2`, `document2Name`, `document2TypeId`
- `document3`, `document3Name`, `document3TypeId`

### Get Borrowers

```http
GET /api/borrowers?page=0&size=10
Authorization: Bearer <token>
```

Returns a paginated `PageResponse<BorrowerResponse>`.

### Get Borrower By ID

```http
GET /api/borrowers/{id}
Authorization: Bearer <token>
```

Errors:

- `Borrower not found`

### Update Borrower - JSON

```http
PUT /api/borrowers/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Only non-null fields are applied.

### Update Borrower - Multipart Photo

```http
PUT /api/borrowers/{id}
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Accepts the same borrower fields as multipart create and one photo field. It does not create borrower document records during update.

### Delete Borrower

```http
DELETE /api/borrowers/{id}
Authorization: Bearer <token>
```

Response:

```json
{
  "success": true,
  "message": "Borrower deleted successfully",
  "data": null
}
```

Important delete note:

The borrower service does not implement custom dependency checks before delete. If loans, documents, group memberships, or other child records reference the borrower, database constraints may block deletion.

## 11. AI Tool Mapping

Suggested AI tools for a future assistant:

| Tool | Purpose | Inputs | Outputs |
|---|---|---|---|
| `searchBorrowers()` | Find borrowers by page or future filters | `page`, `size`, optional search filters if implemented later | Paginated borrower list |
| `getBorrower()` | Retrieve one borrower profile | `borrowerId` | Borrower details |
| `createBorrower()` | Register a borrower from structured data | Borrower fields | Created borrower |
| `updateBorrower()` | Update borrower profile | `borrowerId`, changed fields | Updated borrower |
| `deleteBorrower()` | Delete borrower record | `borrowerId` | Success or constraint error |
| `uploadBorrowerPhoto()` | Upload and attach borrower photo | `borrowerId` or create payload, image file | Updated borrower photo path |
| `createBorrowerWithDocuments()` | Register borrower with photo and up to three documents | Multipart borrower fields and files | Borrower plus created document records |
| `getBorrowerLoans()` | Retrieve loans for a borrower | `borrowerId` | Loan list; implemented through loan module if endpoint exists |
| `getBorrowerDocuments()` | Retrieve borrower documents | `borrowerId` or document search criteria | Borrower document list; implemented through borrower documents module |
| `getBorrowerGroups()` | Retrieve borrower group memberships | `borrowerId` | Group membership records; implemented through borrower groups module |

Tool implementation caution:

Only expose tools that map to implemented endpoints. Some suggested tools require related-module endpoints and should be verified before production use.

AI tool call policy:

| User Intent | Tool To Use | Use When | Example User Request | Expected AI Action |
|---|---|---|---|---|
| List borrowers | `searchBorrowers()` | User asks for borrowers without a specific ID | `Show me borrowers` | Call paginated borrower list endpoint |
| Open borrower profile | `getBorrower()` | User gives borrower ID or selected borrower from search results | `Open borrower 7` | Call `GET /api/borrowers/7` |
| Find borrower by name | `searchBorrowers()` | User gives a name but no ID | `Show Jean's information` | Search/list borrowers, match Jean, ask for clarification if multiple |
| Register borrower | `createBorrower()` | User provides required borrower fields | `Create borrower Jean Ndayisaba` | Validate required fields, then call create endpoint |
| Register borrower with files | `createBorrowerWithDocuments()` | User includes photo or documents | `Add borrower with national ID` | Use multipart create; include document metadata |
| Change borrower details | `updateBorrower()` | User asks to edit borrower fields | `Change Jean's phone number` | Identify borrower, send only changed fields |
| Upload borrower photo | `uploadBorrowerPhoto()` | User asks to add or replace photo | `Upload this photo for borrower 7` | Use multipart update or create flow |
| Delete borrower | `deleteBorrower()` | User explicitly asks to remove borrower | `Delete borrower 7` | Warn if related records may block deletion, then call delete if confirmed |
| Explain borrower error | No write tool first | User provides API error | `Why client number already exists?` | Explain cause and fix from validation rules |
| Summarize borrower lending context | `getBorrower()`, then related loan tools | User asks for borrower summary including loans | `Summarize Jean's loans` | Fetch borrower, fetch loans from loan module, combine results |

Tool safety rules:

- Do not create a borrower if required fields are missing; ask for missing data.
- Do not assume duplicate National ID validation exists; it is not implemented.
- Do not tell the user borrower delete is safe when related loans or documents may exist.
- Do not claim borrower creation posts accounting entries.
- When multiple borrowers match a name, ask the user to choose before updating or deleting.

## 12. Navigation

Frontend routes from `permissions-matrix.md`:

| Route | Purpose |
|---|---|
| `/dashboard/borrowers` | Borrower list |
| `/dashboard/borrowers/register` | Borrower registration |
| `/dashboard/borrowers/:borrowerId/edit` | Borrower edit page |

Related frontend routes:

| Route | Purpose |
|---|---|
| `/dashboard/borrower-documents` | Borrower document records |
| `/dashboard/borrower-groups` | Borrower groups |
| `/dashboard/borrower-group-members` | Borrower group memberships |
| `/dashboard/loans/application` | Create loan application using borrower |
| `/dashboard/loans/:loanId` | Loan details containing borrower summary |

Navigation context:

| If User Says | Navigate To | Required Context |
|---|---|---|
| `Open borrowers` | `/dashboard/borrowers` | None |
| `Show borrower list` | `/dashboard/borrowers` | None |
| `Register borrower` | `/dashboard/borrowers/register` | None |
| `Add new client` | `/dashboard/borrowers/register` | None |
| `Edit this borrower` | `/dashboard/borrowers/:borrowerId/edit` | `borrowerId` |
| `Open borrower documents` | `/dashboard/borrower-documents` | Optional borrower context |
| `Open borrower groups` | `/dashboard/borrower-groups` | None |
| `Create loan for this borrower` | `/dashboard/loans/application` | Borrower should already be selected or passed as context |
| `Open loan details for this borrower` | `/dashboard/loans/:loanId` | `loanId`; if only borrower is known, retrieve borrower loans first |

Navigator AI behavior:

If the user asks to open or edit a borrower without an ID, the AI should search borrowers first, then navigate only after a single borrower is identified.

## 13. Example User Questions

1. How do I create a borrower?
2. What fields are required when registering a borrower?
3. Can the system generate the borrower client number automatically?
4. Why am I getting `Borrower first name is required`?
5. Why am I getting `Borrower last name is required`?
6. Why am I getting `Borrower gender is required`?
7. Why am I getting `Borrower mobile is required`?
8. Why does borrower creation fail with `Branch is required`?
9. Why does borrower creation fail with `Branch not found`?
10. Why does borrower creation fail with duplicate client number?
11. How do I upload a borrower photo?
12. What file types are accepted for borrower photos?
13. Can I use `photo` instead of `borrowerPhoto` in multipart upload?
14. Can I use `image` instead of `borrowerPhoto` in multipart upload?
15. How many borrower documents can I upload during borrower creation?
16. Why does document upload say document name is required?
17. Why does document upload say document type ID is required?
18. How do I update a borrower?
19. Which borrower fields can be updated?
20. Can I move a borrower to another branch?
21. Can I assign a borrower to a loan officer?
22. Why does assigning a loan officer fail?
23. Can I delete a borrower?
24. Why does deleting a borrower fail because of database constraints?
25. What is the default borrower status?
26. What borrower statuses are supported?
27. What gender values are supported?
28. What marital status values are supported?
29. What working status values are supported?
30. What title values are supported?
31. What is the difference between `mobile` and `telephone`?
32. Is email required for a borrower?
33. Is date of birth required for a borrower?
34. Does the backend validate borrower age?
35. Does borrower registration create journal entries?
36. Does borrower registration affect accounting reports?
37. How do I find a borrower by ID?
38. How do I list borrowers with pagination?
39. What does `assignedOfficerName` mean in borrower response?
40. What does `createdByName` mean in borrower response?
41. Why is country defaulting to Rwanda?
42. Can a borrower be self-employed?
43. Can a borrower be unemployed?
44. Can a borrower have no business name?
45. Can a borrower have multiple loans?
46. Can a borrower belong to a borrower group?
47. Can borrower documents be uploaded separately?
48. Which permissions control borrower registration?
49. Which permission controls borrower deletion?
50. Which frontend route opens borrower registration?
51. How should an AI assistant summarize a borrower?
52. How should an AI assistant explain borrower validation errors?
53. How do I fix `Borrower client number cannot be empty`?
54. Why does the API show `identificationNumber` but multipart uses `IdentificationNumber`?
55. What related modules depend on borrower records?

## 14. AI Reasoning Guide

When a user asks to show borrower details:

1. Identify the borrower by ID, client number, or name if a search tool exists.
2. Call `GET /api/borrowers/{id}` when the ID is known.
3. Return identity, contact, branch, loan officer, status, and timestamps.
4. If the user asks for loans, call loan-module endpoints separately.
5. If the user asks for documents, call borrower-document endpoints separately.

When a user asks why borrower creation failed:

1. Inspect the backend error message.
2. Map the message to validation rules in section 7.
3. Check required fields: `branchId`, `firstName`, `lastName`, `gender`, `mobile`.
4. Check foreign keys: branch, loan officer, created by user.
5. Check duplicate client number.
6. For multipart, check photo content type and document metadata.

When a user asks whether borrower registration affects accounting:

1. State that borrower registration is master data.
2. Explain that no journal entry is implemented for borrower CRUD.
3. Point them to loan disbursement or repayment for accounting effects.

When a user asks to delete a borrower:

1. Confirm borrower ID.
2. Explain deletion can fail if related records exist.
3. If deletion fails, identify dependent records such as loans, documents, or group memberships.
4. Recommend preserving borrower records when historical loans exist.

AI response examples:

User:

```text
Show Jean's information.
```

AI reasoning:

1. Search borrowers for `Jean`.
2. If one result exists, call `getBorrower(id)`.
3. If several results exist, ask the user to choose by client number, phone, or branch.
4. Return borrower profile summary.
5. Offer related actions such as open loans or documents only if tools/routes exist.

AI response style:

```text
I found Jean Ndayisaba, client number BRW-0001, assigned to Kigali Main Branch.
Mobile: +250788123456
Status: PENDING_APPROVAL
Loan officer: Jean Bizimana
Business: Jean Shop
Monthly income: RWF 250,000.00
```

User:

```text
Why can't I create this borrower?
```

AI reasoning:

1. Read the API error message.
2. Match it to the validation table.
3. Explain the exact missing or invalid field.
4. Provide corrected payload guidance.

AI response style:

```text
The backend rejected the request because `mobile` is required. Add a nonblank `mobile` value such as `+250788123456`, then retry borrower creation.
```

User:

```text
Create a loan for this borrower.
```

AI reasoning:

1. Confirm borrower identity.
2. Navigate to `/dashboard/loans/application` or call the loan creation workflow if implemented as a tool.
3. Use borrower ID in the loan application.
4. Do not assume borrower status blocks the loan unless a loan service rule confirms it.

User:

```text
Delete borrower BRW-100001.
```

AI reasoning:

1. Search borrower by client number.
2. Confirm the exact borrower.
3. Warn that related records may block deletion.
4. Call delete only after confirmation if the AI environment requires confirmation for destructive actions.

## 15. Related Modules

| Module | Relationship |
|---|---|
| Branches | Every borrower belongs to one branch |
| Loan Officers | Borrower may be assigned to one loan officer |
| Users | Borrower may reference the creating user |
| Borrower Documents | Borrower may have identity or supporting documents |
| Borrower Groups | Borrower may be a member of a group |
| Loan Applications | Loans require a borrower |
| Loan Approval | Borrower profile can support approval decisions |
| Loan Disbursement | Disbursed loans are linked back to borrower |
| Repayments | Borrower context appears through loan repayment records |
| Collection Sheets | Collection reports show borrower name and phone |
| Loan Monitoring | Dues, arrears, and past maturity reports include borrower details |
| Guarantors | Guarantors relate to loans taken by borrowers |
| Collateral | Collateral can secure borrower loans |
| Reports | Borrower data appears in operational and loan reports |

## 16. Keywords

borrower, borrowers, client, customer, member, applicant, loan applicant, borrower registration, customer registration, client registration, borrower profile, customer profile, client profile, borrower record, client record, borrower list, borrower details, borrower edit, borrower delete, borrower photo, borrower image, borrower document, identity document, national ID, identification number, client number, borrower number, branch borrower, assigned loan officer, borrower branch, borrower status, pending approval, active borrower, inactive borrower, suspended borrower, mobile number, borrower phone, borrower email, borrower address, borrower city, borrower country, borrower occupation, borrower income, monthly income, employer name, employer address, business name, self employed, employed, unemployed, borrower group, group member, loan customer, loan borrower, loan client.

Synonyms and user vocabulary:

| System Term | Common User Terms |
|---|---|
| Borrower | customer, client, member, applicant, debtor, loan customer, loan client |
| Client number | borrower number, customer number, member number, borrower code, client code |
| Mobile | phone, telephone, contact number, mobile number |
| Branch | office, location, service branch |
| Loan officer | officer, field officer, credit officer, assigned officer, account officer |
| Borrower photo | photo, profile picture, customer image, client photo |
| Identification number | national ID, ID number, identity number, document number |
| Working status | employment status, job status, work status |
| Business name | shop name, company name, trading name |
| Monthly income | income, salary, earnings, monthly earnings |
| Borrower documents | KYC documents, customer documents, ID documents, registration documents |
| Pending approval | waiting approval, not approved yet, pending review |
| Active | enabled, approved for use, available |
| Suspended | blocked, restricted, stopped |

## 17. FAQs

Q: Is `branchId` required?

A: Yes. The service throws `Branch is required` when `branchId` is missing.

Q: Is `clientNumber` required in the request?

A: No. If omitted or blank, the backend generates one using the `BORROWER` number sequence.

Q: Can two borrowers have the same client number?

A: No. `client_number` is unique and the service checks duplicates on create and update.

Q: Is borrower approval implemented?

A: A status field exists and defaults to `PENDING_APPROVAL`, but no dedicated borrower approval endpoint was found in this module.

Q: Does borrower creation generate accounting entries?

A: No. Borrower CRUD has no direct journal posting.

Q: Can I upload documents while creating a borrower?

A: Yes, multipart create supports up to three document files with names and document type IDs.

Q: Can I upload documents when updating a borrower?

A: Not through `PUT /api/borrowers/{id}`. Multipart update supports photo replacement. Use borrower document endpoints for documents.

Q: Why does the photo upload fail?

A: The backend requires the uploaded borrower photo content type to start with `image/`.

Q: What happens if I delete a borrower with existing loans?

A: The borrower service calls repository delete directly. If database foreign keys exist, deletion may fail with a constraint error.

Q: What is the default country?

A: The entity default is `Rwanda`, and create preserves it when the submitted country is blank.

Error scenarios for AI training:

| Scenario | Error | Cause | Resolution |
|---|---|---|---|
| User tries to create borrower without mobile | `Borrower mobile is required` | Required `mobile` field is missing or blank | Ask for borrower mobile number and retry |
| User uploads PDF as borrower photo | `Borrower photo must be an image file` | Photo upload endpoint only accepts image content types | Upload image file through `borrowerPhoto`, `photo`, or `image` |
| User creates borrower with existing client number | `Borrower client number already exists` | `client_number` must be unique | Search existing borrower or omit client number for auto-generation |
| User updates client number to blank | `Borrower client number cannot be empty` | Update payload includes blank `clientNumber` | Omit `clientNumber` or send a nonblank unique number |
| User includes document file without name | `Document name is required when document file is provided` | Multipart document metadata is incomplete | Add matching `document1Name`, `document2Name`, or `document3Name` |
| User includes document file without type | `Document type ID is required when document file is provided` | Multipart document metadata is incomplete | Add matching `document1TypeId`, `document2TypeId`, or `document3TypeId` |
| User assigns nonexistent branch | `Branch not found` | Submitted `branchId` does not exist | Select an existing branch |
| User assigns nonexistent loan officer | `Loan officer not found` | Submitted `assignedOfficerId` does not exist | Select an existing loan officer or omit assignment |
| User deletes borrower with dependent records | Database constraint error | Child records reference borrower | Remove or preserve related records according to business policy |

## 18. Common Errors

`Borrower request is required`

Cause: The JSON body is missing or null.

Fix: Send a valid JSON body or multipart form data.

`Borrower first name is required`

Cause: `firstName` is missing or blank on create.

Fix: Provide a nonblank first name.

`Borrower last name is required`

Cause: `lastName` is missing or blank on create.

Fix: Provide a nonblank last name.

`Borrower gender is required`

Cause: `gender` is missing on create.

Fix: Provide `MALE`, `FEMALE`, or `OTHER`.

`Borrower mobile is required`

Cause: `mobile` is missing or blank on create.

Fix: Provide a nonblank mobile number.

`Borrower client number already exists`

Cause: Another borrower already uses the submitted client number.

Fix: Submit a different client number or omit it so the backend generates one.

`Borrower client number cannot be empty`

Cause: Update request includes `clientNumber` as blank.

Fix: Omit `clientNumber` when not changing it, or send a nonblank unique value.

`Borrower photo must be an image file`

Cause: Multipart photo content type does not start with `image/`.

Fix: Upload a valid image file.

`Document name is required when document file is provided`

Cause: Multipart borrower creation includes `document1`, `document2`, or `document3` without the matching name field.

Fix: Add `document1Name`, `document2Name`, or `document3Name`.

`Document type ID is required when document file is provided`

Cause: Multipart borrower creation includes a document file without the matching type ID.

Fix: Add `document1TypeId`, `document2TypeId`, or `document3TypeId`.

`Branch not found`

Cause: Submitted `branchId` does not exist.

Fix: Use an existing branch ID.

`Loan officer not found`

Cause: Submitted `assignedOfficerId` does not exist.

Fix: Use an existing loan officer ID or omit the field.

## 19. Developer Notes

- `BorrowerController` exposes both JSON and multipart `POST /api/borrowers`.
- `BorrowerController` exposes both JSON and multipart `PUT /api/borrowers/{id}`.
- Multipart create can upload one borrower photo and up to three borrower documents.
- Multipart update can replace borrower photo but does not create borrower documents.
- Enum parsing for multipart is flexible: it first tries Java enum names after normalizing spaces and hyphens, then tries database values.
- JSON enum values should use Java enum names such as `SELF_EMPLOYED`.
- The entity field `IdentificationNumber` is capitalized unusually. This works with Lombok accessors but should be normalized in future refactors if API compatibility allows.
- `BorrowerMapper` always accesses `borrower.getBranch()`, so borrower records must have a valid branch.
- `BorrowerServiceImpl.deleteBorrower` does not explicitly check for child data before deleting.
- There are no `@Valid` annotations or Bean Validation constraints in the borrower DTOs; validation is service-level manual validation.
- Pagination uses `PaginationUtils.createPageRequest(page, size)`.

## 20. Future Improvements

Future Feature: Add a dedicated borrower approval workflow.

Future Feature: Add search and filters for borrower list by name, client number, mobile, branch, status, and assigned loan officer.

Future Feature: Add service-level borrower delete rules to block deletion when loans, documents, or group memberships exist and return a clear business error.

Future Feature: Add Bean Validation annotations to request DTOs.

Future Feature: Normalize `IdentificationNumber` Java field naming to `identificationNumber` while preserving API compatibility.

Future Feature: Add email and phone format validation.

Future Feature: Add age or date-of-birth validation if required by lending policy.

Future Feature: Add borrower audit history for profile changes.

Future Feature: Add document completeness checks for borrower onboarding.

Future Feature: Add borrower risk score or KYC status if compliance rules require it.
