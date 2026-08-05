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
    "systemRole": false,
    "active": true,
    "createdAt": "2026-06-22T13:00:00",
    "updatedAt": "2026-06-22T13:00:00"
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
        "systemRole": false,
        "active": true,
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
  "description": "Branch manager role",
  "active": true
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

## Role-Based Access Control

Run `permissions_rbac.sql` before using these endpoints so permission modules, features, actions, permissions, role permissions, and user roles exist.

### Get Permissions

```http
GET /api/permissions
Authorization: Bearer <token>
```

Returns the permission catalog used by the role configuration UI.

### Get Role Permissions

```http
GET /api/roles/{roleId}/permissions
Authorization: Bearer <token>
```

### Replace Role Permissions

```http
PUT /api/roles/{roleId}/permissions
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "permissionIds": [1, 2, 3],
  "grantedBy": 1
}
```

This replaces the role's current permissions with the submitted list.

### Get User Roles

```http
GET /api/users/{userId}/roles
Authorization: Bearer <token>
```

### Assign User Role

```http
POST /api/users/{userId}/roles
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "roleId": 2,
  "branchId": 1,
  "dataScope": "BRANCH",
  "assignedBy": 1,
  "expiresAt": null
}
```

Supported `dataScope` values are defined by the database: `OWN`, `ASSIGNED`, `BRANCH`, `MULTIPLE_BRANCHES`, `ORGANIZATION`.

### Deactivate User Role

```http
DELETE /api/users/{userId}/roles/{userRoleId}
Authorization: Bearer <token>
```

This deactivates the user-role assignment instead of deleting the user.

### Get User Effective Permissions

```http
GET /api/users/{userId}/permissions
Authorization: Bearer <token>
```

The login JWT also includes a `permissions` claim. Spring Security authorities include the legacy role authority and all effective permission codes.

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

- Loan Officer CRUD
- Borrower CRUD
- Assign borrower to branch
- Assign loan officer to borrower
- Borrower group CRUD
- Add borrowers to groups
- Document type CRUD
- Register uploaded borrower documents

All Phase 2 endpoints require authentication.

## Loan Officers

Loan officers are responsible for managing borrowers and loans. A loan officer can optionally be linked to a system user for login access, but can also work entirely outside the system.

Loan officer statuses:

- `ACTIVE`
- `INACTIVE`

### Create Loan Officer

```http
POST /api/loan-officers
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json 
```

`userId` is optional. If provided, this loan officer can log in to the system using that user account. If omitted, the loan officer operates purely as a field officer.

`branchId` is optional because an officer may work across multiple branches.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Loan officer created successfully",
  "data": {
    "id": 1,
    "userId": 1,
    "userName": "Jane Admin",
    "branchId": 1,
    "branchName": "Kigali Main Branch",
    "firstName": "Jean",
    "lastName": "Bizimana",
    "phone": "+250788444444",
    "status": "ACTIVE",
    "createdAt": "2026-07-23T10:00:00",
    "updatedAt": "2026-07-23T10:00:00"
  }
}
```

### Get All Loan Officers

```http
GET /api/loan-officers?page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loan officers retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "userId": 1,
        "userName": "Jane Admin",
        "branchId": 1,
        "branchName": "Kigali Main Branch",
        "firstName": "Jean",
        "lastName": "Bizimana",
        "phone": "+250788444444",
        "status": "ACTIVE",
        "createdAt": "2026-07-23T10:00:00",
        "updatedAt": "2026-07-23T10:00:00"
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

### Get Loan Officer By ID

```http
GET /api/loan-officers/{id}
Authorization: Bearer <token>
```

### Update Loan Officer

```http
PUT /api/loan-officers/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "userId": 1,
  "branchId": 2,
  "firstName": "Jean",
  "lastName": "Bizimana Updated",
  "phone": "+250788555555",
  "status": "ACTIVE"
}
```

All fields are optional during update.

### Delete Loan Officer

```http
DELETE /api/loan-officers/{id}
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loan officer deleted successfully",
  "data": null
}
```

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

`assignedOfficerId` is the ID of a Loan Officer (from `/api/loan-officers`). It is optional.

`clientNumber` is optional. If omitted, the system auto-generates one using the BORROWER number sequence (e.g. `BRW-100001`).

### Create Borrower with Photo and Documents (Multipart)

```http
POST /api/borrowers
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Multipart fields:

**Borrower fields** (same names as JSON request):

| Field | Required | Description |
|---|---|---|
| `branchId` | Yes | Branch ID |
| `firstName` | Yes | First name |
| `lastName` | Yes | Last name |
| `gender` | Yes | MALE, FEMALE, or OTHER |
| `mobile` | Yes | Phone number |
| `clientNumber` | No | Auto-generated if omitted |
| `title` | No | Mr, Mrs, Miss, Dr, Prof, Chief, Alhaji, Alhaja |
| `middleName` | No | Middle name |
| `maritalStatus` | No | SINGLE, MARRIED, DIVORCED, WIDOWED, SEPARATED |
| `dateOfBirth` | No | Date of birth (yyyy-MM-dd) |
| `identificationNumber` | No | National ID number |
| `assignedOfficerId` | No | Loan Officer ID |
| `createdById` | No | User ID of creator |

**Photo field:**

| Field | Description |
|---|---|
| `borrowerPhoto` | Borrower photo image. `photo` or `image` are also accepted |

**Document fields** (up to 3 documents):

| Field | Required | Description |
|---|---|---|
| `document1` | No | First document file |
| `document1Name` | Required if document1 provided | Document name (e.g. "National ID") |
| `document1TypeId` | Required if document1 provided | Document type ID |
| `document2` | No | Second document file |
| `document2Name` | Required if document2 provided | Document name |
| `document2TypeId` | Required if document2 provided | Document type ID |
| `document3` | No | Third document file |
| `document3Name` | Required if document3 provided | Document name |
| `document3TypeId` | Required if document3 provided | Document type ID |

Response `201 Created`:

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
    "borrowerPhoto": "/uploads/borrowers/photos/abc123.jpg",
    "gender": "MALE",
    "maritalStatus": "MARRIED",
    "dateOfBirth": "1990-03-15",
    "identificationNumber": "1199080000000000",
    "mobile": "+250788123456",
    "assignedOfficerId": 1,
    "assignedOfficerName": "Jean Bizimana",
    "status": "PENDING_APPROVAL",
    "createdAt": "2026-07-23T10:00:00",
    "updatedAt": "2026-07-23T10:00:00"
  }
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

Use `PUT /api/borrowers/{id}` to change `branchId` or `assignedOfficerId` (Loan Officer ID).
Use `PUT /api/borrowers/{id}` with `multipart/form-data` and a new `borrowerPhoto`, `photo`, or `image` file to replace the stored borrower image path.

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

### Upload Borrower Document (File Upload)

```http
POST /api/borrower-documents
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

| Field | Required | Description |
|---|---|---|
| `borrowerId` | Yes | ID of the borrower |
| `documentTypeId` | Yes | ID of the document type |
| `documentName` | Yes | Name of the document (e.g. "National ID") |
| `file` | Yes | The file to upload. `document` or `attachment` field names are also accepted |
| `issueDate` | No | Issue date (yyyy-MM-dd) |
| `expiryDate` | No | Expiry date (yyyy-MM-dd) |
| `uploadedById` | No | ID of the user uploading |
| `status` | No | `ACTIVE`, `EXPIRED`, or `REJECTED`. Default is `ACTIVE` |

Response `201 Created`:

```json
{
  "success": true,
  "message": "Borrower document uploaded successfully",
  "data": {
    "id": 1,
    "borrowerId": 1,
    "borrowerName": "Jean Ndayisaba",
    "documentTypeId": 1,
    "documentTypeName": "National ID",
    "documentName": "Jean National ID",
    "filePath": "/uploads/borrower-documents/abc123.pdf",
    "issueDate": "2020-01-01",
    "expiryDate": "2030-01-01",
    "uploadedById": 1,
    "uploadedByName": "Jane Admin",
    "status": "ACTIVE",
    "createdAt": "2026-07-23T10:00:00",
    "updatedAt": "2026-07-23T10:00:00"
  }
}
```

### Register Borrower Document (JSON with file path)

If you already have the file stored, you can register it directly:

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
3. Create a loan officer with `POST /api/loan-officers`.
4. Create borrower with `POST /api/borrowers` using the loan officer ID as `assignedOfficerId`.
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

### Loan Product Penalty Settings

Product penalty settings are the default rules used by every loan created under that product, unless the loan has its own override.

```http
GET /api/loan-products/{id}/penalty-settings
PUT /api/loan-products/{id}/penalty-settings
GET /api/loan-products/{id}/penalty-rules
POST /api/loan-products/{id}/penalty-rules
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "Standard 2026",
  "description": "Default penalty rule for 2026 loans",
  "effectiveFrom": "2026-01-01",
  "effectiveTo": null,
  "appliesToLoansReleasedFrom": "2026-01-01",
  "active": true,
  "lateRepaymentPenalty": {
    "enabled": true,
    "gracePeriodDays": 5,
    "penaltyType": "PERCENTAGE",
    "penaltyRate": 2.00,
    "frequency": "MONTHLY",
    "calculationBase": "OUTSTANDING_INSTALLMENT",
    "maximumPenalty": 100000
  },
  "afterMaturityPenalty": {
    "enabled": false
  },
  "incomeAccountId": null,
  "createdById": 1,
  "updatedById": 1
}
```

If `incomeAccountId` is omitted, the backend uses `4030 - Penalty on Loans`.
Multiple product rules are allowed. The backend chooses the applicable active rule with the latest `effectiveFrom`.

### Loan Penalty Settings

This endpoint returns the complete penalty page data for one loan. It clearly indicates whether the loan uses product settings or a loan-level override.

```http
GET /api/loans/{id}/penalty-settings
```

Override endpoints:

```http
PUT /api/loans/{id}/penalty-override
DELETE /api/loans/{id}/penalty-override
Authorization: Bearer <token>
Content-Type: application/json
```

The override request body uses the same shape as product penalty settings.
Loan-level settings are stored in the `loan_penalty_settings` table. At approval, product defaults are copied into this table with `settingsSource=PRODUCT_SNAPSHOT`; later manual changes use `settingsSource=LOAN_OVERRIDE`.

Response data:

```json
{
  "loanId": 1,
  "loanNumber": "1000002",
  "loanProductId": 1,
  "loanProductName": "Business Loan",
  "penaltySource": "PRODUCT_SNAPSHOT",
  "penaltySourceLabel": "Product Snapshot",
  "effectiveFrom": "2026-07-16",
  "overrideConfigured": false,
  "overrideStatus": "Not Configured",
  "activeSettings": {
    "lateRepaymentPenalty": {
      "enabled": true,
      "status": "Enabled",
      "gracePeriodDays": 5,
      "penaltyType": "PERCENTAGE",
      "penaltyRate": 2.00,
      "frequency": "MONTHLY",
      "calculationBase": "OUTSTANDING_INSTALLMENT",
      "maximumPenalty": 100000,
      "incomeAccountCode": "4030",
      "incomeAccountName": "Penalty on Loans"
    },
    "afterMaturityPenalty": {
      "enabled": false,
      "status": "Disabled",
      "gracePeriodDays": null,
      "penaltyType": null,
      "penaltyRate": null,
      "frequency": null,
      "calculationBase": null,
      "maximumPenalty": null,
      "incomeAccountCode": "4030",
      "incomeAccountName": "Penalty on Loans"
    }
  },
  "productSettings": {},
  "loanSettings": null
}
```

Rules:

- `penaltySource=PRODUCT_SNAPSHOT` means the loan is using the frozen product settings copied at approval.
- `penaltySource=LOAN_OVERRIDE` means the loan settings were manually changed after the snapshot.
- Disabled rules are still returned with full fields so the frontend can show a complete summary instead of blank space.
- Generated penalty charges are stored separately in `generated_loan_penalties`.

## Chart of Accounts

Default locked accounts are seeded for `Great Company Admin`. Chart accounts reference
`account_groups`, `account_types`, and `cash_flow_types` by ID.

## Account Groups

### Create Account Group

```http
POST /api/account-groups# IAM Charity Backend API Documentation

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
    "systemRole": false,
    "active": true,
    "createdAt": "2026-06-22T13:00:00",
    "updatedAt": "2026-06-22T13:00:00"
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
        "systemRole": false,
        "active": true,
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
  "description": "Branch manager role",
  "active": true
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

## Role-Based Access Control

Run `permissions_rbac.sql` before using these endpoints so permission modules, features, actions, permissions, role permissions, and user roles exist.

### Get Permissions

```http
GET /api/permissions
Authorization: Bearer <token>
```

Returns the permission catalog used by the role configuration UI.

### Get Role Permissions

```http
GET /api/roles/{roleId}/permissions
Authorization: Bearer <token>
```

### Replace Role Permissions

```http
PUT /api/roles/{roleId}/permissions
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "permissionIds": [1, 2, 3],
  "grantedBy": 1
}
```

This replaces the role's current permissions with the submitted list.

### Get User Roles

```http
GET /api/users/{userId}/roles
Authorization: Bearer <token>
```

### Assign User Role

```http
POST /api/users/{userId}/roles
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "roleId": 2,
  "branchId": 1,
  "dataScope": "BRANCH",
  "assignedBy": 1,
  "expiresAt": null
}
```

Supported `dataScope` values are defined by the database: `OWN`, `ASSIGNED`, `BRANCH`, `MULTIPLE_BRANCHES`, `ORGANIZATION`.

### Deactivate User Role

```http
DELETE /api/users/{userId}/roles/{userRoleId}
Authorization: Bearer <token>
```

This deactivates the user-role assignment instead of deleting the user.

### Get User Effective Permissions

```http
GET /api/users/{userId}/permissions
Authorization: Bearer <token>
```

The login JWT also includes a `permissions` claim. Spring Security authorities include the legacy role authority and all effective permission codes.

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

- Loan Officer CRUD
- Borrower CRUD
- Assign borrower to branch
- Assign loan officer to borrower
- Borrower group CRUD
- Add borrowers to groups
- Document type CRUD
- Register uploaded borrower documents

All Phase 2 endpoints require authentication.

## Loan Officers

Loan officers are responsible for managing borrowers and loans. A loan officer can optionally be linked to a system user for login access, but can also work entirely outside the system.

Loan officer statuses:

- `ACTIVE`
- `INACTIVE`

### Create Loan Officer

```http
POST /api/loan-officers
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "userId": 1,
  "branchId": 1,
  "firstName": "Jean",
  "lastName": "Bizimana",
  "phone": "+250788444444",
  "status": "ACTIVE"
}
```

`userId` is optional. If provided, this loan officer can log in to the system using that user account. If omitted, the loan officer operates purely as a field officer.

`branchId` is optional because an officer may work across multiple branches.

Response `201 Created`:

```json
{
  "success": true,
  "message": "Loan officer created successfully",
  "data": {
    "id": 1,
    "userId": 1,
    "userName": "Jane Admin",
    "branchId": 1,
    "branchName": "Kigali Main Branch",
    "firstName": "Jean",
    "lastName": "Bizimana",
    "phone": "+250788444444",
    "status": "ACTIVE",
    "createdAt": "2026-07-23T10:00:00",
    "updatedAt": "2026-07-23T10:00:00"
  }
}
```

### Get All Loan Officers

```http
GET /api/loan-officers?page=0&size=10
Authorization: Bearer <token>
```

Query parameters:

- `page`: zero-based page number. Default is `0`.
- `size`: number of records per page. Default is `10`.

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loan officers retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "userId": 1,
        "userName": "Jane Admin",
        "branchId": 1,
        "branchName": "Kigali Main Branch",
        "firstName": "Jean",
        "lastName": "Bizimana",
        "phone": "+250788444444",
        "status": "ACTIVE",
        "createdAt": "2026-07-23T10:00:00",
        "updatedAt": "2026-07-23T10:00:00"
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

### Get Loan Officer By ID

```http
GET /api/loan-officers/{id}
Authorization: Bearer <token>
```

### Update Loan Officer

```http
PUT /api/loan-officers/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "userId": 1,
  "branchId": 2,
  "firstName": "Jean",
  "lastName": "Bizimana Updated",
  "phone": "+250788555555",
  "status": "ACTIVE"
}
```

All fields are optional during update.

### Delete Loan Officer

```http
DELETE /api/loan-officers/{id}
Authorization: Bearer <token>
```

Response `200 OK`:

```json
{
  "success": true,
  "message": "Loan officer deleted successfully",
  "data": null
}
```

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

`assignedOfficerId` is the ID of a Loan Officer (from `/api/loan-officers`). It is optional.

`clientNumber` is optional. If omitted, the system auto-generates one using the BORROWER number sequence (e.g. `BRW-100001`).

### Create Borrower with Photo and Documents (Multipart)

```http
POST /api/borrowers
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Multipart fields:

