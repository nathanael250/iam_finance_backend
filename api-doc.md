# IAM Charity Backend API Documentation

Base URL:

```text
http://localhost:8080
```

All API responses use this wrapper:

```json
{
  "success": true,
  "message": "Message here",
  "data": {}
}
```

Error response:

```json
{
  "success": false,
  "message": "Error message here",
  "data": null
}
```

## Authentication

Use a JWT Bearer token for protected APIs:

```http
Authorization: Bearer <token>
```

Public endpoints:

- `POST /api/auth/login`

All branch, role, and user CRUD endpoints require authentication.

## Phase 1 Endpoints

Phase 1 covers:

- Branch CRUD
- Role CRUD
- User CRUD
- Login
- JWT security
- Password encryption
- Global error handling
- Common API response

## Branches

### Create Branch

```http
POST /api/branches
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "Kigali Main Branch",
  "code": "KGL001",
  "phone": "+250788000000",
  "email": "kigali@example.com",
  "address": "Kigali, Rwanda",
  "managerName": "John Manager",
  "status": "ACTIVE"
}
```

Response `201 Created`:

```json
{
  "success": true,
  "message": "Branch created successfully",
  "data": {
    "id": 1,
    "name": "Kigali Main Branch",
    "code": "KGL001",
    "phone": "+250788000000",
    "email": "kigali@example.com",
    "address": "Kigali, Rwanda",
    "managerName": "John Manager",
    "status": "ACTIVE",
    "createdAt": "2026-06-22T13:00:00",
    "updatedAt": "2026-06-22T13:00:00"
  }
}
```

### Get All Branches

```http
GET /api/branches?page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`, maximum is `500`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Branches retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "Kigali Main Branch",
        "code": "KGL001",
        "phone": "+250788000000",
        "email": "kigali@example.com",
        "address": "Kigali, Rwanda",
        "managerName": "John Manager",
        "status": "ACTIVE",
        "createdAt": "2026-06-22T13:00:00",
        "updatedAt": "2026-06-22T13:00:00"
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

### Get Branch By ID

```http
GET /api/branches/{id}
Authorization: Bearer <token>
```

### Update Branch

```http
PUT /api/branches/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "Kigali Central Branch",
  "phone": "+250788111111",
  "status": "ACTIVE"
}
```

### Delete Branch

```http
DELETE /api/branches/{id}
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Branch deleted successfully",
  "data": null
}
```

## Roles

### Create Role

```http
POST /api/roles
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "ADMIN",
  "description": "System administrator"
}
```

Response `201 Created`:

```json
{
  "success": true,
  "message": "Role created successfully",
  "data": {
    "id": 1,
    "name": "ADMIN",
    "description": "System administrator",
    "createdAt": "2026-06-22T13:00:00"
  }
}
```

### Get All Roles

```http
GET /api/roles?page=0&size=10
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Roles retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "ADMIN",
        "description": "System administrator",
        "createdAt": "2026-06-22T13:00:00"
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

### Get Role By ID

```http
GET /api/roles/{id}
Authorization: Bearer <token>
```

### Update Role

```http
PUT /api/roles/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "BRANCH_MANAGER",
  "description": "Branch manager role"
}
```

### Delete Role

```http
DELETE /api/roles/{id}
Authorization: Bearer <token>
```

## Users

Passwords are encrypted with BCrypt before saving.

User statuses:

- `ACTIVE`
- `INACTIVE`

### Create User

```http
POST /api/users
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "roleId": 1,
  "branchId": 1,
  "name": "Jane Admin",
  "email": "jane.admin@example.com",
  "phone": "+250788222222",
  "password": "Password123",
  "status": "ACTIVE"
}
```

Response `201 Created`:

```json
{
  "success": true,
  "message": "User created successfully",
  "data": {
    "id": 1,
    "roleId": 1,
    "roleName": "ADMIN",
    "branchId": 1,
    "branchName": "Kigali Main Branch",
    "name": "Jane Admin",
    "email": "jane.admin@example.com",
    "phone": "+250788222222",
    "status": "ACTIVE",
    "lastLoginAt": null,
    "createdAt": "2026-06-22T13:00:00",
    "updatedAt": "2026-06-22T13:00:00"
  }
}
```

### Get All Users

```http
GET /api/users?page=0&size=10
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Users retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "roleId": 1,
        "roleName": "ADMIN",
        "branchId": 1,
        "branchName": "Kigali Main Branch",
        "name": "Jane Admin",
        "email": "jane.admin@example.com",
        "phone": "+250788222222",
        "status": "ACTIVE",
        "lastLoginAt": null,
        "createdAt": "2026-06-22T13:00:00",
        "updatedAt": "2026-06-22T13:00:00"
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

### Get User By ID

```http
GET /api/users/{id}
Authorization: Bearer <token>
```

### Update User

```http
PUT /api/users/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "roleId": 1,
  "branchId": 1,
  "name": "Jane Admin Updated",
  "email": "jane.updated@example.com",
  "phone": "+250788333333",
  "password": "NewPassword123",
  "status": "ACTIVE"
}
```

Notes:

- `password` is optional during update.
- If `password` is sent, it must be at least 8 characters and will be encrypted again.
- `branchId` is optional because users may exist without a branch.

### Delete User

```http
DELETE /api/users/{id}
Authorization: Bearer <token>
```

## Auth

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

Request:

```json
{
  "email": "jane.admin@example.com",
  "password": "Password123"
}
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "jwt-token-here",
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "roleId": 1,
      "roleName": "ADMIN",
      "branchId": 1,
      "branchName": "Kigali Main Branch",
      "name": "Jane Admin",
      "email": "jane.admin@example.com",
      "phone": "+250788222222",
      "status": "ACTIVE",
      "lastLoginAt": "2026-06-22T13:10:00",
      "createdAt": "2026-06-22T13:00:00",
      "updatedAt": "2026-06-22T13:10:00"
    }
  }
}
```

Use the returned token like this:

```http
Authorization: Bearer jwt-token-here
```

## Common Errors

### Bad Request

Status: `400 Bad Request`

```json
{
  "success": false,
  "message": "User password must be at least 8 characters",
  "data": null
}
```

### Unauthorized

Status: `401 Unauthorized`