**Borrower fields** (same names as JSON request):

| Field | Required | Description |
|---|---|---|
| `branchId` | Yes | Branch ID |
| `firstName` | Yes | First name |
| `lastName` | Yes | Last name |
| `gender` | Yes | MALE, FEMALE, or OTHER |
| `mobile` | Yes | Phone number |
| `clientNumber` | No | Auto-generated if omitted |
| `title` | No | Mr, Mrs, Miss, Dr, Prof, Chief, Alhaji, Alhaja |
| `middleName` | No | Middle name |
| `maritalStatus` | No | SINGLE, MARRIED, DIVORCED, WIDOWED, SEPARATED |
| `dateOfBirth` | No | Date of birth (yyyy-MM-dd) |
| `identificationNumber` | No | National ID number |
| `assignedOfficerId` | No | Loan Officer ID |
| `createdById` | No | User ID of creator |

**Photo field:**

| Field | Description |
|---|---|
| `borrowerPhoto` | Borrower photo image. `photo` or `image` are also accepted |

**Document fields** (up to 3 documents):

| Field | Required | Description |
|---|---|---|
| `document1` | No | First document file |
| `document1Name` | Required if document1 provided | Document name (e.g. "National ID") |
| `document1TypeId` | Required if document1 provided | Document type ID |
| `document2` | No | Second document file |
| `document2Name` | Required if document2 provided | Document name |
| `document2TypeId` | Required if document2 provided | Document type ID |
| `document3` | No | Third document file |
| `document3Name` | Required if document3 provided | Document name |
| `document3TypeId` | Required if document3 provided | Document type ID |

Response `201 Created`:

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
    "borrowerPhoto": "/uploads/borrowers/photos/abc123.jpg",
    "gender": "MALE",
    "maritalStatus": "MARRIED",
    "dateOfBirth": "1990-03-15",
    "identificationNumber": "1199080000000000",
    "mobile": "+250788123456",
    "assignedOfficerId": 1,
    "assignedOfficerName": "Jean Bizimana",
    "status": "PENDING_APPROVAL",
    "createdAt": "2026-07-23T10:00:00",
    "updatedAt": "2026-07-23T10:00:00"
  }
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

Use `PUT /api/borrowers/{id}` to change `branchId` or `assignedOfficerId` (Loan Officer ID).
Use `PUT /api/borrowers/{id}` with `multipart/form-data` and a new `borrowerPhoto`, `photo`, or `image` file to replace the stored borrower image path.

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

### Upload Borrower Document (File Upload)

```http
POST /api/borrower-documents
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

| Field | Required | Description |
|---|---|---|
| `borrowerId` | Yes | ID of the borrower |
| `documentTypeId` | Yes | ID of the document type |
| `documentName` | Yes | Name of the document (e.g. "National ID") |
| `file` | Yes | The file to upload. `document` or `attachment` field names are also accepted |
| `issueDate` | No | Issue date (yyyy-MM-dd) |
| `expiryDate` | No | Expiry date (yyyy-MM-dd) |
| `uploadedById` | No | ID of the user uploading |
| `status` | No | `ACTIVE`, `EXPIRED`, or `REJECTED`. Default is `ACTIVE` |

Response `201 Created`:

```json
{
  "success": true,
  "message": "Borrower document uploaded successfully",
  "data": {
    "id": 1,
    "borrowerId": 1,
    "borrowerName": "Jean Ndayisaba",
    "documentTypeId": 1,
    "documentTypeName": "National ID",
    "documentName": "Jean National ID",
    "filePath": "/uploads/borrower-documents/abc123.pdf",
    "issueDate": "2020-01-01",
    "expiryDate": "2030-01-01",
    "uploadedById": 1,
    "uploadedByName": "Jane Admin",
    "status": "ACTIVE",
    "createdAt": "2026-07-23T10:00:00",
    "updatedAt": "2026-07-23T10:00:00"
  }
}
```

### Register Borrower Document (JSON with file path)

If you already have the file stored, you can register it directly:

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
3. Create a loan officer with `POST /api/loan-officers`.
4. Create borrower with `POST /api/borrowers` using the loan officer ID as `assignedOfficerId`.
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

### Loan Product Penalty Settings

Product penalty settings are the default rules used by every loan created under that product, unless the loan has its own override.

```http
GET /api/loan-products/{id}/penalty-settings
PUT /api/loan-products/{id}/penalty-settings
GET /api/loan-products/{id}/penalty-rules
POST /api/loan-products/{id}/penalty-rules
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "name": "Standard 2026",
  "description": "Default penalty rule for 2026 loans",
  "effectiveFrom": "2026-01-01",
  "effectiveTo": null,
  "appliesToLoansReleasedFrom": "2026-01-01",
  "active": true,
  "lateRepaymentPenalty": {
    "enabled": true,
    "gracePeriodDays": 5,
    "penaltyType": "PERCENTAGE",
    "penaltyRate": 2.00,
    "frequency": "MONTHLY",
    "calculationBase": "OUTSTANDING_INSTALLMENT",
    "maximumPenalty": 100000
  },
  "afterMaturityPenalty": {
    "enabled": false
  },
  "incomeAccountId": null,
  "createdById": 1,
  "updatedById": 1
}
```

If `incomeAccountId` is omitted, the backend uses `4030 - Penalty on Loans`.
Multiple product rules are allowed. The backend chooses the applicable active rule with the latest `effectiveFrom`.

### Loan Penalty Settings

This endpoint returns the complete penalty page data for one loan. It clearly indicates whether the loan uses product settings or a loan-level override.

```http
GET /api/loans/{id}/penalty-settings
```

Override endpoints:

```http
PUT /api/loans/{id}/penalty-override
DELETE /api/loans/{id}/penalty-override
Authorization: Bearer <token>
Content-Type: application/json
```

The override request body uses the same shape as product penalty settings.
Loan-level settings are stored in the `loan_penalty_settings` table. At approval, product defaults are copied into this table with `settingsSource=PRODUCT_SNAPSHOT`; later manual changes use `settingsSource=LOAN_OVERRIDE`.

Response data:

```json
{
  "loanId": 1,
  "loanNumber": "1000002",
  "loanProductId": 1,
  "loanProductName": "Business Loan",
  "penaltySource": "PRODUCT_SNAPSHOT",
  "penaltySourceLabel": "Product Snapshot",
  "effectiveFrom": "2026-07-16",
  "overrideConfigured": false,
  "overrideStatus": "Not Configured",
  "activeSettings": {
    "lateRepaymentPenalty": {
      "enabled": true,
      "status": "Enabled",
      "gracePeriodDays": 5,
      "penaltyType": "PERCENTAGE",
      "penaltyRate": 2.00,
      "frequency": "MONTHLY",
      "calculationBase": "OUTSTANDING_INSTALLMENT",
      "maximumPenalty": 100000,
      "incomeAccountCode": "4030",
      "incomeAccountName": "Penalty on Loans"
    },
    "afterMaturityPenalty": {
      "enabled": false,
      "status": "Disabled",
      "gracePeriodDays": null,
      "penaltyType": null,
      "penaltyRate": null,
      "frequency": null,
      "calculationBase": null,
      "maximumPenalty": null,
      "incomeAccountCode": "4030",
      "incomeAccountName": "Penalty on Loans"
    }
  },
  "productSettings": {},
  "loanSettings": null
}
```

Rules:

- `penaltySource=PRODUCT_SNAPSHOT` means the loan is using the frozen product settings copied at approval.
- `penaltySource=LOAN_OVERRIDE` means the loan settings were manually changed after the snapshot.
- Disabled rules are still returned with full fields so the frontend can show a complete summary instead of blank space.
- Generated penalty charges are stored separately in `generated_loan_penalties`.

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

### Account Types

Account types are lookup records used when creating Chart of Accounts. They are seeded by
the backend and can be filtered by account group.

```http
GET /api/account-types
GET /api/account-types?groupId=1
GET /api/account-types/{id}
Authorization: Bearer <token>
```

Response item:

```json
{
  "id": 1,
  "name": "Cash and Bank",
  "description": null,
  "groupId": 1,
  "groupName": "Assets",
  "createdAt": "2026-07-14T14:58:00"
}
```

### Cash Flow Types

Cash flow types are used by Chart of Accounts and cash flow reporting.

```http
GET /api/cash-flow-types
GET /api/cash-flow-types/{id}
POST /api/cash-flow-types
PUT /api/cash-flow-types/{id}
DELETE /api/cash-flow-types/{id}
Authorization: Bearer <token>
```

Create/update request:

```json
{
  "name": "Operating activities",
  "description": "Cash flows from operating activities"
}
```

Response item:

```json
{
  "id": 1,
  "name": "Operating activities",
  "description": "Cash flows from operating activities",
  "createdAt": "2026-07-14T15:35:00",
  "updatedAt": "2026-07-14T15:35:00"
}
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

## Bank Accounts

Bank accounts connect real bank/cash accounts to Chart of Accounts records. The selected
`chartAccountId` is the accounting account used when money is received or paid from that
bank account.

```http
GET /api/bank-accounts?active=true
GET /api/bank-accounts/default
GET /api/bank-accounts/{id}
POST /api/bank-accounts
PUT /api/bank-accounts/{id}
DELETE /api/bank-accounts/{id}
```

Create/update request:

```json
{
  "bankName": "Bank of Kigali",
  "accountName": "Main Operating Account",
  "accountNumber": "1234567890",
  "chartAccountId": 10,
  "openingBalance": 5000000,
  "openingBalanceDate": "2026-07-14",
  "defaultAccount": true,
  "active": true
}
```

Response data:

```json
{
  "id": 1,
  "bankName": "Bank of Kigali",
  "accountName": "Main Operating Account",
  "accountNumber": "1234567890",
  "chartAccountId": 10,
  "chartAccountCode": "1010",
  "chartAccountName": "Cash",
  "openingBalance": 5000000,
  "openingBalanceDate": "2026-07-14",
  "defaultAccount": true,
  "active": true,
  "createdAt": "2026-07-14T11:55:00",
  "updatedAt": "2026-07-14T11:55:00"
}
```

Rules:

- `bankName`, `accountName`, `accountNumber`, and `chartAccountId` are required.
- `accountNumber` must be unique.
- `chartAccountId` must reference an existing `chart_of_accounts.id`.
- `openingBalance` defaults to `0`.
- If `openingBalance` is greater than `0`, `openingBalanceDate` is required.
- Only one bank account can be default. When a new default is saved, the old default is cleared.
- `DELETE /api/bank-accounts/{id}` is a soft delete and sets `active=false`.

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

The `loanOfficerId` field in loan requests refers to a Loan Officer ID from `/api/loan-officers`.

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
`POST /api/loans` always saves the loan as `DRAFT`. The form's **Submit for Approval**
button should first save or update the draft, then call `POST /api/loans/{id}/submit`.
Draft validation is relaxed so incomplete application details can be saved, but negative
or malformed numeric values are rejected.
`maturityDate` is not a create-time input in the current workflow. The backend calculates
the final maturity date when the loan is disbursed, using the real `disbursementDate`,
loan term, repayment frequency, and generated repayment schedule.
Loan accounting mappings such as `1010 Cash`, `1210 Gross Loans - Principal`, and income
receivable accounts remain system configuration for a later accounting phase.

### Loan CRUD

```http
GET /api/loans?page=0&size=10
GET /api/loans/{id}
GET /api/loans/{id}/terms
PUT /api/loans/{id}
DELETE /api/loans/{id}
Authorization: Bearer <token>
```

`DELETE /api/loans/{id}` is a hard delete for application records only. It is allowed only
when the loan status is `DRAFT`, `RETURNED`, or `REJECTED`, and the loan has no
disbursement or repayment records. The backend removes dependent application data such as
draft schedules, guarantors, collateral records, loan files, collection notes, approval
history, and penalty snapshots before deleting the loan. Loan file folder parent-child
links are cleared before folder deletion so nested folders do not block the delete.
Disbursed, active, completed, defaulted, written off, pending approval, and approved loans
must be cancelled or handled through workflow actions instead of hard deletion.

Final repayment schedules are only available after loan disbursement. Schedule endpoints
return an empty list for `DRAFT`, `PENDING_APPROVAL`, `RETURNED`, `APPROVED`, and `REJECTED`
loans because the final schedule is generated from the actual disbursement date.

`GET /api/loans/{id}` includes borrower summary fields for the loan details header:

```json
{
  "borrowerClientNumber": "CL-0001",
  "borrowerDateOfBirth": "1990-01-15",
  "borrowerAge": 36,
  "borrowerBusinessName": "Ndayisaba Traders",
  "borrowerWorkingStatus": "SELF_EMPLOYED",
  "borrowerOccupation": "Retail Trader",
  "borrowerMonthlyIncome": 750000,
  "borrowerAddress": "KN 1 Ave",
  "borrowerCity": "Kigali",
  "borrowerProvinceState": "Kigali",
  "borrowerCountry": "Rwanda",
  "borrowerLocation": "KN 1 Ave, Kigali, Rwanda"
}
```

Frontend note: `borrowerAge` can legitimately be `0`, so render it with a nullish check
such as `borrowerAge ?? "-"`, not `borrowerAge || "-"`.

### Loan Terms

Returns the data needed for the Loan Terms tab on the loan details screen.

```http
GET /api/loans/{id}/terms
Authorization: Bearer <token>
```

Response data:

```json
{
  "loanId": 1,
  "loanNumber": "1000002",
  "loanStatus": "ACTIVE",
  "loanStatusLabel": "Active",
  "loanApplicationId": "1000002",
  "loanProductId": 1,
  "loanProductName": "Business Loan",
  "loanReminders": "None",
  "disbursedBy": "Cash",
  "principalAmount": 2000000,
  "currency": "RWF",
  "loanReleaseDate": "2026-07-07",
  "loanInterestMethod": "REDUCING_BALANCE_EQUAL_INSTALLMENTS",
  "loanInterestMethodLabel": "Reducing Balance - Equal Installments",
  "loanInterestRate": 12.00,
  "loanInterest": "12%/Month(Nominal APR: 144%)",
  "loanTermMonths": 12,
  "loanDuration": "1 Year",
  "repaymentCycle": "MONTHLY",
  "repaymentCycleLabel": "Monthly",
  "numberOfRepayments": 12,
  "decimalPlaces": "Round Off to 2 Decimal Places",
  "interestStartDate": "2026-07-07",
  "description": "None",
  "sourceOfPrincipalAmount": "Cash",
  "openedAt": "2026-07-07T17:13:00",
  "loanStatusHistory": []
}
```

### Submit Loan For Review

Use this endpoint when a loan was previously saved as draft and the user later clicks Submit.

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

Only loans in `DRAFT` or `RETURNED` status can be submitted. Legacy `PENDING` loans are
also accepted for compatibility. The backend runs full submission validation, changes the
loan to `PENDING_APPROVAL`, records `submittedBy` and `submittedAt`, and writes a
`SUBMITTED` approval-history entry. No journal entry is created and no money is released.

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

Approval records the approved amount and reviewer decision. It does not create the final
repayment schedule and does not set the final `maturityDate`. The final schedule and
`maturityDate` are calculated during disbursement from the actual release date.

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

Only loans in `PENDING_APPROVAL` status can be rejected. Legacy `UNDER_REVIEW` loans are
also accepted for compatibility.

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

Only loans in `PENDING_APPROVAL` status can be returned. The backend changes the loan to
`RETURNED`, records `returnedBy`, `returnedAt`, and `returnReason`, and keeps the same
loan record available for correction and resubmission.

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
  "sourceAccountId": 10,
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
- `sourceAccountId` references `chart_of_accounts.id` for the cash/bank account used to release funds.
- If `sourceAccountId` is omitted, the backend uses the default Cash account code `1010`.
- On success the loan status changes to `DISBURSED`.
- On success the backend calculates `firstRepaymentDate` if it was not already set.
- On success the backend regenerates the repayment schedule from the real `disbursementDate`.
- On success the backend sets the loan `maturityDate` from the last generated installment due date.
- On success the backend creates an accounting journal entry:
  - Debit `1210 Gross Loans - Principal`
  - Credit the selected source cash/bank account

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
  "receivedAccountId": 10,
  "referenceNumber": "MOB-123456",
  "receivedById": 1,
  "notes": "July installment"
}
```

Notes:

- `loanId` is required. The loan must have status `DISBURSED` or `ACTIVE`.
- `amountPaid` is required and must be greater than 0.
- `scheduleId` is optional. When provided, it must belong to the specified loan.
- The backend automatically allocates `amountPaid` to fees, penalties, interest, and principal based on the repayment schedule.
- Payments greater than the outstanding schedule balance are rejected until overpayment handling is implemented.
- `paymentDate` defaults to today if omitted.
- `paymentMethod` defaults to `cash` if omitted.
- `receivedAccountId` references `chart_of_accounts.id` for the cash/bank account receiving the repayment.
- If `receivedAccountId` is omitted, the backend uses the default Cash account code `1010`.
- `receiptNumber` is auto-generated by the system.
- The repayment is immediately applied to the linked schedule installment.
- On success the backend creates an accounting journal entry:
  - Debit the selected received cash/bank account for the total allocated payment.
  - Credit `1210 Gross Loans - Principal` for principal paid.
  - Credit `4010 Interest on Loans` for interest paid.
  - Credit `4020 Fee and Commission on Loans` for fees paid.
  - Credit `4030 Penalty on Loans` for penalties paid.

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
    "feesPaid": 0,
    "penaltyPaid": 0,
    "paymentMethod": "mobile_money",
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
| `oldestUnpaidDueDate` | Oldest overdue installment due date |
| `missedInstallments` | Number of installments past due date |
| `overduePrincipal` | Unpaid principal on overdue installments |
| `overdueInterest` | Unpaid interest on overdue installments |
| `overdueFees` | Unpaid fees on overdue installments |
| `overduePenalties` | Unpaid penalties on overdue installments |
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
        "oldestUnpaidDueDate": "2026-08-01",
        "missedInstallments": 2,
        "overduePrincipal": 300000.00,
        "overdueInterest": 70000.00,
        "overdueFees": 0.00,
        "overduePenalties": 3333.34,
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
      "oldestUnpaidDueDate": "2026-08-01",
      "missedInstallments": 2,
      "overduePrincipal": 300000.00,
      "overdueInterest": 70000.00,
      "overdueFees": 0.00,
      "overduePenalties": 3333.34,
      "totalArrearsAmount": 373333.34,
      "daysInArrears": 15,
      "totalOutstandingBalance": 1813333.33
    }
  ]
}
```

## Loan Dues — Additional Endpoints

### Get Past Maturity Date Loans

Returns disbursed or active loans whose maturity date has passed and that still have an
outstanding balance or unpaid repayment schedules. For this endpoint, `daysOverdue` is
calculated from the loan `maturityDate`, and unpaid schedules are treated as overdue after
loan maturity. Future `nextDueDate` values are not shown for past-maturity loans.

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

## Collection Sheets

Collection sheets are read-only reports used by loan officers to identify loans and
installments that need collection follow-up. These endpoints do not record repayments.

All responses are wrapped in the standard API envelope:

```json
{
  "success": true,
  "message": "...",
  "data": {
    "rows": [],
    "totals": {}
  }
}
```

### Daily Collection Sheet

Returns unpaid installments due within the selected collection period.

```http
GET /api/collection-sheets/daily?branchId=1&fromDate=2026-07-04&toDate=2026-07-04
Authorization: Bearer <token>
```

Query parameters:

- `branchId`: required. Branch to generate the report for.
- `loanProductId`: optional. Filters by loan product.
- `loanOfficerId`: optional. Filters by assigned loan officer.
- `fromDate`: required. Start date in `yyyy-MM-dd` format.
- `toDate`: required. End date in `yyyy-MM-dd` format.

Rows:

```json
{
  "borrowerId": 1,
  "borrowerName": "Jane Doe",
  "loanId": 10,
  "loanNumber": "LN-000010",
  "scheduleId": 25,
  "dueDate": "2026-07-04",
  "installmentNumber": 3,
  "principalDue": 50000.00,
  "interestDue": 5000.00,
  "feesDue": 0.00,
  "penaltyDue": 0.00,
  "totalDue": 55000.00,
  "phone": "0780000000",
  "loanOfficer": "Loan Officer Name",
  "branch": "Main Branch"
}
```

Totals:

```json
{
  "totalLoans": 3,
  "totalInstallments": 4,
  "totalPrincipalDue": 200000.00,
  "totalInterestDue": 20000.00,
  "totalPenalties": 0.00,
  "totalAmountDue": 220000.00
}
```

### Missed Repayment Sheet

Returns unpaid installments with due dates before the selected missed-until date.

```http
GET /api/collection-sheets/missed?branchId=1&missedUntilDate=2026-07-04
Authorization: Bearer <token>
```

Query parameters:

- `branchId`: required.
- `loanProductId`: optional.
- `loanOfficerId`: optional.
- `missedUntilDate`: required. Cutoff date in `yyyy-MM-dd` format.

Rows:

```json
{
  "borrowerName": "Jane Doe",
  "loanNumber": "LN-000010",
  "installmentNumber": 2,
  "dueDate": "2026-06-04",
  "daysLate": 30,
  "principalDue": 50000.00,
  "interestDue": 5000.00,
  "penaltyDue": 1000.00,
  "totalDue": 56000.00,
  "phone": "0780000000"
}
```

Totals:

```json
{
  "totalOverdueLoans": 2,
  "totalOverdueInstallments": 3,
  "totalPrincipal": 150000.00,
  "totalInterest": 15000.00,
  "totalPenalty": 3000.00,
  "grandTotal": 168000.00
}
```

### Past Maturity Date Loans

Returns active loans whose maturity date has passed and that still have unpaid schedules.
Each loan appears once.

```http
GET /api/collection-sheets/maturity?branchId=1&maturityDate=2026-07-04
Authorization: Bearer <token>
```

Query parameters:

- `branchId`: required.
- `loanProductId`: optional.
- `loanOfficerId`: optional.
- `maturityDate`: required. Maturity cutoff date in `yyyy-MM-dd` format.

Rows:

```json
{
  "borrowerName": "Jane Doe",
  "loanNumber": "LN-000010",
  "releasedDate": "2026-01-04",
  "maturityDate": "2026-06-04",
  "outstandingPrincipal": 100000.00,
  "outstandingInterest": 10000.00,
  "outstandingPenalty": 2000.00,
  "totalOutstanding": 112000.00,
  "phone": "0780000000",
  "loanOfficer": "Loan Officer Name"
}
```

Totals:

```json
{
  "totalLoans": 2,
  "totalOutstandingPrincipal": 200000.00,
  "totalOutstandingInterest": 20000.00,
  "totalOutstandingPenalty": 4000.00,
  "grandTotalOutstanding": 224000.00
}
```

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

The same endpoint also accepts `multipart/form-data` when saving an image or documents with the collateral.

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
- For multipart create, send regular fields as form fields. Send up to 5 collateral images as `collateralImages`, repeated `collateralImage`, `collateralPhotos`, repeated `collateralPhoto`, `images`, repeated `image`, `photos`, or repeated `photo`.
- For multipart create, send supporting documents as `documents`, `documentFiles`, or `files`. Send optional display names as `documentNames`, or one shared/display name as `documentName`. No document type is required or stored for collateral documents.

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
    "collateralImagePath": "/uploads/collaterals/1/images/example.jpg",
    "assetDetails": {
      "registrationNumber": "RAB123A",
      "engineNumber": "ENG23456",
      "chassisNumber": "CH98765",
      "model": "Toyota Corolla",
      "year": 2023,
      "colour": "White",
      "mileage": 35000
    },
    "images": [],
    "documents": [],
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

The same endpoint also accepts `multipart/form-data` to replace the collateral image or add documents during update.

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
- Multipart update accepts the same file fields as create.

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

- `file`: required. The file to upload.
- `documentName`: optional. Display name for the document. If omitted, the backend uses the uploaded file name.
- No document type is required or stored for collateral documents.

### Upload Collateral Image

```http
POST /api/collaterals/{id}/images
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

- `file`: required. Image file to upload.

Rules:

- A collateral can have a maximum of 5 images.

### Get Collateral Images

```http
GET /api/collaterals/{id}/images
Authorization: Bearer <token>
```

### Delete Collateral Image

```http
DELETE /api/collaterals/images/{imageId}
Authorization: Bearer <token>
```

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

## Loan Files

Loan files provide a folder tree and uploaded file repository for each loan. The backend creates the root folder `Loan Files` automatically when the tree is first requested.

### Load Folder Tree

```http
GET /api/loans/{loanId}/files/tree
Authorization: Bearer <token>
```

### Create Folder

```http
POST /api/loans/{loanId}/folders
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "parentFolderId": 1,
  "name": "Contract",
  "description": "Signed loan contracts",
  "createdBy": 1
}
```

If `parentFolderId` is omitted, the backend creates the folder under the root `Loan Files` folder.

### Rename Folder

```http
PATCH /api/loans/{loanId}/folders/{folderId}
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "name": "Signed Contracts",
  "description": "Signed contracts and amendments",
  "updatedBy": 1
}
```

The root folder cannot be renamed.

### Delete Folder

```http
DELETE /api/loans/{loanId}/folders/{folderId}?deletedBy=1
Authorization: Bearer <token>
```

The backend rejects deletion when the folder contains files or active subfolders. The root folder cannot be deleted.

### Upload Files

```http
POST /api/loans/{loanId}/folders/{folderId}/files
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

- `files` or `files[]`: one or more files.
- `description`: optional.
- `documentType`: optional.
- `uploadedBy`: optional user id.

Allowed extensions: `pdf`, `doc`, `docx`, `xls`, `xlsx`, `png`, `jpg`, `jpeg`.

### Download File

```http
GET /api/loans/{loanId}/files/{fileId}/download
Authorization: Bearer <token>
```

The backend verifies that the file belongs to the selected loan.

### Update File

```http
PATCH /api/loans/{loanId}/files/{fileId}
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "displayName": "Signed Loan Agreement.pdf",
  "description": "Signed by borrower and guarantor",
  "documentType": "Agreement",
  "updatedBy": 1
}
```

### Move File

```http
PATCH /api/loans/{loanId}/files/{fileId}/move
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "destinationFolderId": 7,
  "movedBy": 1
}
```

### Delete File

```http
DELETE /api/loans/{loanId}/files/{fileId}?deletedBy=1
Authorization: Bearer <token>
```

Files are soft-deleted. Physical files remain on disk for audit unless manually removed by storage policy.

## Asset Management

Asset Management registers, tracks, depreciates, transfers, verifies, maintains, disposes, and reports on organizational assets.

The module supports:

- Capitalized assets, which affect financial statements and depreciation/disposal reporting.
- Non-capitalized assets, which are tracking-only.

Implementation notes:

- `vendorId` references the shared Expense Management `vendors` table.
- `offsetAccountId` and disposal proceeds accounts reference `chart_of_accounts.id`.
- Capitalized asset acquisition posts an accounting journal on create.
- Non-capitalized assets are tracking-only and do not post acquisition journals.

### Asset Lookups

```http
GET /api/assets/lookups/depreciation-methods?active=true
GET /api/assets/lookups/statuses?active=true
GET /api/assets/lookups/conditions?active=true
GET /api/assets/lookups/acquisition-types?active=true
```

Seeded defaults include:

- Depreciation methods: `Straight Line`, `No Depreciation`
- Statuses: `In Service`, `Under Maintenance`, `Out of Service`, `Disposed`, `Written Off`
- Conditions: `Excellent`, `Good`, `Fair`, `Poor`, `Damaged`
- Acquisition types: `Purchased`, `Opening Balance`

### Asset Categories

```http
GET /api/asset-categories?active=true
POST /api/asset-categories
PUT /api/asset-categories/{id}
DELETE /api/asset-categories/{id}
```

Create/update request:

```json
{
  "name": "Computers",
  "description": "Computer equipment and laptops",
  "assetAccountId": 20,
  "accumulatedDepreciationAccountId": 21,
  "depreciationMethodId": 1,
  "usefulLifeMonths": 36,
  "defaultSalvagePercentage": 0,
  "active": true
}
```

Asset categories replace the old asset type/subtype structure. The category determines the asset account, accumulated depreciation account, default depreciation method, and default useful life.

System-filled accounting defaults:

- `depreciationExpenseAccountId` is automatically set to `5130 - Depreciation and Amortization Expenses`.
- Asset disposal gains and losses are posted with separate accounts: `4520 - Gain on Asset Disposal` and `5150 - Loss on Asset Disposal`.
- The frontend should not show those two fields on the category form.

No-depreciation behavior:

- If `depreciationMethodId` points to `No Depreciation`, the backend clears `accumulatedDepreciationAccountId`.
- It also clears `usefulLifeMonths` and sets `defaultSalvagePercentage` to `0`.
- For depreciable categories, `accumulatedDepreciationAccountId` and `usefulLifeMonths` are required.

### Assets

```http
GET /api/assets
```

Supported filters:

- `branchId`
- `assetCategoryId`
- `assetStatusId`
- `capitalized`

```http
GET /api/assets/{id}
POST /api/assets
PUT /api/assets/{id}
DELETE /api/assets/{id}
```

Create request:

```json
{
  "assetName": "Dell Latitude 5440",
  "assetCategoryId": 1,
  "branchId": 1,
  "vendorId": 1,
  "brand": "Dell",
  "model": "Latitude 5440",
  "capitalized": true,
  "acquisitionTypeId": 1,
  "acquisitionDate": "2026-07-05",
  "acquisitionValue": 1200000,
  "openingAccumulatedDepreciation": 0,
  "offsetAccountId": 10,
  "depreciationMethodId": 1,
  "inServiceDate": "2026-07-05",
  "usefulLifeMonths": 36,
  "salvageValue": 100000,
  "assetStatusId": 1,
  "assetConditionId": 1,
  "department": "Operations",
  "location": "Head Office",
  "custodian": "Jane Doe",
  "serialNumber": "SN12345",
  "assetTag": "IT-0001",
  "description": "Operations team laptop",
  "assignedTo": "Jane Doe",
  "createdById": 1
}
```