```json
{
  "success": false,
  "message": "Authentication is required",
  "data": null
}
```

### Not Found

Status: `404 Not Found`

```json
{
  "success": false,
  "message": "User not found",
  "data": null
}
```

### Method Not Allowed

Status: `405 Method Not Allowed`

This happens when the endpoint exists, but the request uses the wrong HTTP method. For example, login must use `POST /api/auth/login`, not `GET /api/auth/login`.

```json
{
  "success": false,
  "message": "HTTP method GET is not supported for this endpoint",
  "data": null
}
```

## Suggested Phase 1 Test Flow

1. Make sure at least one admin user already exists in the database.
2. Login with `POST /api/auth/login`.
3. Copy the returned JWT token.
4. Create branch with `POST /api/branches` using `Authorization: Bearer <token>`.
5. Create role with `POST /api/roles` using `Authorization: Bearer <token>`.
6. Create user with `POST /api/users` using `Authorization: Bearer <token>`.
7. Call other protected endpoints with `Authorization: Bearer <token>`.

## Phase 2 Endpoints

Phase 2 covers:

- Borrower CRUD
- Assign borrower to branch
- Assign loan officer to borrower
- Borrower group CRUD
- Add borrowers to groups
- Document type CRUD
- Register uploaded borrower documents

All Phase 2 endpoints require authentication.

## Borrowers

### Create Borrower

```http
POST /api/borrowers
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "branchId": 1,
  "clientNumber": "BRW-0001",
  "title": "MR",
  "firstName": "Jean",
  "middleName": "Paul",
  "lastName": "Ndayisaba",
  "gender": "MALE",
  "maritalStatus": "MARRIED",
  "dateOfBirth": "1990-03-15",
  "uniqueNumber": "1199080000000000",
  "mobile": "+250788123456",
  "telephone": "+250788123456",
  "email": "jean@example.com",
  "address": "Kigali",
  "city": "Kigali",
  "provinceState": "Kigali",
  "country": "Rwanda",
  "businessName": "Jean Shop",
  "workingStatus": "SELF_EMPLOYED",
  "occupation": "Trader",
  "monthlyIncome": 250000.00,
  "employerName": null,
  "employerAddress": null,
  "description": "Retail borrower",
  "status": "PENDING_APPROVAL",
  "assignedOfficerId": 2,
  "createdById": 1
}
```

### Borrower CRUD

```http
GET /api/borrowers?page=0&size=10
GET /api/borrowers/{id}
PUT /api/borrowers/{id}
DELETE /api/borrowers/{id}
Authorization: Bearer <token>
```

Use `PUT /api/borrowers/{id}` to change `branchId` or `assignedOfficerId`.

## Borrower Groups

### Create Borrower Group

```http
POST /api/borrower-groups
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "branchId": 1,
  "groupCode": "GRP-0001",
  "groupName": "Kimironko Traders",
  "meetingDay": "Monday",
  "phone": "+250788555555",
  "address": "Kimironko",
  "formationDate": "2026-06-22",
  "status": "ACTIVE",
  "createdById": 1
}
```

### Borrower Group CRUD

```http
GET /api/borrower-groups?page=0&size=10
GET /api/borrower-groups/{id}
PUT /api/borrower-groups/{id}
DELETE /api/borrower-groups/{id}
Authorization: Bearer <token>
```

### Add Borrower To Group

```http
POST /api/borrower-groups/{id}/members
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "borrowerId": 1,
  "role": "MEMBER",
  "joinedAt": "2026-06-22",
  "status": "ACTIVE"
}
```

### Borrower Group Members

```http
GET /api/borrower-groups/members?page=0&size=10
GET /api/borrower-groups/members/{id}
PUT /api/borrower-groups/members/{id}
DELETE /api/borrower-groups/members/{id}
Authorization: Bearer <token>
```

## Document Types

### Create Document Type

```http
POST /api/document-types
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "National ID",
  "description": "Government identity document",
  "status": "ACTIVE"
}
```

### Document Type CRUD

```http
GET /api/document-types?page=0&size=10
GET /api/document-types/{id}
PUT /api/document-types/{id}
DELETE /api/document-types/{id}
Authorization: Bearer <token>
```

## Borrower Documents

This endpoint registers an already uploaded file path. It does not yet handle multipart file storage.

### Register Borrower Document

```http
POST /api/borrower-documents
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "borrowerId": 1,
  "documentTypeId": 1,
  "documentName": "Jean National ID",
  "filePath": "/uploads/borrowers/1/national-id.pdf",
  "issueDate": "2020-01-01",
  "expiryDate": "2030-01-01",
  "uploadedById": 1,
  "status": "ACTIVE"
}
```

### Borrower Document CRUD

```http
GET /api/borrower-documents?page=0&size=10
GET /api/borrower-documents/{id}
PUT /api/borrower-documents/{id}
DELETE /api/borrower-documents/{id}
Authorization: Bearer <token>
```

## Suggested Phase 2 Test Flow

1. Login with `POST /api/auth/login`.
2. Create or confirm a branch exists.
3. Create or confirm a loan officer user exists.
4. Create borrower with `POST /api/borrowers`.
5. Create borrower group with `POST /api/borrower-groups`.
6. Add borrower to group with `POST /api/borrower-groups/{id}/members`.
7. Create document type with `POST /api/document-types`.
8. Register borrower document with `POST /api/borrower-documents`.

## Phase 3 Endpoints

Phase 3 covers:

- Loan product CRUD
- Loan application CRUD
- Submit loan for review
- Approve / reject loan
- Track approval history

## Loan Products

### Create Loan Product

```http
POST /api/loan-products
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "Small Business Loan",
  "code": "SBL001",
  "description": "Working capital loan for small businesses",
  "nominalInterestRate": 12.5,
  "interestCalculationMethod": "REDUCING_BALANCE_EQUAL_INSTALLMENTS",
  "minAmount": 50000,
  "maxAmount": 5000000,
  "minTerm": 3,
  "maxTerm": 24,
  "termUnit": "MONTHS",
  "defaultFrequency": "MONTHLY",
  "applicationFeeType": "PERCENTAGE",
  "applicationFeeRate": 1.5,
  "disbursementFeeType": "FIXED_AMOUNT",
  "disbursementFeeFixed": 10000,
  "requiresCollateral": false,
  "requiresGuarantor": true,
  "isActive": true,
  "createdById": 1
}
```