For opening balance assets, use:

```json
{
  "acquisitionTypeId": 2,
  "acquisitionDate": "2026-01-01",
  "acquisitionValue": 900000
}
```

Opening balance assets do not require `offsetAccountId`.

Opening balance assets credit Branch Equity automatically.

Lookup IDs:

- `assetCategoryId` references `asset_categories.id`.
- `acquisitionTypeId` references `acquisition_types.id`.
- `depreciationMethodId` references `depreciation_methods.id`. If omitted, the category default is used.
- `assetStatusId` references `asset_statuses.id`. If omitted, `In Service` is used.
- `assetConditionId` references `asset_conditions.id`.

Validation:

- Purchased assets require `offsetAccountId`.
- Opening balance assets do not require `offsetAccountId`.
- Straight-line depreciation requires `inServiceDate` and useful life.
- `openingAccumulatedDepreciation` must be between zero and `acquisitionValue`.
- `salvageValue` must be between zero and `acquisitionValue`.

Acquisition accounting:

- Purchased, capitalized asset:
  - Debit the asset category's `assetAccountId`.
  - Credit the asset's `offsetAccountId`.
  - Reference format: `ASSET-ACQUISITION-{assetId}`.
- Opening balance, capitalized asset:
  - Debit the asset category's `assetAccountId`.
  - Credit `3010 Branch Equity`.
  - Reference format: `ASSET-ACQUISITION-{assetId}`.
- The created asset response includes `acquisitionJournalEntryId` when a journal is posted.

Depreciation schedule generation:

- When a depreciable capitalized asset is created, the backend generates `asset_depreciation_schedules` rows automatically.
- Schedule rows are generated with month-end `depreciationDate` values and `status = PENDING`.
- Pending schedules do not create journals, do not create depreciation history, and do not reduce net book value.
- Net book value changes only after a depreciation schedule is posted into accounting and appears in `asset_depreciation_history`.

Existing database migration notes:

- Create `depreciation_methods`, `asset_statuses`, `asset_conditions`, `acquisition_types`, and `asset_categories`.
- Add these columns to `assets`: `asset_category_id`, `acquisition_type_id`, `depreciation_method_id`, `asset_status_id`, `asset_condition_id`, `offset_account_id`, `acquisition_journal_entry_id`, `opening_accumulated_depreciation`.
- The new V1 API no longer uses `asset_type_id`, `asset_subtype_id`, `acquisition_type`, `depreciation_method`, `asset_status`, or `asset_condition` on the `assets` table.
- Seed lookup rows are also created automatically by the backend on startup.

### Asset Disposal

```http
POST /api/assets/{id}/dispose/preview
POST /api/assets/{id}/dispose
```

Request:

```json
{
  "disposalTypeId": 1,
  "disposalDate": "2026-12-31",
  "saleAmount": 600000,
  "bankAccountId": 1,
  "buyerName": "Buyer Name",
  "referenceNumber": "SALE-001",
  "reason": "Sold after replacement",
  "notes": "Sold after replacement"
}
```

The backend calculates:

```text
gainOrLoss = saleAmount - bookValueAtDisposal
```

`POST /api/assets/{id}/dispose/preview` returns calculated original cost, posted accumulated depreciation, net book value, gain/loss, and journal lines without saving anything.

`POST /api/assets/{id}/dispose` posts the disposal journal and stores `journalEntryId` on the disposal record.

Disposal journal rules:

- Debit the selected bank account's mapped chart account for `saleAmount`, when sale amount is greater than zero.
- Debit accumulated depreciation account from the asset category for posted accumulated depreciation.
- Debit `5150 - Loss on Asset Disposal` when `bookValueAtDisposal > saleAmount`.
- Credit the asset category's fixed asset account for the original asset cost.
- Credit `4520 - Gain on Asset Disposal` when `saleAmount > bookValueAtDisposal`.

The asset status becomes `DISPOSED`, and future pending depreciation schedules after the disposal date are marked `SKIPPED`.

### Asset Verification

```http
POST /api/assets/{id}/verify
GET /api/assets/{id}/verifications
```

Request:

```json
{
  "verificationDate": "2026-07-05",
  "verifiedById": 1,
  "conditionId": 2,
  "remarks": "Verified at branch office"
}
```

### Asset Transfers

```http
POST /api/assets/{id}/transfer
GET /api/assets/{id}/transfers
```

Request:

```json
{
  "toBranchId": 2,
  "toDepartment": "Credit",
  "toLocation": "Branch Office",
  "toCustodian": "John Doe",
  "transferDate": "2026-07-05",
  "transferredById": 1,
  "remarks": "Moved to branch"
}
```

The backend updates the asset's current branch, department, location, and custodian while keeping transfer history.

### Asset Maintenance

```http
POST /api/assets/{id}/maintenance
GET /api/assets/{id}/maintenance
```

Request:

```json
{
  "maintenanceDate": "2026-07-05",
  "maintenanceType": "Repair",
  "vendorId": 1,
  "cost": 75000,
  "description": "Screen replacement",
  "nextMaintenanceDate": "2027-01-05"
}
```

### Asset Attachments

```http
POST /api/assets/{id}/attachments
Content-Type: multipart/form-data
```

Form fields:

- `file`: required.
- `fileType`: optional. One of `INVOICE`, `RECEIPT`, `PURCHASE_AGREEMENT`, `PHOTO`, `WARRANTY_DOCUMENT`, `INSURANCE_DOCUMENT`, `OTHER`.
- `uploadedById`: optional.

```http
GET /api/assets/{id}/attachments
```

### Asset Reports

Asset register:

```http
GET /api/assets/reports/register?asOfDate=2026-06-30&categoryId=1&departmentName=FINANCE&status=ACTIVE&condition=Good&assignedTo=Jane%20Doe
```

Supported filters:

- `asOfDate`: optional. Defaults to today. Used for depreciation and net book value.
- `categoryId`: optional. Filters by `asset_categories.id`.
- `departmentName`: optional. Filters the asset's current `department`.
- `status`: optional. Matches operational status or accounting status.
- `condition`: optional. Matches the asset condition name.
- `assignedTo`: optional. Matches the asset's current `assignedTo` value.

Response data:

```json
{
  "reportName": "Fixed Asset Register",
  "asOfDate": "2026-06-30",
  "currency": "RWF",
  "categories": [
    {
      "categoryId": 1,
      "categoryName": "Motor Vehicles",
      "assetCount": 1,
      "assets": [
        {
          "assetId": 1,
          "assetName": "Toyota Vehicle",
          "assetCode": "RDF 449 E",
          "assetNumber": "AST-000001",
          "serialNumber": "SN12345",
          "registrationNumber": "RDF 449 E",
          "location": "Hqs CEO",
          "departmentName": "FINANCE",
          "assignedEmployeeName": "Jane Doe",
          "condition": "Good",
          "purchaseDate": "2026-05-05",
          "capitalizationDate": "2026-05-05",
          "replacementDate": null,
          "operationalStatus": "IN_SERVICE",
          "accountingStatus": "ACTIVE",
          "depreciationRate": 25.00,
          "originalCost": 12000000,
          "revaluationAmount": 0,
          "revaluedCost": 12000000,
          "currentPeriodDepreciation": 250000,
          "accumulatedDepreciation": 250000,
          "impairmentAmount": 0,
          "disposalAmount": 0,
          "netBookValue": 11750000
        }
      ],
      "subtotal": {
        "originalCost": 12000000,
        "revaluationAmount": 0,
        "revaluedCost": 12000000,
        "currentPeriodDepreciation": 250000,
        "accumulatedDepreciation": 250000,
        "impairmentAmount": 0,
        "disposalAmount": 0,
        "netBookValue": 11750000
      }
    }
  ],
  "grandTotal": {
    "originalCost": 12000000,
    "revaluationAmount": 0,
    "revaluedCost": 12000000,
    "currentPeriodDepreciation": 250000,
    "accumulatedDepreciation": 250000,
    "impairmentAmount": 0,
    "disposalAmount": 0,
    "netBookValue": 11750000
  }
}
```

Current implementation notes:

- `originalCost` comes from `assets.acquisition_value`.
- The Asset Register includes only active fixed assets. Assets with `Disposed` or `Written Off` status are excluded from the register, category subtotals, grand totals, depreciation totals, and asset counts.
- Active register statuses include assets such as `In Service`, `Under Maintenance`, and `Out of Service`.
- `assetCode` and `registrationNumber` use `asset_tag` when present, otherwise `asset_number`.
- Assignment fields come from the current `assets.department`, `assets.assigned_to`, and `assets.location` columns.
- `currentPeriodDepreciation` includes only posted depreciation history within the month containing `asOfDate`.
- `accumulatedDepreciation` includes only posted depreciation history up to `asOfDate`; pending or future schedules are not included.
- An asset created today has zero depreciation until depreciation is posted through the month-end depreciation process.
- `revaluationAmount` is `0` until an asset revaluation table is added.
- `impairmentAmount` is `0` until an asset impairment table is added.
- `netBookValue` is not stored; it is calculated from original cost plus revaluation, less posted accumulated depreciation and impairment.
- Replaced assets are not forced to zero. Disposal and write-off remove the asset from this active register, but the asset record remains available for audit.

Capitalized assets:

```http
GET /api/assets/reports/capitalized
```

Depreciation schedule:

```http
GET /api/assets/reports/depreciation-schedule?fromDate=2026-01-01&toDate=2026-12-31
```

Disposed assets:

```http
GET /api/assets/reports/disposed
```

The disposed assets report is the permanent history for assets that have left the company. It returns disposal rows with `assetCode`, `assetName`, `disposalDate`, `disposalType`, `originalCost`, posted `accumulatedDepreciation`, `netBookValue`, `saleProceeds`, `gainAmount`, `lossAmount`, `gainLoss`, and `journalEntryId`.

## Expense Management

Expense Management records operational expenses, vendors, categories, approval workflow,
supporting files, and recurring expense generation.

### Vendors

```http
GET /api/vendors?status=ACTIVE&companyName=MTN&phoneNumber=078
Authorization: Bearer <token>
```

```http
GET /api/vendors/{id}
Authorization: Bearer <token>
```

```http
POST /api/vendors
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "companyName": "MTN Rwanda",
  "firstName": "Jane",
  "lastName": "Doe",
  "phoneNumber": "0780000000",
  "email": "vendor@example.com",
  "country": "Rwanda",
  "taxIdentificationNumber": "TIN123",
  "address": "Kigali",
  "city": "Gasabo",
  "province": "Kigali",
  "paymentTerms": "Net 30",
  "notes": "Telecom services"
}
```

Notes:

- `vendorNumber` is generated automatically as `VND-000001`.
- `phoneNumber` is required.

```http
PUT /api/vendors/{id}
DELETE /api/vendors/{id}
```

`DELETE` is a soft delete and marks the vendor `INACTIVE`.

Vendor files:

```http
POST /api/vendors/{id}/files
Content-Type: multipart/form-data
```

Form fields:

- `file`: required.
- `uploadedById`: optional.

```http
GET /api/vendors/{id}/files
```

### Expense Categories

```http
GET /api/expense-categories?active=true
POST /api/expense-categories
PUT /api/expense-categories/{id}
DELETE /api/expense-categories/{id}
```

Create request:

```json
{
  "name": "Fuel",
  "description": "Vehicle and generator fuel",
  "expenseType": "OPERATING",
  "expenseAccountId": 45
}
```

Notes:

- `expenseType` is optional and defaults to `OPERATING`.
- `expenseType` values: `OPERATING`, `NON_OPERATING`.
- `expenseAccountId` is optional when creating the category, but required before paid expenses can post to accounting.
- `expenseAccountId` must reference a Chart of Accounts record in the `Expenses` account group.
- Example mappings: Rent -> `5220 Rent Expense`, Utilities -> `5221 Utilities Expense`, Fuel -> `5222 Fuel & Transport Expense`, Office Supplies -> `5223 Office Supplies Expense`.
- Non-operating categories should map to `5610 Non-operating Expenses`.
- The backend rejects mapping an operating category to a non-operating expense account, or a non-operating category to an operating expense account.

Delete behavior:

- If unused, the category is deleted.
- If already used by expenses, it is soft deleted by setting `active=false`.

### Expenses

```http
GET /api/expenses
```

Supported filters:

- `branchId`
- `fromDate`
- `toDate`
- `vendorId`
- `categoryId`
- `status`
- `loanId`
- `cashAccountId`

```http
GET /api/expenses/{id}
```

```http
POST /api/expenses
Content-Type: application/json
```

Request:

```json
{
  "expenseDate": "2026-07-04",
  "categoryId": 1,
  "amount": 150000,
  "vendorId": 1,
  "description": "Office internet subscription",
  "cashAccountId": 10,
  "taxAmount": 0,
  "loanId": null,
  "branchId": 1,
  "recurring": true,
  "recurringFrequency": "MONTHLY",
  "nextRunDate": "2026-08-04",
  "createdById": 1
}
```

Notes:

- `expenseNumber` is generated automatically as `EXP-000001`.
- `amount` must be greater than zero.
- `categoryId`, `cashAccountId`, and `branchId` are required.
- `cashAccountId` references `chart_of_accounts.id`.
- The selected category provides the debit expense account through `expenseAccountId`.
- `loanId` and `vendorId` are optional.
- New expenses start as `DRAFT`.

```http
PUT /api/expenses/{id}
DELETE /api/expenses/{id}
```

Update and delete are allowed only while the expense is `DRAFT`.

### Expense Workflow

```http
POST /api/expenses/{id}/submit
POST /api/expenses/{id}/approve
POST /api/expenses/{id}/mark-paid
POST /api/expenses/{id}/complete
```

Reject:

```http
POST /api/expenses/{id}/reject
Content-Type: application/json
```

```json
{
  "reason": "Missing receipt"
}
```

Workflow:

```text
DRAFT -> SUBMITTED -> APPROVED -> PAID -> COMPLETED
SUBMITTED -> REJECTED
```

Accounting posting:

- `POST /api/expenses/{id}/mark-paid` posts the accounting journal exactly once.
- Journal reference format: `EXPENSE-{expenseId}`.
- Debit: category's mapped expense account.
- Credit: expense `cashAccountId`.
- The response includes `accountingJournalId` after posting.

Example paid expense journal:

| Account | Debit | Credit |
| ------- | ----: | -----: |
| Rent Expense | 500000.00 |  |
| Cash |  | 500000.00 |

Existing database migration for expense accounting fields:

```sql
ALTER TABLE expense_categories
    ADD COLUMN expense_account_id BIGINT NULL,
    ADD COLUMN expense_type VARCHAR(30) NOT NULL DEFAULT 'OPERATING',
    ADD CONSTRAINT fk_expense_categories_expense_account
        FOREIGN KEY (expense_account_id)
        REFERENCES chart_of_accounts(id);

ALTER TABLE expenses
    ADD COLUMN accounting_journal_id BIGINT NULL,
    ADD CONSTRAINT fk_expenses_accounting_journal
        FOREIGN KEY (accounting_journal_id)
        REFERENCES journal_entries(id);
```

### Expense Files

```http
POST /api/expenses/{id}/files
Content-Type: multipart/form-data
```

Form fields:

- `file`: required.
- `uploadedById`: optional.

```http
GET /api/expenses/{id}/files
```

### Expense Summary

```http
GET /api/expenses/summary
```

Response data:

```json
{
  "totalExpenses": 150,
  "totalAmount": 24500000,
  "totalTaxes": 2100000,
  "pendingApprovals": 8,
  "approvedExpenses": 122,
  "paidExpenses": 118,
  "rejectedExpenses": 3
}
```

### Recurring Expenses

Recurring expenses are generated by a scheduled backend task that runs daily at midnight.
When an expense has `recurring=true` and `nextRunDate <= today`, the backend creates a new
draft expense and advances the template's `nextRunDate`.

Supported frequencies:

- `DAILY`
- `WEEKLY`
- `MONTHLY`
- `QUARTERLY`
- `YEARLY`

## Accounting Module

The Accounting module starts with Manual Journals. Financial reports such as General Ledger,
Trial Balance, Profit / Loss, Balance Sheet, and Cash Flow should be calculated from
`journal_entries` and `journal_entry_lines`.

### Manual Journals

Manual journals record double-entry accounting adjustments.

```http
POST /api/accounting/manual-journals
Content-Type: application/json
```

Request:

```json
{
  "journalDate": "2026-07-05",
  "reference": "MJ-OPENING-001",
  "description": "Opening adjustment",
  "createdById": 1,
  "lines": [
    {
      "accountId": 10,
      "debitAmount": 500000,
      "creditAmount": 0,
      "description": "Debit cash account"
    },
    {
      "accountId": 25,
      "debitAmount": 0,
      "creditAmount": 500000,
      "description": "Credit equity account"
    }
  ]
}
```

Rules:

- `journalDate` is required.
- At least two lines are required.
- Each line requires `accountId`.
- Each line must have either a debit amount or a credit amount.
- A line cannot have both debit and credit amounts.
- Debit and credit amounts cannot be negative.
- Total debit must equal total credit.
- Journal total must be greater than zero.
- `accountId` references `chart_of_accounts.id`.
- `createdById` is optional and references `users.id`.

Response data:

```json
{
  "id": 1,
  "journalDate": "2026-07-05",
  "reference": "MJ-OPENING-001",
  "description": "Opening adjustment",
  "createdById": 1,
  "createdByName": "Admin",
  "totalDebit": 500000,
  "totalCredit": 500000,
  "createdAt": "2026-07-05T18:05:44",
  "lines": [
    {
      "id": 1,
      "accountId": 10,
      "accountCode": "1000",
      "accountName": "Cash",
      "debitAmount": 500000,
      "creditAmount": 0,
      "description": "Debit cash account"
    }
  ]
}
```

List manual journals:

```http
GET /api/accounting/manual-journals
```

Filters:

- `fromDate`
- `toDate`
- `reference`
- `page`
- `size`

Example:

```http
GET /api/accounting/manual-journals?fromDate=2026-07-01&toDate=2026-07-31&page=0&size=10
```

Get one manual journal:

```http
GET /api/accounting/manual-journals/{id}
```

### Journal Entries

Journal Entries are the primary endpoint names for creating and viewing accounting entries.
They use the same double-entry validation rules as Manual Journals.

Create a journal entry:

```http
POST /api/accounting/journal-entries
Content-Type: application/json
```

Request body is the same as `POST /api/accounting/manual-journals`.

List journal entries:

```http
GET /api/accounting/journal-entries
```

Filters:

- `fromDate`
- `toDate`
- `reference`
- `page`
- `size`

Get one journal entry:

```http
GET /api/accounting/journal-entries/{id}
```

### General Journal

General Journal shows all journal entry lines as a transaction register. This is the screen
for browsing, searching, sorting, and paginating accounting transactions.

```http
GET /api/accounting/reports/general-journal
```

Filters:

- `fromDate`: optional.
- `toDate`: optional.
- `accountId`: optional.
- `reference`: optional.
- `sortBy`: optional. Supported values: `journalDate`, `reference`, `accountCode`, `accountName`, `debitAmount`, `creditAmount`.
- `sortDirection`: optional. `asc` or `desc`.
- `page`: optional.
- `size`: optional.

Response line:

```json
{
  "journalEntryId": 1,
  "journalEntryLineId": 1,
  "journalDate": "2026-07-05",
  "reference": "MJ-001",
  "description": "Opening cash balance",
  "accountId": 10,
  "accountCode": "1010",
  "accountName": "Cash",
  "accountGroup": "Assets",
  "accountTypeId": 1,
  "accountType": "Cash and Bank",
  "debitAmount": 1000000,
  "creditAmount": 0
}
```

### Profit / Loss Report

Calculates revenue, expenses, and net profit/loss from journal entry lines.

```http
GET /api/accounting/reports/profit-loss?fromDate=2026-07-01&toDate=2026-07-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.

Rules:

- Revenue accounts are accounts where `chart_of_accounts.account_group_id` belongs to the `Revenue` group.
- Expense accounts are accounts where `chart_of_accounts.account_group_id` belongs to the `Expenses` group.
- Revenue amount is calculated as `creditAmount - debitAmount`.
- Expense amount is calculated as `debitAmount - creditAmount`.
- Net profit/loss is calculated as `totalRevenue - totalExpenses`.
- Only journal lines within the selected date range are included.

Response data:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "totalRevenue": 1200000,
  "totalExpenses": 450000,
  "netProfitLoss": 750000,
  "sections": [
    {
      "section": "Revenue",
      "total": 1200000,
      "accountTypes": [
        {
          "accountType": "Revenue from Loan",
          "total": 1200000,
          "accounts": [
            {
              "accountId": 15,
              "accountCode": "4010",
              "accountName": "Interest on Loans",
              "amount": 1200000
            }
          ]
        }
      ]
    },
    {
      "section": "Expenses",
      "total": 450000,
      "accountTypes": []
    }
  ]
}
```

### Trial Balance Report

Shows debit and credit totals for each account in the selected period and confirms whether
the accounting entries are balanced.

```http
GET /api/accounting/reports/trial-balance?fromDate=2026-07-01&toDate=2026-07-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.

Rules:

- Debit total is the sum of `journal_entry_lines.debit_amount`.
- Credit total is the sum of `journal_entry_lines.credit_amount`.
- Report difference is `totalDebit - totalCredit`.
- `balanced=true` when the report difference is zero.
- Account balance is debit-normal for `Assets` and `Expenses`.
- Account balance is credit-normal for `Liabilities`, `Equity`, and `Revenue`.

Response data:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "totalDebit": 5000000,
  "totalCredit": 5000000,
  "difference": 0,
  "balanced": true,
  "accounts": [
    {
      "accountId": 10,
      "accountCode": "1010",
      "accountName": "Cash",
      "accountGroup": "Assets",
      "accountType": "Cash and Bank",
      "debitTotal": 1000000,
      "creditTotal": 250000,
      "balance": 750000
    }
  ]
}
```

### General Ledger Report

Shows detailed journal activity per account, including opening balance, running balance,
period totals, and closing balance.

```http
GET /api/accounting/reports/general-ledger?fromDate=2026-07-01&toDate=2026-07-31
```

General Ledger account summary:

```http
GET /api/accounting/reports/general-ledger/accounts?fromDate=2026-07-01&toDate=2026-07-31
```

Optional filters:

- `accountGroup`
- `accountTypeId`

Open one account and view its transactions:

```http
GET /api/accounting/reports/general-ledger/accounts/{accountId}?fromDate=2026-07-01&toDate=2026-07-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.
- `accountId`: optional. Filters one chart of account.
- `accountGroup`: optional. Example: `Assets`, `Liabilities`, `Equity`, `Revenue`, `Expenses`.
- `accountTypeId`: optional. Filters one account type.

Rules:

- Opening balance is calculated from journal lines before `fromDate`.
- Period entries are journal lines between `fromDate` and `toDate`.
- Running balance starts from opening balance.
- General Ledger balances are signed balances calculated as `debitAmount - creditAmount`.
- Debit-nature accounts such as `Assets` and `Expenses` usually show positive balances.
- Credit-nature accounts such as `Liabilities`, `Equity`, and `Revenue` usually show negative balances.
- The frontend should display negative ledger balances using parentheses when desired.

Response data:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "accountId": null,
  "accountGroup": null,
  "accountTypeId": null,
  "totalDebit": 1000000,
  "totalCredit": 250000,
  "accounts": [
    {
      "accountId": 10,
      "accountCode": "1010",
      "accountName": "Cash",
      "accountGroup": "Assets",
      "accountTypeId": 1,
      "accountType": "Cash and Bank",
      "openingBalance": 0,
      "totalDebit": 1000000,
      "totalCredit": 250000,
      "closingBalance": 750000,
      "entries": [
        {
          "journalEntryId": 1,
          "journalEntryLineId": 1,
          "journalDate": "2026-07-05",
          "reference": "MJ-001",
          "description": "Opening cash balance",
          "debitAmount": 1000000,
          "creditAmount": 0,
          "runningBalance": 1000000
        }
      ]
    }
  ]
}
```

### Balance Sheet Report

Shows assets, liabilities, and equity as of a selected date. The report also includes
current period earnings from revenue and expense accounts so the balance sheet reflects
unclosed profit/loss.

```http
GET /api/accounting/reports/balance-sheet?asOfDate=2026-07-31
```

Parameters:

- `asOfDate`: required.

Rules:

- Includes journal lines with `journalDate <= asOfDate`.
- Assets are calculated as `debitAmount - creditAmount`.
- Liabilities and Equity are calculated as `creditAmount - debitAmount`.
- Current period earnings are calculated as total revenue minus total expenses up to `asOfDate`.
- Total liabilities and equity is `totalLiabilities + totalEquity`.
- Balance check is `totalAssets - totalLiabilitiesAndEquity`.

Response data:

```json
{
  "asOfDate": "2026-07-31",
  "totalAssets": 10000000,
  "totalLiabilities": 3500000,
  "totalEquity": 6500000,
  "currentPeriodEarnings": 750000,
  "totalLiabilitiesAndEquity": 10000000,
  "difference": 0,
  "balanced": true,
  "sections": [
    {
      "section": "Assets",
      "total": 10000000,
      "accountTypes": [
        {
          "accountType": "Cash and Bank",
          "total": 2500000,
          "accounts": [
            {
              "accountId": 10,
              "accountCode": "1010",
              "accountName": "Cash",
              "amount": 2500000
            }
          ]
        }
      ]
    }
  ]
}
```

### Cash Flow Report

Shows cash receipts, payments, net cash flow, previous cash balance, and closing cash
balance for the selected period.

```http
GET /api/accounting/reports/cash-flow?fromDate=2026-07-01&toDate=2026-07-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.

Rules:

- Uses non-cash chart of account lines to avoid double-counting cash/bank lines.
- Accounts are grouped by `cashFlowType`.
- Accounts with cash flow type `Non Applicable` are excluded.
- Receipt/payment amount is calculated as `creditAmount - debitAmount`.
- Positive amounts are receipts.
- Negative amounts are payments.
- Previous balance is the debit-normal balance of `Cash and Bank` accounts before `fromDate`.
- Closing balance is `previousBalance + netCashFlow`.

Response data:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "totalReceipts": 1200000,
  "totalPayments": 3000000,
  "netCashFlow": -1800000,
  "previousBalance": 500000,
  "closingBalance": -1300000,
  "sections": [
    {
      "cashFlowType": "Operating activities",
      "receipts": 1200000,
      "payments": 3000000,
      "netCashFlow": -1800000,
      "lines": [
        {
          "accountId": 15,
          "accountCode": "4010",
          "accountName": "Interest on Loans",
          "amount": 1200000
        }
      ]
    }
  ]
}
```

### Cash Flow Monthly Report

Shows the cash flow report split by calendar month. Each month carries forward the previous
month's closing balance.

```http
GET /api/accounting/reports/cash-flow-monthly?fromDate=2026-01-01&toDate=2026-12-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.

Rules:

- Uses the same cash flow rules as the accumulated cash flow report.
- Groups cash flow lines by `year`, `month`, `cashFlowType`, and account.
- Each monthly period includes previous balance, monthly net cash flow, and closing balance.
- Months with no activity are still returned with zero receipts/payments so the frontend can render a continuous monthly report.

Response data:

```json
{
  "fromDate": "2026-01-01",
  "toDate": "2026-12-31",
  "totalReceipts": 12000000,
  "totalPayments": 8500000,
  "netCashFlow": 3500000,
  "periods": [
    {
      "year": 2026,
      "month": 1,
      "periodStart": "2026-01-01",
      "periodEnd": "2026-01-31",
      "totalReceipts": 1000000,
      "totalPayments": 500000,
      "netCashFlow": 500000,
      "previousBalance": 0,
      "closingBalance": 500000,
      "sections": [
        {
          "cashFlowType": "Operating activities",
          "receipts": 1000000,
          "payments": 500000,
          "netCashFlow": 500000,
          "lines": [
            {
              "accountId": 15,
              "accountCode": "4010",
              "accountName": "Interest on Loans",
              "amount": 1000000
            }
          ]
        }
      ]
    }
  ]
}
```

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

### Account Types

Account types are lookup records used when creating Chart of Accounts. They are seeded by
the backend and can be filtered by account group.

```http
GET /api/account-types
GET /api/account-types?groupId=1
GET /api/account-types/{id}
Authorization: Bearer <token>
```

Response item:

```json
{
  "id": 1,
  "name": "Cash and Bank",
  "description": null,
  "groupId": 1,
  "groupName": "Assets",
  "createdAt": "2026-07-14T14:58:00"
}
```

### Cash Flow Types

Cash flow types are used by Chart of Accounts and cash flow reporting.

```http
GET /api/cash-flow-types
GET /api/cash-flow-types/{id}
POST /api/cash-flow-types
PUT /api/cash-flow-types/{id}
DELETE /api/cash-flow-types/{id}
Authorization: Bearer <token>
```

Create/update request:

```json
{
  "name": "Operating activities",
  "description": "Cash flows from operating activities"
}
```

Response item:

```json
{
  "id": 1,
  "name": "Operating activities",
  "description": "Cash flows from operating activities",
  "createdAt": "2026-07-14T15:35:00",
  "updatedAt": "2026-07-14T15:35:00"
}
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

## Bank Accounts

Bank accounts connect real bank/cash accounts to Chart of Accounts records. The selected
`chartAccountId` is the accounting account used when money is received or paid from that
bank account.

```http
GET /api/bank-accounts?active=true
GET /api/bank-accounts/default
GET /api/bank-accounts/{id}
POST /api/bank-accounts
PUT /api/bank-accounts/{id}
DELETE /api/bank-accounts/{id}
```

Create/update request:

```json
{
  "bankName": "Bank of Kigali",
  "accountName": "Main Operating Account",
  "accountNumber": "1234567890",
  "chartAccountId": 10,
  "openingBalance": 5000000,
  "openingBalanceDate": "2026-07-14",
  "defaultAccount": true,
  "active": true
}
```

Response data:

```json
{
  "id": 1,
  "bankName": "Bank of Kigali",
  "accountName": "Main Operating Account",
  "accountNumber": "1234567890",
  "chartAccountId": 10,
  "chartAccountCode": "1010",
  "chartAccountName": "Cash",
  "openingBalance": 5000000,
  "openingBalanceDate": "2026-07-14",
  "defaultAccount": true,
  "active": true,
  "createdAt": "2026-07-14T11:55:00",
  "updatedAt": "2026-07-14T11:55:00"
}
```

Rules:

- `bankName`, `accountName`, `accountNumber`, and `chartAccountId` are required.
- `accountNumber` must be unique.
- `chartAccountId` must reference an existing `chart_of_accounts.id`.
- `openingBalance` defaults to `0`.
- If `openingBalance` is greater than `0`, `openingBalanceDate` is required.
- Only one bank account can be default. When a new default is saved, the old default is cleared.
- `DELETE /api/bank-accounts/{id}` is a soft delete and sets `active=false`.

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