### Loan Product CRUD

```http
GET /api/loan-products?page=0&size=10
GET /api/loan-products/{id}
PUT /api/loan-products/{id}
DELETE /api/loan-products/{id}
Authorization: Bearer <token>
```

## Chart of Accounts

Default locked accounts are seeded for `Great Company Admin`. Chart accounts reference
`account_groups`, `account_types`, and `cash_flow_types` by ID.

## Account Groups

### Create Account Group

```http
POST /api/account-groups
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "Assets",
  "description": "Asset accounts"
}
```

### Account Group CRUD

```http
GET /api/account-groups
GET /api/account-groups/{id}
PUT /api/account-groups/{id}
DELETE /api/account-groups/{id}
Authorization: Bearer <token>
```

### Create Chart of Account

```http
POST /api/chart-of-accounts
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "companyName": "Great Company Admin",
  "code": "1010",
  "name": "Cash",
  "accountTypeId": 1,
  "accountGroupId": 1,
  "parentId": null,
  "cashFlowTypeId": 1,
  "bringForward": true,
  "ledger": "View",
  "locked": false
}
```

Response `201 Created`:

```json
{
  "success": true,
  "message": "Chart of account created successfully",
  "data": {
    "id": 1,
    "companyName": "Great Company Admin",
    "code": "1010",
    "name": "Cash",
    "accountTypeId": 1,
    "accountTypeName": "Cash and Bank",
    "accountGroupId": 1,
    "accountGroupName": "Assets",
    "parentId": null,
    "parentCode": null,
    "cashFlowTypeId": 1,
    "cashFlowTypeName": "Investing activities",
    "bringForward": true,
    "ledger": "View",
    "locked": false,
    "createdAt": "2026-06-29T10:00:00",
    "updatedAt": "2026-06-29T10:00:00"
  }
}
```

### Chart of Account CRUD

```http
GET /api/chart-of-accounts?companyName=Great%20Company%20Admin&page=0&size=10
GET /api/chart-of-accounts/{id}
GET /api/chart-of-accounts/code/{code}?companyName=Great%20Company%20Admin
PUT /api/chart-of-accounts/{id}
DELETE /api/chart-of-accounts/{id}
Authorization: Bearer <token>
```

Locked accounts can be viewed, but cannot be updated or deleted.

## Number Sequences

Number sequences configure generated numbers for modules such as loans, borrowers,
journals, receipts, assets, and future workflows. The default loan sequence is:

```text
LOAN -> {U1000000}
```

### Create Number Sequence

```http
POST /api/number-sequences
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "sequenceName": "LOAN",
  "pattern": "LN-{yyyy}-{U100000}",
  "currentValue": 100000,
  "incrementBy": 1,
  "resetPeriod": "NEVER",
  "branchId": null,
  "active": true
}
```

Supported placeholders include fixed text, `{U10001}`, `{Token}`, `{BowUniqueNumber}`,
`{StaffId}`, `{yyyy}`, `{yy}`, `{mm}`, `{dd}`, `{dd/mm/yyyy}`, `{dd/mm/yy}`,
`{ddmmyyyy}`, `{ddmmyy}`, `{mm/dd/yyyy}`, `{mm/dd/yy}`, `{mmddyyyy}`,
`{mmddyy}`, `{yyyy/mm/dd}`, `{yy/mm/dd}`, `{yyyymmdd}`, and `{yymmdd}`.

### Number Sequence CRUD and Preview

```http
GET /api/number-sequences
GET /api/number-sequences/{id}
GET /api/number-sequences/{sequenceName}/preview?branchId=1&borrowerUniqueNumber=BR-10001&staffId=104226
PUT /api/number-sequences/{id}
DELETE /api/number-sequences/{id}
Authorization: Bearer <token>
```

## Loans

### Preview Next Loan Number

```http
GET /api/loans/next-loan-number?borrowerId=1&branchId=1&loanOfficerId=1
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Next loan number retrieved successfully",
  "data": {
    "loanNumber": "1000000"
  }
}
```

This endpoint previews the next loan number for the Add Loan form without consuming it.
The final loan number is generated again during `POST /api/loans` so concurrent users
cannot create duplicate loan numbers.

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
  "notes": "First loan application"
}
```

`loanNumber` and `loanAccount` are system-managed. The Add Loan form should preview the next
loan number but should not submit a custom loan number unless a future custom-number workflow is added.
Loan accounting mappings such as `1010 Cash`, `1210 Gross Loans - Principal`, and income
receivable accounts remain system configuration for a later accounting phase.

### Loan CRUD

```http
GET /api/loans?page=0&size=10
GET /api/loans/{id}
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
  "maturityDate": "2027-06-25",
  "firstRepaymentDate": "2026-07-25",
  "remarks": "Approved after review"
}
```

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

### Approval History

```http
GET /api/loans/{id}/approval-history?page=0&size=10
Authorization: Bearer <token>
```

## Suggested Phase 3 Test Flow

1. Login with `POST /api/auth/login`.
2. Confirm branch, borrower, and loan officer user exist.
3. Create loan product with `POST /api/loan-products`.
4. Create loan application with `POST /api/loans`.
5. Submit loan using `POST /api/loans/{id}/submit`.
6. Approve or reject loan using `POST /api/loans/{id}/approve` or `POST /api/loans/{id}/reject`.
7. Check approval history with `GET /api/loans/{id}/approval-history`.

## Disbursements

A disbursement records the actual release of funds for an approved loan. Disbursing a loan
transitions it from `APPROVED` to `DISBURSED` status and sets the `disbursedAmount` and
`disbursementDate` on the loan.

Only loans with status `APPROVED` can be disbursed. The disbursement amount must match the
loan's approved amount.

### Disbursement Payment Methods

- `cash`
- `bank_transfer`
- `mobile_money`
- `cheque`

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
  "paymentMethod": "bank_transfer",
  "referenceNumber": "TRF-789012",
  "notes": "First disbursement",
  "disbursedById": 1
}
```

Notes:

- `loanId` is required. The loan must have status `APPROVED`.
- `amount` must match the loan's `approvedAmount`.
- `disbursementDate` defaults to now if omitted.
- `paymentMethod` defaults to `cash` if omitted.
- On success the loan status changes to `DISBURSED`.