The `loanOfficerId` field in loan requests refers to a Loan Officer ID from `/api/loan-officers`.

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
`POST /api/loans` always saves the loan as `DRAFT`. The form's **Submit for Approval**
button should first save or update the draft, then call `POST /api/loans/{id}/submit`.
Draft validation is relaxed so incomplete application details can be saved, but negative
or malformed numeric values are rejected.
`maturityDate` is not a create-time input in the current workflow. The backend calculates
the final maturity date when the loan is disbursed, using the real `disbursementDate`,
loan term, repayment frequency, and generated repayment schedule.
Loan accounting mappings such as `1010 Cash`, `1210 Gross Loans - Principal`, and income
receivable accounts remain system configuration for a later accounting phase.

### Loan CRUD

```http
GET /api/loans?page=0&size=10
GET /api/loans/{id}
GET /api/loans/{id}/terms
PUT /api/loans/{id}
DELETE /api/loans/{id}
Authorization: Bearer <token>
```

`DELETE /api/loans/{id}` is a hard delete for application records only. It is allowed only
when the loan status is `DRAFT`, `RETURNED`, or `REJECTED`, and the loan has no
disbursement or repayment records. The backend removes dependent application data such as
draft schedules, guarantors, collateral records, loan files, collection notes, approval
history, and penalty snapshots before deleting the loan. Loan file folder parent-child
links are cleared before folder deletion so nested folders do not block the delete.
Disbursed, active, completed, defaulted, written off, pending approval, and approved loans
must be cancelled or handled through workflow actions instead of hard deletion.

Final repayment schedules are only available after loan disbursement. Schedule endpoints
return an empty list for `DRAFT`, `PENDING_APPROVAL`, `RETURNED`, `APPROVED`, and `REJECTED`
loans because the final schedule is generated from the actual disbursement date.

`GET /api/loans/{id}` includes borrower summary fields for the loan details header:

```json
{
  "borrowerClientNumber": "CL-0001",
  "borrowerDateOfBirth": "1990-01-15",
  "borrowerAge": 36,
  "borrowerBusinessName": "Ndayisaba Traders",
  "borrowerWorkingStatus": "SELF_EMPLOYED",
  "borrowerOccupation": "Retail Trader",
  "borrowerMonthlyIncome": 750000,
  "borrowerAddress": "KN 1 Ave",
  "borrowerCity": "Kigali",
  "borrowerProvinceState": "Kigali",
  "borrowerCountry": "Rwanda",
  "borrowerLocation": "KN 1 Ave, Kigali, Rwanda"
}
```

Frontend note: `borrowerAge` can legitimately be `0`, so render it with a nullish check
such as `borrowerAge ?? "-"`, not `borrowerAge || "-"`.

### Loan Terms

Returns the data needed for the Loan Terms tab on the loan details screen.

```http
GET /api/loans/{id}/terms
Authorization: Bearer <token>
```

Response data:

```json
{
  "loanId": 1,
  "loanNumber": "1000002",
  "loanStatus": "ACTIVE",
  "loanStatusLabel": "Active",
  "loanApplicationId": "1000002",
  "loanProductId": 1,
  "loanProductName": "Business Loan",
  "loanReminders": "None",
  "disbursedBy": "Cash",
  "principalAmount": 2000000,
  "currency": "RWF",
  "loanReleaseDate": "2026-07-07",
  "loanInterestMethod": "REDUCING_BALANCE_EQUAL_INSTALLMENTS",
  "loanInterestMethodLabel": "Reducing Balance - Equal Installments",
  "loanInterestRate": 12.00,
  "loanInterest": "12%/Month(Nominal APR: 144%)",
  "loanTermMonths": 12,
  "loanDuration": "1 Year",
  "repaymentCycle": "MONTHLY",
  "repaymentCycleLabel": "Monthly",
  "numberOfRepayments": 12,
  "decimalPlaces": "Round Off to 2 Decimal Places",
  "interestStartDate": "2026-07-07",
  "description": "None",
  "sourceOfPrincipalAmount": "Cash",
  "openedAt": "2026-07-07T17:13:00",
  "loanStatusHistory": []
}
```

### Submit Loan For Review

Use this endpoint when a loan was previously saved as draft and the user later clicks Submit.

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

Only loans in `DRAFT` or `RETURNED` status can be submitted. Legacy `PENDING` loans are
also accepted for compatibility. The backend runs full submission validation, changes the
loan to `PENDING_APPROVAL`, records `submittedBy` and `submittedAt`, and writes a
`SUBMITTED` approval-history entry. No journal entry is created and no money is released.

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

Approval records the approved amount and reviewer decision. It does not create the final
repayment schedule and does not set the final `maturityDate`. The final schedule and
`maturityDate` are calculated during disbursement from the actual release date.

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

Only loans in `PENDING_APPROVAL` status can be rejected. Legacy `UNDER_REVIEW` loans are
also accepted for compatibility.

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

Only loans in `PENDING_APPROVAL` status can be returned. The backend changes the loan to
`RETURNED`, records `returnedBy`, `returnedAt`, and `returnReason`, and keeps the same
loan record available for correction and resubmission.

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
  "sourceAccountId": 10,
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
- `sourceAccountId` references `chart_of_accounts.id` for the cash/bank account used to release funds.
- If `sourceAccountId` is omitted, the backend uses the default Cash account code `1010`.
- On success the loan status changes to `DISBURSED`.
- On success the backend calculates `firstRepaymentDate` if it was not already set.
- On success the backend regenerates the repayment schedule from the real `disbursementDate`.
- On success the backend sets the loan `maturityDate` from the last generated installment due date.
- On success the backend creates an accounting journal entry:
  - Debit `1210 Gross Loans - Principal`
  - Credit the selected source cash/bank account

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
  "receivedAccountId": 10,
  "referenceNumber": "MOB-123456",
  "receivedById": 1,
  "notes": "July installment"
}
```

Notes:

- `loanId` is required. The loan must have status `DISBURSED` or `ACTIVE`.
- `amountPaid` is required and must be greater than 0.
- `scheduleId` is optional. When provided, it must belong to the specified loan.
- The backend automatically allocates `amountPaid` to fees, penalties, interest, and principal based on the repayment schedule.
- Payments greater than the outstanding schedule balance are rejected until overpayment handling is implemented.
- `paymentDate` defaults to today if omitted.
- `paymentMethod` defaults to `cash` if omitted.
- `receivedAccountId` references `chart_of_accounts.id` for the cash/bank account receiving the repayment.
- If `receivedAccountId` is omitted, the backend uses the default Cash account code `1010`.
- `receiptNumber` is auto-generated by the system.
- The repayment is immediately applied to the linked schedule installment.
- On success the backend creates an accounting journal entry:
  - Debit the selected received cash/bank account for the total allocated payment.
  - Credit `1210 Gross Loans - Principal` for principal paid.
  - Credit `4010 Interest on Loans` for interest paid.
  - Credit `4020 Fee and Commission on Loans` for fees paid.
  - Credit `4030 Penalty on Loans` for penalties paid.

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
    "feesPaid": 0,
    "penaltyPaid": 0,
    "paymentMethod": "mobile_money",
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
| `oldestUnpaidDueDate` | Oldest overdue installment due date |
| `missedInstallments` | Number of installments past due date |
| `overduePrincipal` | Unpaid principal on overdue installments |
| `overdueInterest` | Unpaid interest on overdue installments |
| `overdueFees` | Unpaid fees on overdue installments |
| `overduePenalties` | Unpaid penalties on overdue installments |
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
        "oldestUnpaidDueDate": "2026-08-01",
        "missedInstallments": 2,
        "overduePrincipal": 300000.00,
        "overdueInterest": 70000.00,
        "overdueFees": 0.00,
        "overduePenalties": 3333.34,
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
      "oldestUnpaidDueDate": "2026-08-01",
      "missedInstallments": 2,
      "overduePrincipal": 300000.00,
      "overdueInterest": 70000.00,
      "overdueFees": 0.00,
      "overduePenalties": 3333.34,
      "totalArrearsAmount": 373333.34,
      "daysInArrears": 15,
      "totalOutstandingBalance": 1813333.33
    }
  ]
}
```

## Loan Dues — Additional Endpoints

### Get Past Maturity Date Loans

Returns disbursed or active loans whose maturity date has passed and that still have an
outstanding balance or unpaid repayment schedules. For this endpoint, `daysOverdue` is
calculated from the loan `maturityDate`, and unpaid schedules are treated as overdue after
loan maturity. Future `nextDueDate` values are not shown for past-maturity loans.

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

## Collection Sheets

Collection sheets are read-only reports used by loan officers to identify loans and
installments that need collection follow-up. These endpoints do not record repayments.

All responses are wrapped in the standard API envelope:

```json
{
  "success": true,
  "message": "...",
  "data": {
    "rows": [],
    "totals": {}
  }
}
```

### Daily Collection Sheet

Returns unpaid installments due within the selected collection period.

```http
GET /api/collection-sheets/daily?branchId=1&fromDate=2026-07-04&toDate=2026-07-04
Authorization: Bearer <token>
```

Query parameters:

- `branchId`: required. Branch to generate the report for.
- `loanProductId`: optional. Filters by loan product.
- `loanOfficerId`: optional. Filters by assigned loan officer.
- `fromDate`: required. Start date in `yyyy-MM-dd` format.
- `toDate`: required. End date in `yyyy-MM-dd` format.

Rows:

```json
{
  "borrowerId": 1,
  "borrowerName": "Jane Doe",
  "loanId": 10,
  "loanNumber": "LN-000010",
  "scheduleId": 25,
  "dueDate": "2026-07-04",
  "installmentNumber": 3,
  "principalDue": 50000.00,
  "interestDue": 5000.00,
  "feesDue": 0.00,
  "penaltyDue": 0.00,
  "totalDue": 55000.00,
  "phone": "0780000000",
  "loanOfficer": "Loan Officer Name",
  "branch": "Main Branch"
}
```

Totals:

```json
{
  "totalLoans": 3,
  "totalInstallments": 4,
  "totalPrincipalDue": 200000.00,
  "totalInterestDue": 20000.00,
  "totalPenalties": 0.00,
  "totalAmountDue": 220000.00
}
```

### Missed Repayment Sheet

Returns unpaid installments with due dates before the selected missed-until date.

```http
GET /api/collection-sheets/missed?branchId=1&missedUntilDate=2026-07-04
Authorization: Bearer <token>
```

Query parameters:

- `branchId`: required.
- `loanProductId`: optional.
- `loanOfficerId`: optional.
- `missedUntilDate`: required. Cutoff date in `yyyy-MM-dd` format.

Rows:

```json
{
  "borrowerName": "Jane Doe",
  "loanNumber": "LN-000010",
  "installmentNumber": 2,
  "dueDate": "2026-06-04",
  "daysLate": 30,
  "principalDue": 50000.00,
  "interestDue": 5000.00,
  "penaltyDue": 1000.00,
  "totalDue": 56000.00,
  "phone": "0780000000"
}
```

Totals:

```json
{
  "totalOverdueLoans": 2,
  "totalOverdueInstallments": 3,
  "totalPrincipal": 150000.00,
  "totalInterest": 15000.00,
  "totalPenalty": 3000.00,
  "grandTotal": 168000.00
}
```

### Past Maturity Date Loans

Returns active loans whose maturity date has passed and that still have unpaid schedules.
Each loan appears once.

```http
GET /api/collection-sheets/maturity?branchId=1&maturityDate=2026-07-04
Authorization: Bearer <token>
```

Query parameters:

- `branchId`: required.
- `loanProductId`: optional.
- `loanOfficerId`: optional.
- `maturityDate`: required. Maturity cutoff date in `yyyy-MM-dd` format.

Rows:

```json
{
  "borrowerName": "Jane Doe",
  "loanNumber": "LN-000010",
  "releasedDate": "2026-01-04",
  "maturityDate": "2026-06-04",
  "outstandingPrincipal": 100000.00,
  "outstandingInterest": 10000.00,
  "outstandingPenalty": 2000.00,
  "totalOutstanding": 112000.00,
  "phone": "0780000000",
  "loanOfficer": "Loan Officer Name"
}
```

Totals:

```json
{
  "totalLoans": 2,
  "totalOutstandingPrincipal": 200000.00,
  "totalOutstandingInterest": 20000.00,
  "totalOutstandingPenalty": 4000.00,
  "grandTotalOutstanding": 224000.00
}
```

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

The same endpoint also accepts `multipart/form-data` when saving an image or documents with the collateral.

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
- For multipart create, send regular fields as form fields. Send up to 5 collateral images as `collateralImages`, repeated `collateralImage`, `collateralPhotos`, repeated `collateralPhoto`, `images`, repeated `image`, `photos`, or repeated `photo`.
- For multipart create, send supporting documents as `documents`, `documentFiles`, or `files`. Send optional display names as `documentNames`, or one shared/display name as `documentName`. No document type is required or stored for collateral documents.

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
    "collateralImagePath": "/uploads/collaterals/1/images/example.jpg",
    "assetDetails": {
      "registrationNumber": "RAB123A",
      "engineNumber": "ENG23456",
      "chassisNumber": "CH98765",
      "model": "Toyota Corolla",
      "year": 2023,
      "colour": "White",
      "mileage": 35000
    },
    "images": [],
    "documents": [],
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

The same endpoint also accepts `multipart/form-data` to replace the collateral image or add documents during update.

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
- Multipart update accepts the same file fields as create.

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

- `file`: required. The file to upload.
- `documentName`: optional. Display name for the document. If omitted, the backend uses the uploaded file name.
- No document type is required or stored for collateral documents.

### Upload Collateral Image

```http
POST /api/collaterals/{id}/images
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

- `file`: required. Image file to upload.

Rules:

- A collateral can have a maximum of 5 images.

### Get Collateral Images

```http
GET /api/collaterals/{id}/images
Authorization: Bearer <token>
```

### Delete Collateral Image

```http
DELETE /api/collaterals/images/{imageId}
Authorization: Bearer <token>
```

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

## Loan Files

Loan files provide a backend-managed folder tree and uploaded file repository for each loan. The backend creates the root folder `Loan Files` automatically when the tree is first requested.

Endpoints:

- `GET /api/loans/{loanId}/files/tree` — load folder tree.
- `POST /api/loans/{loanId}/folders` — create folder with `parentFolderId`, `name`, `description`, `createdBy`.
- `PATCH /api/loans/{loanId}/folders/{folderId}` — rename/update folder. Root cannot be renamed.
- `DELETE /api/loans/{loanId}/folders/{folderId}?deletedBy=1` — delete empty non-root folder.
- `POST /api/loans/{loanId}/folders/{folderId}/files` — multipart upload using `files` or `files[]`, plus optional `description`, `documentType`, `uploadedBy`.
- `GET /api/loans/{loanId}/files/{fileId}/download` — download file after loan ownership verification.
- `PATCH /api/loans/{loanId}/files/{fileId}` — update `displayName`, `description`, `documentType`, `updatedBy`.
- `PATCH /api/loans/{loanId}/files/{fileId}/move` — move file with `destinationFolderId`, `movedBy`.
- `DELETE /api/loans/{loanId}/files/{fileId}?deletedBy=1` — soft-delete file.
- `GET /api/loans/{loanId}/files/audit-logs` — list audit logs. Optional filters: `folderId`, `fileId`, `action`.

Allowed upload extensions: `pdf`, `doc`, `docx`, `xls`, `xlsx`, `png`, `jpg`, `jpeg`.

## Asset Management

Asset Management registers, tracks, depreciates, transfers, verifies, maintains, disposes, and reports on organizational assets.

The module supports:

- Capitalized assets, which affect financial statements and depreciation/disposal reporting.
- Non-capitalized assets, which are tracking-only.

Implementation notes:

- `vendorId` references the shared Expense Management `vendors` table.
- `offsetAccountId` and disposal proceeds accounts reference `chart_of_accounts.id`.
- Capitalized asset acquisition posts an accounting journal on create.
- Non-capitalized assets are tracking-only and do not post acquisition journals.

### Asset Lookups

```http
GET /api/assets/lookups/depreciation-methods?active=true
GET /api/assets/lookups/statuses?active=true
GET /api/assets/lookups/conditions?active=true
GET /api/assets/lookups/acquisition-types?active=true
```

Seeded defaults include:

- Depreciation methods: `Straight Line`, `No Depreciation`
- Statuses: `In Service`, `Under Maintenance`, `Out of Service`, `Disposed`, `Written Off`
- Conditions: `Excellent`, `Good`, `Fair`, `Poor`, `Damaged`
- Acquisition types: `Purchased`, `Opening Balance`

### Asset Categories

```http
GET /api/asset-categories?active=true
POST /api/asset-categories
PUT /api/asset-categories/{id}
DELETE /api/asset-categories/{id}
```

Create/update request:

```json
{
  "name": "Computers",
  "description": "Computer equipment and laptops",
  "assetAccountId": 20,
  "accumulatedDepreciationAccountId": 21,
  "depreciationMethodId": 1,
  "usefulLifeMonths": 36,
  "defaultSalvagePercentage": 0,
  "active": true
}
```

Asset categories replace the old asset type/subtype structure. The category determines the asset account, accumulated depreciation account, default depreciation method, and default useful life.

System-filled accounting defaults:

- `depreciationExpenseAccountId` is automatically set to `5130 - Depreciation and Amortization Expenses`.
- Asset disposal gains and losses are posted with separate accounts: `4520 - Gain on Asset Disposal` and `5150 - Loss on Asset Disposal`.
- The frontend should not show those two fields on the category form.

No-depreciation behavior:

- If `depreciationMethodId` points to `No Depreciation`, the backend clears `accumulatedDepreciationAccountId`.
- It also clears `usefulLifeMonths` and sets `defaultSalvagePercentage` to `0`.
- For depreciable categories, `accumulatedDepreciationAccountId` and `usefulLifeMonths` are required.

### Assets

```http
GET /api/assets
```

Supported filters:

- `branchId`
- `assetCategoryId`
- `assetStatusId`
- `capitalized`

```http
GET /api/assets/{id}
POST /api/assets
PUT /api/assets/{id}
DELETE /api/assets/{id}
```

Create request:

```json
{
  "assetName": "Dell Latitude 5440",
  "assetCategoryId": 1,
  "branchId": 1,
  "vendorId": 1,
  "brand": "Dell",
  "model": "Latitude 5440",
  "capitalized": true,
  "acquisitionTypeId": 1,
  "acquisitionDate": "2026-07-05",
  "acquisitionValue": 1200000,
  "openingAccumulatedDepreciation": 0,
  "offsetAccountId": 10,
  "depreciationMethodId": 1,
  "inServiceDate": "2026-07-05",
  "usefulLifeMonths": 36,
  "salvageValue": 100000,
  "assetStatusId": 1,
  "assetConditionId": 1,
  "department": "Operations",
  "location": "Head Office",
  "custodian": "Jane Doe",
  "serialNumber": "SN12345",
  "assetTag": "IT-0001",
  "description": "Operations team laptop",
  "assignedTo": "Jane Doe",
  "createdById": 1
}
```

For opening balance assets, use:

```json
{
  "acquisitionTypeId": 2,
  "acquisitionDate": "2026-01-01",
  "acquisitionValue": 900000
}
```

Opening balance assets do not require `offsetAccountId`.

Opening balance assets credit Branch Equity automatically.

Lookup IDs:

- `assetCategoryId` references `asset_categories.id`.
- `acquisitionTypeId` references `acquisition_types.id`.
- `depreciationMethodId` references `depreciation_methods.id`. If omitted, the category default is used.
- `assetStatusId` references `asset_statuses.id`. If omitted, `In Service` is used.
- `assetConditionId` references `asset_conditions.id`.

Validation:

- Purchased assets require `offsetAccountId`.
- Opening balance assets do not require `offsetAccountId`.
- Straight-line depreciation requires `inServiceDate` and useful life.
- `openingAccumulatedDepreciation` must be between zero and `acquisitionValue`.
- `salvageValue` must be between zero and `acquisitionValue`.

Acquisition accounting:

- Purchased, capitalized asset:
  - Debit the asset category's `assetAccountId`.
  - Credit the asset's `offsetAccountId`.
  - Reference format: `ASSET-ACQUISITION-{assetId}`.
- Opening balance, capitalized asset:
  - Debit the asset category's `assetAccountId`.
  - Credit `3010 Branch Equity`.
  - Reference format: `ASSET-ACQUISITION-{assetId}`.
- The created asset response includes `acquisitionJournalEntryId` when a journal is posted.

Depreciation schedule generation:

- When a depreciable capitalized asset is created, the backend generates `asset_depreciation_schedules` rows automatically.
- Schedule rows are generated with month-end `depreciationDate` values and `status = PENDING`.
- Pending schedules do not create journals, do not create depreciation history, and do not reduce net book value.
- Net book value changes only after a depreciation schedule is posted into accounting and appears in `asset_depreciation_history`.

Existing database migration notes:

- Create `depreciation_methods`, `asset_statuses`, `asset_conditions`, `acquisition_types`, and `asset_categories`.
- Add these columns to `assets`: `asset_category_id`, `acquisition_type_id`, `depreciation_method_id`, `asset_status_id`, `asset_condition_id`, `offset_account_id`, `acquisition_journal_entry_id`, `opening_accumulated_depreciation`.
- The new V1 API no longer uses `asset_type_id`, `asset_subtype_id`, `acquisition_type`, `depreciation_method`, `asset_status`, or `asset_condition` on the `assets` table.
- Seed lookup rows are also created automatically by the backend on startup.

### Asset Disposal

```http
POST /api/assets/{id}/dispose/preview
POST /api/assets/{id}/dispose
```

Request:

```json
{
  "disposalTypeId": 1,
  "disposalDate": "2026-12-31",
  "saleAmount": 600000,
  "bankAccountId": 1,
  "buyerName": "Buyer Name",
  "referenceNumber": "SALE-001",
  "reason": "Sold after replacement",
  "notes": "Sold after replacement"
}
```

The backend calculates:

```text
gainOrLoss = saleAmount - bookValueAtDisposal
```

`POST /api/assets/{id}/dispose/preview` returns calculated original cost, posted accumulated depreciation, net book value, gain/loss, and journal lines without saving anything.

`POST /api/assets/{id}/dispose` posts the disposal journal and stores `journalEntryId` on the disposal record.

Disposal journal rules:

- Debit the selected bank account's mapped chart account for `saleAmount`, when sale amount is greater than zero.
- Debit accumulated depreciation account from the asset category for posted accumulated depreciation.
- Debit `5150 - Loss on Asset Disposal` when `bookValueAtDisposal > saleAmount`.
- Credit the asset category's fixed asset account for the original asset cost.
- Credit `4520 - Gain on Asset Disposal` when `saleAmount > bookValueAtDisposal`.

The asset status becomes `DISPOSED`, and future pending depreciation schedules after the disposal date are marked `SKIPPED`.

### Asset Verification

```http
POST /api/assets/{id}/verify
GET /api/assets/{id}/verifications
```

Request:

```json
{
  "verificationDate": "2026-07-05",
  "verifiedById": 1,
  "conditionId": 2,
  "remarks": "Verified at branch office"
}
```

### Asset Transfers

```http
POST /api/assets/{id}/transfer
GET /api/assets/{id}/transfers
```

Request:

```json
{
  "toBranchId": 2,
  "toDepartment": "Credit",
  "toLocation": "Branch Office",
  "toCustodian": "John Doe",
  "transferDate": "2026-07-05",
  "transferredById": 1,
  "remarks": "Moved to branch"
}
```

The backend updates the asset's current branch, department, location, and custodian while keeping transfer history.

### Asset Maintenance

```http
POST /api/assets/{id}/maintenance
GET /api/assets/{id}/maintenance
```

Request:

```json
{
  "maintenanceDate": "2026-07-05",
  "maintenanceType": "Repair",
  "vendorId": 1,
  "cost": 75000,
  "description": "Screen replacement",
  "nextMaintenanceDate": "2027-01-05"
}
```

### Asset Attachments

```http
POST /api/assets/{id}/attachments
Content-Type: multipart/form-data
```

Form fields:

- `file`: required.
- `fileType`: optional. One of `INVOICE`, `RECEIPT`, `PURCHASE_AGREEMENT`, `PHOTO`, `WARRANTY_DOCUMENT`, `INSURANCE_DOCUMENT`, `OTHER`.
- `uploadedById`: optional.

```http
GET /api/assets/{id}/attachments
```

### Asset Reports

Asset register:

```http
GET /api/assets/reports/register?asOfDate=2026-06-30&categoryId=1&departmentName=FINANCE&status=ACTIVE&condition=Good&assignedTo=Jane%20Doe
```

Supported filters:

- `asOfDate`: optional. Defaults to today. Used for depreciation and net book value.
- `categoryId`: optional. Filters by `asset_categories.id`.
- `departmentName`: optional. Filters the asset's current `department`.
- `status`: optional. Matches operational status or accounting status.
- `condition`: optional. Matches the asset condition name.
- `assignedTo`: optional. Matches the asset's current `assignedTo` value.

Response data:

```json
{
  "reportName": "Fixed Asset Register",
  "asOfDate": "2026-06-30",
  "currency": "RWF",
  "categories": [
    {
      "categoryId": 1,
      "categoryName": "Motor Vehicles",
      "assetCount": 1,
      "assets": [
        {
          "assetId": 1,
          "assetName": "Toyota Vehicle",
          "assetCode": "RDF 449 E",
          "assetNumber": "AST-000001",
          "serialNumber": "SN12345",
          "registrationNumber": "RDF 449 E",
          "location": "Hqs CEO",
          "departmentName": "FINANCE",
          "assignedEmployeeName": "Jane Doe",
          "condition": "Good",
          "purchaseDate": "2026-05-05",
          "capitalizationDate": "2026-05-05",
          "replacementDate": null,
          "operationalStatus": "IN_SERVICE",
          "accountingStatus": "ACTIVE",
          "depreciationRate": 25.00,
          "originalCost": 12000000,
          "revaluationAmount": 0,
          "revaluedCost": 12000000,
          "currentPeriodDepreciation": 250000,
          "accumulatedDepreciation": 250000,
          "impairmentAmount": 0,
          "disposalAmount": 0,
          "netBookValue": 11750000
        }
      ],
      "subtotal": {
        "originalCost": 12000000,
        "revaluationAmount": 0,
        "revaluedCost": 12000000,
        "currentPeriodDepreciation": 250000,
        "accumulatedDepreciation": 250000,
        "impairmentAmount": 0,
        "disposalAmount": 0,
        "netBookValue": 11750000
      }
    }
  ],
  "grandTotal": {
    "originalCost": 12000000,
    "revaluationAmount": 0,
    "revaluedCost": 12000000,
    "currentPeriodDepreciation": 250000,
    "accumulatedDepreciation": 250000,
    "impairmentAmount": 0,
    "disposalAmount": 0,
    "netBookValue": 11750000
  }
}
```

Current implementation notes:

- `originalCost` comes from `assets.acquisition_value`.
- The Asset Register includes only active fixed assets. Assets with `Disposed` or `Written Off` status are excluded from the register, category subtotals, grand totals, depreciation totals, and asset counts.
- Active register statuses include assets such as `In Service`, `Under Maintenance`, and `Out of Service`.
- `assetCode` and `registrationNumber` use `asset_tag` when present, otherwise `asset_number`.
- Assignment fields come from the current `assets.department`, `assets.assigned_to`, and `assets.location` columns.
- `currentPeriodDepreciation` includes only posted depreciation history within the month containing `asOfDate`.
- `accumulatedDepreciation` includes only posted depreciation history up to `asOfDate`; pending or future schedules are not included.
- An asset created today has zero depreciation until depreciation is posted through the month-end depreciation process.
- `revaluationAmount` is `0` until an asset revaluation table is added.
- `impairmentAmount` is `0` until an asset impairment table is added.
- `netBookValue` is not stored; it is calculated from original cost plus revaluation, less posted accumulated depreciation and impairment.
- Replaced assets are not forced to zero. Disposal and write-off remove the asset from this active register, but the asset record remains available for audit.

Capitalized assets:

```http
GET /api/assets/reports/capitalized
```

Depreciation schedule:

```http
GET /api/assets/reports/depreciation-schedule?fromDate=2026-01-01&toDate=2026-12-31
```

Disposed assets:

```http
GET /api/assets/reports/disposed
```

The disposed assets report is the permanent history for assets that have left the company. It returns disposal rows with `assetCode`, `assetName`, `disposalDate`, `disposalType`, `originalCost`, posted `accumulatedDepreciation`, `netBookValue`, `saleProceeds`, `gainAmount`, `lossAmount`, `gainLoss`, and `journalEntryId`.

## Expense Management

Expense Management records operational expenses, vendors, categories, approval workflow,
supporting files, and recurring expense generation.

### Vendors

```http
GET /api/vendors?status=ACTIVE&companyName=MTN&phoneNumber=078
Authorization: Bearer <token>
```

```http
GET /api/vendors/{id}
Authorization: Bearer <token>
```

```http
POST /api/vendors
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "companyName": "MTN Rwanda",
  "firstName": "Jane",
  "lastName": "Doe",
  "phoneNumber": "0780000000",
  "email": "vendor@example.com",
  "country": "Rwanda",
  "taxIdentificationNumber": "TIN123",
  "address": "Kigali",
  "city": "Gasabo",
  "province": "Kigali",
  "paymentTerms": "Net 30",
  "notes": "Telecom services"
}
```

Notes:

- `vendorNumber` is generated automatically as `VND-000001`.
- `phoneNumber` is required.

```http
PUT /api/vendors/{id}
DELETE /api/vendors/{id}
```

`DELETE` is a soft delete and marks the vendor `INACTIVE`.

Vendor files:

```http
POST /api/vendors/{id}/files
Content-Type: multipart/form-data
```

Form fields:

- `file`: required.
- `uploadedById`: optional.

```http
GET /api/vendors/{id}/files
```

### Expense Categories

```http
GET /api/expense-categories?active=true
POST /api/expense-categories
PUT /api/expense-categories/{id}
DELETE /api/expense-categories/{id}
```

Create request:

```json
{
  "name": "Fuel",
  "description": "Vehicle and generator fuel",
  "expenseType": "OPERATING",
  "expenseAccountId": 45
}
```

Notes:

- `expenseType` is optional and defaults to `OPERATING`.
- `expenseType` values: `OPERATING`, `NON_OPERATING`.
- `expenseAccountId` is optional when creating the category, but required before paid expenses can post to accounting.
- `expenseAccountId` must reference a Chart of Accounts record in the `Expenses` account group.
- Example mappings: Rent -> `5220 Rent Expense`, Utilities -> `5221 Utilities Expense`, Fuel -> `5222 Fuel & Transport Expense`, Office Supplies -> `5223 Office Supplies Expense`.
- Non-operating categories should map to `5610 Non-operating Expenses`.
- The backend rejects mapping an operating category to a non-operating expense account, or a non-operating category to an operating expense account.

Delete behavior:

- If unused, the category is deleted.
- If already used by expenses, it is soft deleted by setting `active=false`.

### Expenses

```http
GET /api/expenses
```

Supported filters:

- `branchId`
- `fromDate`
- `toDate`
- `vendorId`
- `categoryId`
- `status`
- `loanId`
- `cashAccountId`

```http
GET /api/expenses/{id}
```

```http
POST /api/expenses
Content-Type: application/json
```

Request:

```json
{
  "expenseDate": "2026-07-04",
  "categoryId": 1,
  "amount": 150000,
  "vendorId": 1,
  "description": "Office internet subscription",
  "cashAccountId": 10,
  "taxAmount": 0,
  "loanId": null,
  "branchId": 1,
  "recurring": true,
  "recurringFrequency": "MONTHLY",
  "nextRunDate": "2026-08-04",
  "createdById": 1
}
```

Notes:

- `expenseNumber` is generated automatically as `EXP-000001`.
- `amount` must be greater than zero.
- `categoryId`, `cashAccountId`, and `branchId` are required.
- `cashAccountId` references `chart_of_accounts.id`.
- The selected category provides the debit expense account through `expenseAccountId`.
- `loanId` and `vendorId` are optional.
- New expenses start as `DRAFT`.

```http
PUT /api/expenses/{id}
DELETE /api/expenses/{id}
```

Update and delete are allowed only while the expense is `DRAFT`.

### Expense Workflow

```http
POST /api/expenses/{id}/submit
POST /api/expenses/{id}/approve
POST /api/expenses/{id}/mark-paid
POST /api/expenses/{id}/complete
```

Reject:

```http
POST /api/expenses/{id}/reject
Content-Type: application/json
```

```json
{
  "reason": "Missing receipt"
}
```

Workflow:

```text
DRAFT -> SUBMITTED -> APPROVED -> PAID -> COMPLETED
SUBMITTED -> REJECTED
```

Accounting posting:

- `POST /api/expenses/{id}/mark-paid` posts the accounting journal exactly once.
- Journal reference format: `EXPENSE-{expenseId}`.
- Debit: category's mapped expense account.
- Credit: expense `cashAccountId`.
- The response includes `accountingJournalId` after posting.

Example paid expense journal:

| Account | Debit | Credit |
| ------- | ----: | -----: |
| Rent Expense | 500000.00 |  |
| Cash |  | 500000.00 |

Existing database migration for expense accounting fields:

```sql
ALTER TABLE expense_categories
    ADD COLUMN expense_account_id BIGINT NULL,
    ADD COLUMN expense_type VARCHAR(30) NOT NULL DEFAULT 'OPERATING',
    ADD CONSTRAINT fk_expense_categories_expense_account
        FOREIGN KEY (expense_account_id)
        REFERENCES chart_of_accounts(id);