Response `201 Created`:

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
    "paymentMethod": "bank_transfer",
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

Query parameters:

- `loanId`: required. The loan ID to list disbursements for.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Disbursements retrieved successfully",
  "data": [
    {
      "id": 1,
      "loanId": 1,
      "loanNumber": "LN-2026-0001",
      "amount": 450000,
      "disbursementDate": "2026-07-01T10:00:00",
      "paymentMethod": "bank_transfer",
      "referenceNumber": "TRF-789012",
      "notes": "First disbursement",
      "disbursedById": 1,
      "disbursedByName": "Jane Admin",
      "createdAt": "2026-07-01T10:00:00"
    }
  ]
}
```

### Get Disbursement By ID

```http
GET /api/disbursements/{id}
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Disbursement retrieved successfully",
  "data": {
    "id": 1,
    "loanId": 1,
    "loanNumber": "LN-2026-0001",
    "amount": 450000,
    "disbursementDate": "2026-07-01T10:00:00",
    "paymentMethod": "bank_transfer",
    "referenceNumber": "TRF-789012",
    "notes": "First disbursement",
    "disbursedById": 1,
    "disbursedByName": "Jane Admin",
    "createdAt": "2026-07-01T10:00:00"
  }
}
```

### Get Loan Disbursements

Disbursements for a specific loan can also be fetched via the loan endpoint:

```http
GET /api/loans/{id}/disbursements
Authorization: Bearer <token>
```

## Suggested Disbursement Test Flow

1. Login with `POST /api/auth/login`.
2. Create and approve a loan (status must be `APPROVED`).
3. Disburse the loan with `POST /api/disbursements`.
4. Verify loan status changed to `DISBURSED` with `GET /api/loans/{id}`.
5. View disbursements with `GET /api/disbursements?loanId=1`.
6. Attempting to disburse again should fail because the loan is no longer `APPROVED`.

## Repayments

Repayments record individual payments against active loans. Each repayment can optionally be
linked to a specific installment on the loan's repayment schedule. Repayments are immediately
applied to the schedule and the loan's `lastPaymentDate` is updated.

### Payment Methods

- `cash`
- `bank_transfer`
- `mobile_money`
- `cheque`
- `card`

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
  "paymentMethod": "mobile_money",
  "referenceNumber": "MOB-123456",
  "receivedById": 1,
  "notes": "July installment"
}
```

Notes:

- `loanId` is required. The loan must have status `DISBURSED` or `ACTIVE`.
- `amountPaid` is required and must be greater than 0.
- `scheduleId` is optional. When provided, it must belong to the specified loan.
- The backend automatically allocates `amountPaid` to fees/penalty, interest, and principal based on the repayment schedule.
- `paymentDate` defaults to today if omitted.
- `paymentMethod` defaults to `cash` if omitted.
- `receiptNumber` is auto-generated by the system.
- The repayment is immediately applied to the linked schedule installment.

Response `201 Created`:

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
    "penaltyPaid": 0,
    "paymentMethod": "mobile_money",
    "referenceNumber": "MOB-123456",
    "receivedById": 1,
    "receivedByName": "Jane Admin",
    "notes": "July installment",
    "createdAt": "2026-07-15T10:00:00",
    "updatedAt": "2026-07-15T10:00:00"
  }
}
```

### Get Repayments By Loan

```http
GET /api/repayments?loanId=1&page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `loanId`: required. The loan ID to list repayments for.
- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`, maximum is `500`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Repayments retrieved successfully",
  "data": {
    "content": [
      {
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
        "penaltyPaid": 0,
        "paymentMethod": "mobile_money",
        "referenceNumber": "MOB-123456",
        "receivedById": 1,
        "receivedByName": "Jane Admin",
        "notes": "July installment",
        "createdAt": "2026-07-15T10:00:00",
        "updatedAt": "2026-07-15T10:30:00"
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

### Get Repayment By ID

```http
GET /api/repayments/{id}
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Repayment retrieved successfully",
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
    "penaltyPaid": 0,
    "paymentMethod": "mobile_money",
    "referenceNumber": "MOB-123456",
    "receivedById": 1,
    "receivedByName": "Jane Admin",
    "notes": "July installment",
    "createdAt": "2026-07-15T10:00:00",
    "updatedAt": "2026-07-15T10:00:00"
  }
}
```

### Delete Repayment

```http
DELETE /api/repayments/{id}
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Repayment deleted successfully",
  "data": null
}
```

## Suggested Repayment Test Flow

1. Login with `POST /api/auth/login`.
2. Disburse a loan (status must be `DISBURSED`).
3. Record a repayment with `POST /api/repayments`.
4. Verify the schedule installment was updated with `GET /api/loans/{id}/repayment-schedule`.
5. View repayment with `GET /api/repayments/{id}`.

## Loan Dues

Loan dues provides views of loans with overdue payments and upcoming due payments. These
endpoints are useful for collection dashboards, follow-up reports, and portfolio monitoring.

Each response includes:
- Loan and borrower identifiers
- Count of overdue installments and total overdue amount
- Next upcoming due installment details
- Maximum days overdue across all installments

### Get Overdue Loans

Returns loans that have at least one installment past its due date (not fully paid).

```http
GET /api/loans/dues/overdue?page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`, maximum is `500`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Overdue loans retrieved successfully",
  "data": {
    "content": [
      {
        "loanId": 1,
        "loanNumber": "LN-2026-0001",
        "loanAccount": "LA-2026-0001",
        "borrowerId": 1,
        "borrowerName": "Jean Ndayisaba",
        "borrowerMobile": "+250788123456",
        "branchId": 1,
        "branchName": "Kigali Main Branch",
        "loanOfficerId": 2,
        "loanOfficerName": "Jane Officer",
        "disbursedAmount": 450000,
        "approvedAmount": 450000,
        "currency": "RWF",
        "maturityDate": "2027-06-25",
        "overdueInstallmentCount": 2,
        "overdueAmount": 85000,
        "nextDueInstallmentNumber": null,
        "nextDueDate": null,
        "nextDueAmount": null,
        "daysOverdue": 15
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

### Get Overdue Loans Summary

Returns all overdue loans in a single list without pagination.

```http
GET /api/loans/dues/overdue/summary
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Overdue loans summary retrieved successfully",
  "data": [
    {
      "loanId": 1,
      "loanNumber": "LN-2026-0001",
      "loanAccount": "LA-2026-0001",
      "borrowerId": 1,
      "borrowerName": "Jean Ndayisaba",
      "borrowerMobile": "+250788123456",
      "branchId": 1,
      "branchName": "Kigali Main Branch",
      "loanOfficerId": 2,
      "loanOfficerName": "Jane Officer",
      "disbursedAmount": 450000,
      "approvedAmount": 450000,
      "currency": "RWF",
      "maturityDate": "2027-06-25",
      "overdueInstallmentCount": 2,
      "overdueAmount": 85000,
      "nextDueInstallmentNumber": null,
      "nextDueDate": null,
      "nextDueAmount": null,
      "daysOverdue": 15
    }
  ]
}
```

### Get Upcoming Due Loans

Returns loans that have installments due within a specified number of days from today.

```http
GET /api/loans/dues/upcoming?days=30&page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `days`: number of days to look ahead. Default is `30`. Must be greater than `0`.
- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`, maximum is `500`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Upcoming due loans retrieved successfully",
  "data": {
    "content": [
      {
        "loanId": 2,
        "loanNumber": "LN-2026-0002",
        "loanAccount": "LA-2026-0002",
        "borrowerId": 3,
        "borrowerName": "Marie Uwimana",
        "borrowerMobile": "+250788777777",
        "branchId": 1,
        "branchName": "Kigali Main Branch",
        "loanOfficerId": 2,
        "loanOfficerName": "Jane Officer",
        "disbursedAmount": 300000,
        "approvedAmount": 300000,
        "currency": "RWF",
        "maturityDate": "2027-03-15",
        "overdueInstallmentCount": 0,
        "overdueAmount": 0,
        "nextDueInstallmentNumber": 3,
        "nextDueDate": "2026-07-20",
        "nextDueAmount": 28000,
        "daysOverdue": 0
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

### Get Upcoming Due Loans Summary

Returns all upcoming due loans in a single list without pagination.

```http
GET /api/loans/dues/upcoming/summary?days=30
Authorization: Bearer <token>
```

Query parameters:

- `days`: number of days to look ahead. Default is `30`. Must be greater than `0`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Upcoming due loans summary retrieved successfully",
  "data": [
    {
      "loanId": 2,
      "loanNumber": "LN-2026-0002",
      "loanAccount": "LA-2026-0002",
      "borrowerId": 3,
      "borrowerName": "Marie Uwimana",
      "borrowerMobile": "+250788777777",
      "branchId": 1,
      "branchName": "Kigali Main Branch",
      "loanOfficerId": 2,
      "loanOfficerName": "Jane Officer",
      "disbursedAmount": 300000,
      "approvedAmount": 300000,
      "currency": "RWF",
      "maturityDate": "2027-03-15",
      "overdueInstallmentCount": 0,
      "overdueAmount": 0,
      "nextDueInstallmentNumber": 3,
      "nextDueDate": "2026-07-20",
      "nextDueAmount": 28000,
      "daysOverdue": 0
    }
  ]
}
```