ALTER TABLE expenses
    ADD COLUMN accounting_journal_id BIGINT NULL,
    ADD CONSTRAINT fk_expenses_accounting_journal
        FOREIGN KEY (accounting_journal_id)
        REFERENCES journal_entries(id);
```

### Expense Files

```http
POST /api/expenses/{id}/files
Content-Type: multipart/form-data
```

Form fields:

- `file`: required.
- `uploadedById`: optional.

```http
GET /api/expenses/{id}/files
```

### Expense Summary

```http
GET /api/expenses/summary
```

Response data:

```json
{
  "totalExpenses": 150,
  "totalAmount": 24500000,
  "totalTaxes": 2100000,
  "pendingApprovals": 8,
  "approvedExpenses": 122,
  "paidExpenses": 118,
  "rejectedExpenses": 3
}
```

### Recurring Expenses

Recurring expenses are generated by a scheduled backend task that runs daily at midnight.
When an expense has `recurring=true` and `nextRunDate <= today`, the backend creates a new
draft expense and advances the template's `nextRunDate`.

Supported frequencies:

- `DAILY`
- `WEEKLY`
- `MONTHLY`
- `QUARTERLY`
- `YEARLY`

## Accounting Module

The Accounting module starts with Manual Journals. Financial reports such as General Ledger,
Trial Balance, Profit / Loss, Balance Sheet, and Cash Flow should be calculated from
`journal_entries` and `journal_entry_lines`.

### Manual Journals

Manual journals record double-entry accounting adjustments.

```http
POST /api/accounting/manual-journals
Content-Type: application/json
```

Request:

```json
{
  "journalDate": "2026-07-05",
  "reference": "MJ-OPENING-001",
  "description": "Opening adjustment",
  "createdById": 1,
  "lines": [
    {
      "accountId": 10,
      "debitAmount": 500000,
      "creditAmount": 0,
      "description": "Debit cash account"
    },
    {
      "accountId": 25,
      "debitAmount": 0,
      "creditAmount": 500000,
      "description": "Credit equity account"
    }
  ]
}
```

Rules:

- `journalDate` is required.
- At least two lines are required.
- Each line requires `accountId`.
- Each line must have either a debit amount or a credit amount.
- A line cannot have both debit and credit amounts.
- Debit and credit amounts cannot be negative.
- Total debit must equal total credit.
- Journal total must be greater than zero.
- `accountId` references `chart_of_accounts.id`.
- `createdById` is optional and references `users.id`.

Response data:

```json
{
  "id": 1,
  "journalDate": "2026-07-05",
  "reference": "MJ-OPENING-001",
  "description": "Opening adjustment",
  "createdById": 1,
  "createdByName": "Admin",
  "totalDebit": 500000,
  "totalCredit": 500000,
  "createdAt": "2026-07-05T18:05:44",
  "lines": [
    {
      "id": 1,
      "accountId": 10,
      "accountCode": "1000",
      "accountName": "Cash",
      "debitAmount": 500000,
      "creditAmount": 0,
      "description": "Debit cash account"
    }
  ]
}
```

List manual journals:

```http
GET /api/accounting/manual-journals
```

Filters:

- `fromDate`
- `toDate`
- `reference`
- `page`
- `size`

Example:

```http
GET /api/accounting/manual-journals?fromDate=2026-07-01&toDate=2026-07-31&page=0&size=10
```

Get one manual journal:

```http
GET /api/accounting/manual-journals/{id}
```

### Journal Entries

Journal Entries are the primary endpoint names for creating and viewing accounting entries.
They use the same double-entry validation rules as Manual Journals.

Create a journal entry:

```http
POST /api/accounting/journal-entries
Content-Type: application/json
```

Request body is the same as `POST /api/accounting/manual-journals`.

List journal entries:

```http
GET /api/accounting/journal-entries
```

Filters:

- `fromDate`
- `toDate`
- `reference`
- `page`
- `size`

Get one journal entry:

```http
GET /api/accounting/journal-entries/{id}
```

### General Journal

General Journal shows all journal entry lines as a transaction register. This is the screen
for browsing, searching, sorting, and paginating accounting transactions.

```http
GET /api/accounting/reports/general-journal
```

Filters:

- `fromDate`: optional.
- `toDate`: optional.
- `accountId`: optional.
- `reference`: optional.
- `sortBy`: optional. Supported values: `journalDate`, `reference`, `accountCode`, `accountName`, `debitAmount`, `creditAmount`.
- `sortDirection`: optional. `asc` or `desc`.
- `page`: optional.
- `size`: optional.

Response line:

```json
{
  "journalEntryId": 1,
  "journalEntryLineId": 1,
  "journalDate": "2026-07-05",
  "reference": "MJ-001",
  "description": "Opening cash balance",
  "accountId": 10,
  "accountCode": "1010",
  "accountName": "Cash",
  "accountGroup": "Assets",
  "accountTypeId": 1,
  "accountType": "Cash and Bank",
  "debitAmount": 1000000,
  "creditAmount": 0
}
```

### Profit / Loss Report

Calculates revenue, expenses, and net profit/loss from journal entry lines.

```http
GET /api/accounting/reports/profit-loss?fromDate=2026-07-01&toDate=2026-07-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.

Rules:

- Revenue accounts are accounts where `chart_of_accounts.account_group_id` belongs to the `Revenue` group.
- Expense accounts are accounts where `chart_of_accounts.account_group_id` belongs to the `Expenses` group.
- Revenue amount is calculated as `creditAmount - debitAmount`.
- Expense amount is calculated as `debitAmount - creditAmount`.
- Net profit/loss is calculated as `totalRevenue - totalExpenses`.
- Only journal lines within the selected date range are included.

Response data:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "totalRevenue": 1200000,
  "totalExpenses": 450000,
  "netProfitLoss": 750000,
  "sections": [
    {
      "section": "Revenue",
      "total": 1200000,
      "accountTypes": [
        {
          "accountType": "Revenue from Loan",
          "total": 1200000,
          "accounts": [
            {
              "accountId": 15,
              "accountCode": "4010",
              "accountName": "Interest on Loans",
              "amount": 1200000
            }
          ]
        }
      ]
    },
    {
      "section": "Expenses",
      "total": 450000,
      "accountTypes": []
    }
  ]
}
```

### Trial Balance Report

Shows debit and credit totals for each account in the selected period and confirms whether
the accounting entries are balanced.

```http
GET /api/accounting/reports/trial-balance?fromDate=2026-07-01&toDate=2026-07-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.

Rules:

- Debit total is the sum of `journal_entry_lines.debit_amount`.
- Credit total is the sum of `journal_entry_lines.credit_amount`.
- Report difference is `totalDebit - totalCredit`.
- `balanced=true` when the report difference is zero.
- Account balance is debit-normal for `Assets` and `Expenses`.
- Account balance is credit-normal for `Liabilities`, `Equity`, and `Revenue`.

Response data:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "totalDebit": 5000000,
  "totalCredit": 5000000,
  "difference": 0,
  "balanced": true,
  "accounts": [
    {
      "accountId": 10,
      "accountCode": "1010",
      "accountName": "Cash",
      "accountGroup": "Assets",
      "accountType": "Cash and Bank",
      "debitTotal": 1000000,
      "creditTotal": 250000,
      "balance": 750000
    }
  ]
}
```

### General Ledger Report

Shows detailed journal activity per account, including opening balance, running balance,
period totals, and closing balance.

```http
GET /api/accounting/reports/general-ledger?fromDate=2026-07-01&toDate=2026-07-31
```

General Ledger account summary:

```http
GET /api/accounting/reports/general-ledger/accounts?fromDate=2026-07-01&toDate=2026-07-31
```

Optional filters:

- `accountGroup`
- `accountTypeId`

Open one account and view its transactions:

```http
GET /api/accounting/reports/general-ledger/accounts/{accountId}?fromDate=2026-07-01&toDate=2026-07-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.
- `accountId`: optional. Filters one chart of account.
- `accountGroup`: optional. Example: `Assets`, `Liabilities`, `Equity`, `Revenue`, `Expenses`.
- `accountTypeId`: optional. Filters one account type.

Rules:

- Opening balance is calculated from journal lines before `fromDate`.
- Period entries are journal lines between `fromDate` and `toDate`.
- Running balance starts from opening balance.
- General Ledger balances are signed balances calculated as `debitAmount - creditAmount`.
- Debit-nature accounts such as `Assets` and `Expenses` usually show positive balances.
- Credit-nature accounts such as `Liabilities`, `Equity`, and `Revenue` usually show negative balances.
- The frontend should display negative ledger balances using parentheses when desired.

Response data:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "accountId": null,
  "accountGroup": null,
  "accountTypeId": null,
  "totalDebit": 1000000,
  "totalCredit": 250000,
  "accounts": [
    {
      "accountId": 10,
      "accountCode": "1010",
      "accountName": "Cash",
      "accountGroup": "Assets",
      "accountTypeId": 1,
      "accountType": "Cash and Bank",
      "openingBalance": 0,
      "totalDebit": 1000000,
      "totalCredit": 250000,
      "closingBalance": 750000,
      "entries": [
        {
          "journalEntryId": 1,
          "journalEntryLineId": 1,
          "journalDate": "2026-07-05",
          "reference": "MJ-001",
          "description": "Opening cash balance",
          "debitAmount": 1000000,
          "creditAmount": 0,
          "runningBalance": 1000000
        }
      ]
    }
  ]
}
```

### Balance Sheet Report

Shows assets, liabilities, and equity as of a selected date. The report also includes
current period earnings from revenue and expense accounts so the balance sheet reflects
unclosed profit/loss.

```http
GET /api/accounting/reports/balance-sheet?asOfDate=2026-07-31
```

Parameters:

- `asOfDate`: required.

Rules:

- Includes journal lines with `journalDate <= asOfDate`.
- Assets are calculated as `debitAmount - creditAmount`.
- Liabilities and Equity are calculated as `creditAmount - debitAmount`.
- Current period earnings are calculated as total revenue minus total expenses up to `asOfDate`.
- Total liabilities and equity is `totalLiabilities + totalEquity`.
- Balance check is `totalAssets - totalLiabilitiesAndEquity`.

Response data:

```json
{
  "asOfDate": "2026-07-31",
  "totalAssets": 10000000,
  "totalLiabilities": 3500000,
  "totalEquity": 6500000,
  "currentPeriodEarnings": 750000,
  "totalLiabilitiesAndEquity": 10000000,
  "difference": 0,
  "balanced": true,
  "sections": [
    {
      "section": "Assets",
      "total": 10000000,
      "accountTypes": [
        {
          "accountType": "Cash and Bank",
          "total": 2500000,
          "accounts": [
            {
              "accountId": 10,
              "accountCode": "1010",
              "accountName": "Cash",
              "amount": 2500000
            }
          ]
        }
      ]
    }
  ]
}
```

### Cash Flow Report

Shows cash receipts, payments, net cash flow, previous cash balance, and closing cash
balance for the selected period.

```http
GET /api/accounting/reports/cash-flow?fromDate=2026-07-01&toDate=2026-07-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.

Rules:

- Uses non-cash chart of account lines to avoid double-counting cash/bank lines.
- Accounts are grouped by `cashFlowType`.
- Accounts with cash flow type `Non Applicable` are excluded.
- Receipt/payment amount is calculated as `creditAmount - debitAmount`.
- Positive amounts are receipts.
- Negative amounts are payments.
- Previous balance is the debit-normal balance of `Cash and Bank` accounts before `fromDate`.
- Closing balance is `previousBalance + netCashFlow`.

Response data:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "totalReceipts": 1200000,
  "totalPayments": 3000000,
  "netCashFlow": -1800000,
  "previousBalance": 500000,
  "closingBalance": -1300000,
  "sections": [
    {
      "cashFlowType": "Operating activities",
      "receipts": 1200000,
      "payments": 3000000,
      "netCashFlow": -1800000,
      "lines": [
        {
          "accountId": 15,
          "accountCode": "4010",
          "accountName": "Interest on Loans",
          "amount": 1200000
        }
      ]
    }
  ]
}
```

### Cash Flow Monthly Report

Shows the cash flow report split by calendar month. Each month carries forward the previous
month's closing balance.

```http
GET /api/accounting/reports/cash-flow-monthly?fromDate=2026-01-01&toDate=2026-12-31
```

Parameters:

- `fromDate`: required.
- `toDate`: required.

Rules:

- Uses the same cash flow rules as the accumulated cash flow report.
- Groups cash flow lines by `year`, `month`, `cashFlowType`, and account.
- Each monthly period includes previous balance, monthly net cash flow, and closing balance.
- Months with no activity are still returned with zero receipts/payments so the frontend can render a continuous monthly report.

Response data:

```json
{
  "fromDate": "2026-01-01",
  "toDate": "2026-12-31",
  "totalReceipts": 12000000,
  "totalPayments": 8500000,
  "netCashFlow": 3500000,
  "periods": [
    {
      "year": 2026,
      "month": 1,
      "periodStart": "2026-01-01",
      "periodEnd": "2026-01-31",
      "totalReceipts": 1000000,
      "totalPayments": 500000,
      "netCashFlow": 500000,
      "previousBalance": 0,
      "closingBalance": 500000,
      "sections": [
        {
          "cashFlowType": "Operating activities",
          "receipts": 1000000,
          "payments": 500000,
          "netCashFlow": 500000,
          "lines": [
            {
              "accountId": 15,
              "accountCode": "4010",
              "accountName": "Interest on Loans",
              "amount": 1000000
            }
          ]
        }
      ]
    }
  ]
}
```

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