### Get Loans With No Repayments

Returns disbursed or active loans that have zero repayment records. These are loans where
the borrower has not made any payment yet.

```http
GET /api/loans/dues/no-repayment?page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`, maximum is `500`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loans with no repayments retrieved successfully",
  "data": {
    "content": [
      {
        "loanId": 3,
        "loanNumber": "LN-2026-0003",
        "loanAccount": "LA-2026-0003",
        "borrowerId": 5,
        "borrowerName": "Ahmed Hassan",
        "borrowerMobile": "+250788999999",
        "branchId": 1,
        "branchName": "Kigali Main Branch",
        "loanOfficerId": 2,
        "loanOfficerName": "Jane Officer",
        "disbursedAmount": 200000,
        "approvedAmount": 200000,
        "currency": "RWF",
        "maturityDate": "2027-01-15",
        "overdueInstallmentCount": 0,
        "overdueAmount": 0,
        "nextDueInstallmentNumber": 1,
        "nextDueDate": "2026-07-15",
        "nextDueAmount": 18000,
        "daysOverdue": 0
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

### Get Loans With No Repayments Summary

Returns all loans with no repayments in a single list without pagination.

```http
GET /api/loans/dues/no-repayment/summary
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loans with no repayments summary retrieved successfully",
  "data": [
    {
      "loanId": 3,
      "loanNumber": "LN-2026-0003",
      "loanAccount": "LA-2026-0003",
      "borrowerId": 5,
      "borrowerName": "Ahmed Hassan",
      "borrowerMobile": "+250788999999",
      "branchId": 1,
      "branchName": "Kigali Main Branch",
      "loanOfficerId": 2,
      "loanOfficerName": "Jane Officer",
      "disbursedAmount": 200000,
      "approvedAmount": 200000,
      "currency": "RWF",
      "maturityDate": "2027-01-15",
      "overdueInstallmentCount": 0,
      "overdueAmount": 0,
      "nextDueInstallmentNumber": 1,
      "nextDueDate": "2026-07-15",
      "nextDueAmount": 18000,
      "daysOverdue": 0
    }
  ]
}
```

## Loans In Arrears

Loans in arrears are loans with at least one installment past its due date and not fully paid.
This view focuses on the total arrears amount and total outstanding balance for each loan.

### Response Fields

| Field | Description |
|---|---|
| `missedInstallments` | Number of installments past due date |
| `totalArrearsAmount` | Sum of unpaid amounts on overdue installments |
| `daysInArrears` | Days since the oldest overdue installment was due |
| `totalOutstandingBalance` | Total unpaid amount across ALL installments (overdue + upcoming) |

### Get Loans In Arrears

```http
GET /api/loans/arrears?page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`, maximum is `500`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loans in arrears retrieved successfully",
  "data": {
    "content": [
      {
        "loanId": 1,
        "loanNumber": "LN-2026-0001",
        "loanAccount": "LA-2026-0001",
        "borrowerId": 1,
        "borrowerName": "Jean Ndayisaba",
        "borrowerMobile": "+250788123456",
        "branchId": 1,
        "branchName": "Kigali Main Branch",
        "loanOfficerId": 2,
        "loanOfficerName": "Jane Officer",
        "disbursedAmount": 2000000,
        "currency": "RWF",
        "maturityDate": "2027-06-25",
        "missedInstallments": 2,
        "totalArrearsAmount": 373333.34,
        "daysInArrears": 15,
        "totalOutstandingBalance": 1813333.33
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

### Get Loans In Arrears Summary

Returns all loans in arrears in a single list without pagination.

```http
GET /api/loans/arrears/summary
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loans in arrears summary retrieved successfully",
  "data": [
    {
      "loanId": 1,
      "loanNumber": "LN-2026-0001",
      "loanAccount": "LA-2026-0001",
      "borrowerId": 1,
      "borrowerName": "Jean Ndayisaba",
      "borrowerMobile": "+250788123456",
      "branchId": 1,
      "branchName": "Kigali Main Branch",
      "loanOfficerId": 2,
      "loanOfficerName": "Jane Officer",
      "disbursedAmount": 2000000,
      "currency": "RWF",
      "maturityDate": "2027-06-25",
      "missedInstallments": 2,
      "totalArrearsAmount": 373333.34,
      "daysInArrears": 15,
      "totalOutstandingBalance": 1813333.33
    }
  ]
}
```

## Loan Dues — Additional Endpoints

### Get Past Maturity Date Loans

Returns disbursed or active loans whose maturity date has passed.

```http
GET /api/loans/dues/past-maturity?page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`, maximum is `500`.

### Get Past Maturity Date Loans Summary

```http
GET /api/loans/dues/past-maturity/summary
Authorization: Bearer <token>
```

### Get Principal Outstanding Loans

Returns disbursed or active loans that have at least one installment that is not fully paid.

```http
GET /api/loans/dues/principal-outstanding?page=0&size=10
Authorization: Bearer <token>
```

### Get Principal Outstanding Loans Summary

```http
GET /api/loans/dues/principal-outstanding/summary
Authorization: Bearer <token>
```

### Get Loans Late By Months

Returns loans with at least one unpaid installment due on or before the date N months ago. For example, `months=1` returns loans with at least one installment that was due 1 or more months ago and remains unpaid. `months=3` returns loans that are 3 or more months late.

```http
GET /api/loans/dues/late?months=1&page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `months`: required. Number of months to check. Must be greater than `0`.
- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`, maximum is `500`.

### Get Loans Late By Months Summary

```http
GET /api/loans/dues/late/summary?months=3
Authorization: Bearer <token>
```

Query parameters:

- `months`: required. Must be greater than `0`.

### Get Loans 1 Month Late

```http
GET /api/loans/dues/late/summary?months=1
Authorization: Bearer <token>
```

### Get Loans 3 Months Late

```http
GET /api/loans/dues/late/summary?months=3
Authorization: Bearer <token>
```

## Suggested Dues Test Flow

1. Login with `POST /api/auth/login`.
2. Disburse a loan (status `DISBURSED`).
3. Wait for installments to become overdue, or create a loan with a past first repayment date.
4. Check overdue loans with `GET /api/loans/dues/overdue`.
5. Check upcoming dues with `GET /api/loans/dues/upcoming?days=30`.
6. Check loans with no repayments with `GET /api/loans/dues/no-repayment`.
7. Check past maturity loans with `GET /api/loans/dues/past-maturity`.
8. Check principal outstanding loans with `GET /api/loans/dues/principal-outstanding`.
9. Check 1 month late loans with `GET /api/loans/dues/late/summary?months=1`.
10. Check 3 months late loans with `GET /api/loans/dues/late/summary?months=3`.

## Guarantors

Loan guarantors are individuals who back a loan. Each guarantor is linked to exactly one loan
and has a country, name, national ID, phone number, address, occupation, employer name,
relationship to the borrower, and optional photo, description, and file.

### Create Guarantor

```http
POST /api/guarantors
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "loanId": 1,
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
  "photo": "/uploads/guarantors/1/photo.jpg",
  "description": "Guarantor is a school teacher with stable income",
  "file": "/uploads/guarantors/1/documents.pdf"
}
```

Notes:

- `loanId`, `firstName`, `lastName`, `phone` are required.
- `photo`, `description`, `file`, `country`, `email`, `employerName`, `relationshipToBorrower` are optional.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Guarantor created successfully",
  "data": {
    "id": 1,
    "loanId": 1,
    "loanNumber": "LN-2026-0001",
    "country": "Rwanda",
    "firstName": "Patrick",
    "lastName": "Nkurunziza",
    "nationalId": "1199008877665544",
    "phone": "+250788111222",
    "email": "patrick@example.com",
    "address": "Kigali, Rwanda",
    "occupation": "Teacher",
    "employerName": "Kigali Academy",
    "country": "Rwanda",
    "relationshipToBorrower": "Brother",
    "photo": "/uploads/guarantors/1/photo.jpg",
    "description": "Guarantor is a school teacher with stable income",
    "file": "/uploads/guarantors/1/documents.pdf",
    "createdAt": "2026-07-01T10:00:00",
    "updatedAt": "2026-07-01T10:00:00"
  }
}
```

### Get Guarantors By Loan

```http
GET /api/guarantors?loanId=1
Authorization: Bearer <token>
```

Or get all guarantors:

```http
GET /api/guarantors
Authorization: Bearer <token>
```

Query parameters:

- `loanId`: optional. The loan ID to list guarantors for. If omitted, returns all guarantors.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Guarantors retrieved successfully",
  "data": [
    {
      "id": 1,
      "loanId": 1,
      "loanNumber": "LN-2026-0001",
      "country": "Rwanda",
      "firstName": "Patrick",
      "lastName": "Nkurunziza",
      "nationalId": "1199008877665544",
      "phone": "+250788111222",
      "email": "patrick@example.com",
      "address": "Kigali, Rwanda",
      "occupation": "Teacher",
      "employerName": "Kigali Academy",
      "country": "Rwanda",
      "relationshipToBorrower": "Brother",
      "photo": "/uploads/guarantors/1/photo.jpg",
      "description": "Guarantor is a school teacher with stable income",
      "file": "/uploads/guarantors/1/documents.pdf",
      "createdAt": "2026-07-01T10:00:00",
      "updatedAt": "2026-07-01T10:00:00"
    }
  ]
}
```

### Get Guarantor By ID

```http
GET /api/guarantors/{id}
Authorization: Bearer <token>
```

### Update Guarantor

```http
PUT /api/guarantors/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "country": "Rwanda",
  "phone": "+250788333444",
  "address": "Huye, Rwanda",
  "occupation": "Nurse",
  "photo": "/uploads/guarantors/1/new-photo.jpg",
  "description": "Updated description",
  "file": "/uploads/guarantors/1/new-documents.pdf"
}
```

Notes:

- Only non-null fields are updated.

### Delete Guarantor

```http
DELETE /api/guarantors/{id}
Authorization: Bearer <token>
```

## Suggested Guarantor Test Flow

1. Login with `POST /api/auth/login`.
2. Create a loan with `POST /api/loans`.
3. Add a guarantor with `POST /api/guarantors`.
4. View guarantors by loan with `GET /api/guarantors?loanId=1`.
5. View all guarantors with `GET /api/guarantors`.
6. Update guarantor with `PUT /api/guarantors/{id}`.
7. Delete guarantor with `DELETE /api/guarantors/{id}`.

## Loan Comments (Collection Notes)

Collection notes record field visit observations and borrower follow-up details for a loan.
Each comment can optionally record whether a payment was received and how much.

### Create Collection Note

```http
POST /api/loan-comments
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "loanId": 1,
  "comment": "Visited borrower at home. Confirmed employment. Payment expected this week.",
  "collected": true,
  "collectedAmount": 50000,
  "visitDate": "2026-07-01",
  "nextVisitDate": "2026-07-08"
}
```

Notes:

- `loanId` and `comment` are required.
- `collected` defaults to `false` if omitted.
- `collectedAmount` is required when `collected=true`.
- `visitDate` and `nextVisitDate` are optional.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Collection note created successfully",
  "data": {
    "id": 1,
    "loanId": 1,
    "loanNumber": "LN-2026-0001",
    "comment": "Visited borrower at home. Confirmed employment. Payment expected this week.",
    "collected": true,
    "collectedAmount": 50000,
    "visitDate": "2026-07-01",
    "nextVisitDate": "2026-07-08",
    "createdById": 2,
    "createdByName": "Jane Officer",
    "createdAt": "2026-07-01T10:00:00"
  }
}
```

### Get Collection Notes By Loan

```http
GET /api/loan-comments?loanId=1
Authorization: Bearer <token>
```

Query parameters:

- `loanId`: required.

### Get Collection Note By ID

```http
GET /api/loan-comments/{id}
Authorization: Bearer <token>
```

### Delete Collection Note

```http
DELETE /api/loan-comments/{id}
Authorization: Bearer <token>
```

## Suggested Collection Notes Test Flow

1. Login with `POST /api/auth/login`.
2. Disburse a loan (status `DISBURSED`).
3. Create a collection note with `POST /api/loan-comments`.
4. View notes with `GET /api/loan-comments?loanId=1`.
5. Delete a note with `DELETE /api/loan-comments/{id}`.

## Loan Calculator

The loan calculator computes repayment schedules for a given principal, interest rate, and
repayment frequency using various interest calculation methods.

### Interest Calculation Methods

- `flat` — flat rate applied to the full principal for the entire term
- `reducing_balance_equal_installments` — equal total installments with interest on remaining balance
- `equal_principal_installments` — equal principal portions with declining interest
- `interest_only` — interest-only payments with principal due at maturity
- `compound` — compound interest amortized over the term

### Repayment Frequencies

- `daily`
- `weekly`
- `bi_weekly`
- `monthly`
- `quarterly`

### Calculate Repayment Schedule

```http
POST /api/loans/calculator
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "principal": 450000,
  "annualInterestRate": 24.0,
  "termMonths": 12,
  "repaymentFrequency": "monthly",
  "interestCalculationMethod": "reducing_balance_equal_installments",
  "processingFeePercent": 1.0,
  "insuranceFeePercent": 0.5,
  "disbursementDate": "2026-07-01",
  "firstRepaymentDate": "2026-08-01"
}
```

Notes:

- `principal`, `annualInterestRate`, `termMonths`, `repaymentFrequency`, and `interestCalculationMethod` are required.
- `processingFeePercent` and `insuranceFeePercent` default to `0` if omitted.
- `disbursementDate` defaults to today if omitted.
- `firstRepaymentDate` is required when `repaymentFrequency` is `monthly`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loan calculation completed successfully",
  "data": {
    "principal": 450000,
    "annualInterestRate": 24.0,
    "termMonths": 12,
    "repaymentFrequency": "monthly",
    "interestCalculationMethod": "reducing_balance_equal_installments",
    "totalInterest": 59400,
    "totalPayment": 509400,
    "monthlyPayment": 42450,
    "processingFee": 4500,
    "insuranceFee": 2250,
    "installments": [
      {
        "installmentNumber": 1,
        "dueDate": "2026-08-01",
        "principal": 33450,
        "interest": 9000,
        "totalPayment": 42450
      },
      {
        "installmentNumber": 2,
        "dueDate": "2026-09-01",
        "principal": 34119,
        "interest": 8331,
        "totalPayment": 42450
      }
    ]
  }
}
```

### Get Available Interest Methods

```http
GET /api/loans/calculator/interest-methods
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Interest calculation methods retrieved successfully",
  "data": ["flat", "reducing_balance_equal_installments", "equal_principal_installments", "interest_only", "compound"]
}
```

### Get Available Repayment Frequencies

```http
GET /api/loans/calculator/repayment-frequencies
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Repayment frequencies retrieved successfully",
  "data": ["daily", "weekly", "bi_weekly", "monthly", "quarterly"]
}
```

## Suggested Calculator Test Flow

1. Login with `POST /api/auth/login`.
2. Retrieve interest methods with `GET /api/loans/calculator/interest-methods`.
3. Retrieve repayment frequencies with `GET /api/loans/calculator/repayment-frequencies`.
4. Calculate a schedule with `POST /api/loans/calculator`.
5. Compare results across different `interestCalculationMethod` values.

## Loan Collaterals

Loan collaterals record assets pledged as security for a loan. Each collateral tracks the
asset type, name, estimated value, valuation details, and asset-specific details stored as
JSON. Collaterals can have multiple documents attached.

### Asset Types (Seeded)

- `Vehicle` — motor vehicles
- `Land` — land properties
- `Building` — residential or commercial buildings
- `Machinery` — industrial and agricultural machinery
- `Equipment` — business equipment
- `Gold` — gold and precious metals
- `Livestock` — animals used as collateral
- `Cash Deposit` — cash held as security
- `Other` — other collateral types

### Collateral Statuses (Seeded)

- `PLEDGED` — collateral is securing the loan
- `WITH_BORROWER` — collateral remains with borrower
- `DEPOSITED_IN_BRANCH` — collateral is stored at the institution
- `RETURNED` — returned to borrower
- `REPOSSESSION_INITIATED` — repossession process started
- `REPOSSESSED` — institution has repossessed the collateral
- `UNDER_AUCTION` — collateral is being auctioned
- `SOLD` — collateral has been sold
- `LOST` — collateral has been reported lost

### Create Collateral

```http
POST /api/collaterals
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "loanId": 1,
  "collateralTypeId": 1,
  "collateralName": "2020 Toyota Corolla",
  "estimatedValue": 15000000,
  "valuationDate": "2026-07-01",
  "conditionStatus": "Good",
  "description": "Vehicle in good condition, regularly serviced",
  "assetDetails": {
    "registrationNumber": "RAB123A",
    "engineNumber": "ENG23456",
    "chassisNumber": "CH98765",
    "model": "Toyota Corolla",
    "year": 2023,
    "colour": "White",
    "mileage": 35000
  }
}
```

Notes:

- `loanId`, `collateralTypeId`, `collateralName`, `estimatedValue`, `valuationDate` are required.
- `estimatedValue` must be greater than 0.
- `collateralNumber` is auto-generated by the system.
- `status` defaults to `PLEDGED` on creation.
- `assetDetails` is a JSON field for asset-specific information.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Collateral created successfully",
  "data": {
    "id": 1,
    "collateralNumber": "COL-000001",
    "loanId": 1,
    "loanNumber": "1000000",
    "collateralTypeId": 1,
    "collateralTypeName": "Vehicle",
    "statusId": 1,
    "statusName": "PLEDGED",
    "collateralName": "2020 Toyota Corolla",
    "estimatedValue": 15000000,
    "valuationDate": "2026-07-01",
    "conditionStatus": "Good",
    "description": "Vehicle in good condition, regularly serviced",
    "assetDetails": {
      "registrationNumber": "RAB123A",
      "engineNumber": "ENG23456",
      "chassisNumber": "CH98765",
      "model": "Toyota Corolla",
      "year": 2023,
      "colour": "White",
      "mileage": 35000
    },
    "createdBy": null,
    "createdAt": "2026-07-03T10:00:00",
    "updatedAt": "2026-07-03T10:00:00"
  }
}
```

### Get Collaterals By Loan

```http
GET /api/collaterals?loanId=1
Authorization: Bearer <token>
```

Or get all collaterals:

```http
GET /api/collaterals
Authorization: Bearer <token>
```

Query parameters:

- `loanId`: optional. The loan ID to list collaterals for. If omitted, returns all collaterals.

### Get Collateral By ID

```http
GET /api/collaterals/{id}
Authorization: Bearer <token>
```

### Update Collateral

```http
PUT /api/collaterals/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "statusId": 4,
  "conditionStatus": "Excellent",
  "notes": "Loan fully repaid, collateral released"
}
```

Notes:

- Only non-null fields are updated.

### Delete Collateral

```http
DELETE /api/collaterals/{id}
Authorization: Bearer <token>
```

### Get Collateral Types

```http
GET /api/collaterals/types
Authorization: Bearer <token>
```

### Get Collateral Statuses

```http
GET /api/collaterals/statuses
Authorization: Bearer <token>
```

### Upload Collateral Document

```http
POST /api/collaterals/{id}/documents
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

- `documentType`: required. Type of document (e.g., "Title Deed", "Photo", "Insurance Certificate").
- `file`: required. The file to upload.

### Get Collateral Documents

```http
GET /api/collaterals/{id}/documents
Authorization: Bearer <token>
```

### Delete Collateral Document

```http
DELETE /api/collaterals/documents/{documentId}
Authorization: Bearer <token>
```

## Suggested Collateral Test Flow

1. Login with `POST /api/auth/login`.
2. Create a loan with `POST /api/loans`.
3. Get collateral types with `GET /api/collaterals/types`.
4. Get collateral statuses with `GET /api/collaterals/statuses`.
5. Add collateral with `POST /api/collaterals`.
6. View collaterals by loan with `GET /api/collaterals?loanId=1`.
7. Upload document with `POST /api/collaterals/{id}/documents`.
8. View documents with `GET /api/collaterals/{id}/documents`.
9. Update collateral with `PUT /api/collaterals/{id}`.
10. Delete collateral with `DELETE /api/collaterals/{id}`.

## Full Integration Test Flow

1. Login with `POST /api/auth/login`.
2. Create branch, borrower, and loan officer user.
3. Create loan product with `POST /api/loan-products`.
4. Create loan application with `POST /api/loans`.
5. Submit loan with `POST /api/loans/{id}/submit`.
6. Approve loan with `POST /api/loans/{id}/approve`.
7. Add guarantors with `POST /api/guarantors`.
8. Add collaterals with `POST /api/collaterals`.
9. Upload collateral documents with `POST /api/collaterals/{id}/documents`.
10. Disburse loan with `POST /api/disbursements`.
11. Create collection notes with `POST /api/loan-comments`.
12. Record repayments with `POST /api/repayments`.
13. Check overdue loans with `GET /api/loans/dues/overdue`.
14. Check arrears with `GET /api/loans/arrears`.
15. Check 1 month late loans with `GET /api/loans/dues/late/summary?months=1`.
16. Check 3 months late loans with `GET /api/loans/dues/late/summary?months=3`.
17. Check past maturity loans with `GET /api/loans/dues/past-maturity`.
18. Check principal outstanding loans with `GET /api/loans/dues/principal-outstanding`.
19. Use loan calculator with `POST /api/loans/calculator`.
