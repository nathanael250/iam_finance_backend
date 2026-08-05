# Loan Products

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Loan Products |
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

The product CRUD behavior, fields, defaults, validation rules, service ownership, and API endpoints are implemented directly in the backend source code. Product penalty settings are implemented in the loan penalty module. Product versioning, branch-specific products, eligibility rules, and soft deletion are future features only.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/loan_products/**`
- `src/main/java/org/example/iam_charity_backend/loans/service/LoanServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/penalty/**`
- `api-doc.md`
- `permissions-matrix.md`
- `permissions_rbac.sql`

## 1. Overview

Loan Products define reusable lending policies used by loan applications.

A loan product stores the product name, product code, loan amount limits, term limits, interest method, default repayment frequency, active status, and audit metadata. Product-level penalty settings also exist in the penalty module and provide default penalty behavior for loans under that product unless a loan has its own override.

Business objective:

Loan products keep lending rules consistent. Instead of manually deciding product policy for every loan, staff select a configured product and the backend validates the loan against the product limits.

How it fits into the finance system:

Loan applications reference a loan product through `loans.loan_product_id`. When the loan is submitted, the product must be active and the requested amount and term must be inside the product limits.

Status:

Implemented.

------------------------------------------------------

## 2. Business Concepts

Loan Product:

A reusable lending template such as a small business loan, salary loan, agricultural loan, or emergency loan.

Product Code:

A short unique identifier for the product, such as `SBL001`.

Product Name:

The human-readable product name, such as `Small Business Loan`.

Amount Limits:

The minimum and maximum principal amount allowed for loans using the product.

Term Limits:

The minimum and maximum loan duration allowed for loans using the product.

Term Unit:

The unit used to describe the product term. Implemented enum values are:

- `DAYS`
- `WEEKS`
- `MONTHS`
- `YEARS`

Nominal Interest Rate:

The product's default interest rate. In this backend it is stored as a percentage value and must be greater than zero.

Interest Calculation Method:

The calculation policy used by the loan calculator and repayment schedule logic. Implemented enum values are:

- `FLAT_RATE`
- `REDUCING_BALANCE_EQUAL_INSTALLMENTS`
- `REDUCING_BALANCE_EQUAL_PRINCIPAL`
- `INTEREST_ONLY`
- `COMPOUND_INTEREST_ACCRUED`
- `COMPOUND_INTEREST_EQUAL_INSTALLMENTS`

Repayment Frequency:

The default repayment cycle for loans under the product. Implemented enum values are:

- `DAILY`
- `WEEKLY`
- `BI_WEEKLY`
- `MONTHLY`
- `QUARTERLY`
- `LUMP_SUM`

Active Product:

A product whose `isActive` value is true. Submission validation rejects inactive loan products.

Product Penalty Settings:

Default penalty rules attached to a loan product. These rules are maintained by the loan penalty settings services.

Loan-Level Override:

A penalty configuration that overrides the product default for one specific loan.

Product Snapshot:

The business idea that approved loans should keep stable penalty behavior even when the product configuration later changes. The penalty service supports product rules and loan-level settings; AI should distinguish product defaults from loan overrides.

------------------------------------------------------

## 3. Database Mapping

AI usage rule:

The AI assistant must not query the database directly. It should reason through business services, API endpoints, and trusted response DTOs.

Primary table:

- `loan_products`

Related tables:

- `loans`
- `loan_product_penalty_settings`
- `loan_penalty_settings`
- `users`

Key relationships:

- Loans reference loan products through `loans.loan_product_id`.
- Product penalty rules reference loan products through `loan_product_penalty_settings.loan_product_id`.
- Loan product audit fields reference users through `created_by` and `updated_by`.

Important constraints:

- `loan_products.name` is unique.
- `loan_products.code` is unique.
- Required product fields are non-null in the entity/table mapping.

Backend Business Service:

| Responsibility | Backend Service | Operation |
| -------------- | --------------- | --------- |
| Create loan product | `LoanProductService` | `createLoanProduct(request)` |
| List loan products | `LoanProductService` | `getAllLoanProducts(page, size)` |
| Get loan product | `LoanProductService` | `getLoanProductById(id)` |
| Update loan product | `LoanProductService` | `updateLoanProduct(id, request)` |
| Delete loan product | `LoanProductService` | `deleteLoanProduct(id)` |
| Validate product during loan workflow | `LoanServiceImpl` | `validateSubmissionReady(loan)` |
| Validate product amount and term rules | `LoanServiceImpl` | `validateDraftLoanProductRules(product, amount, term)` |
| Read product penalty settings | `LoanPenaltySettingsService` | Product penalty settings operations |
| Apply loan-level penalty override | `LoanPenaltySettingsService` | Loan penalty override operations |

Trusted Data Providers:

| AI Need | Backend Endpoint | Trusted Response |
| ------- | ---------------- | ---------------- |
| List products | `GET /api/loan-products?page=0&size=10` | `PageResponse<LoanProductResponse>` |
| Get product details | `GET /api/loan-products/{id}` | `LoanProductResponse` |
| Create product | `POST /api/loan-products` | `LoanProductResponse` |
| Update product | `PUT /api/loan-products/{id}` | `LoanProductResponse` |
| Delete product | `DELETE /api/loan-products/{id}` | `ApiResponse<Void>` |
| Get product penalty settings | `GET /api/loan-products/{id}/penalty-settings` | `PenaltySettingsResponse` |
| Get product penalty rules | `GET /api/loan-products/{id}/penalty-rules` | Product penalty rule response |

AI Knowledge Relationship Map:

```text
LoanProduct
  |
  | selected by
  v
Loan Application
  |
  | validated during
  v
Loan Submission
  |
  | can inherit
  v
Product Penalty Settings
  |
  | can be overridden by
  v
Loan-Level Penalty Override
```

Business meaning of relationships:

- A product defines policy.
- A loan application uses that policy.
- Submission validates the selected policy.
- Penalty settings provide product-level defaults.
- Loan-level overrides can replace product penalty defaults for one loan.

------------------------------------------------------

## 4. Entity Fields

Entity:

```text
LoanProduct
```

Database table:

```text
loan_products
```

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | Yes | No | Auto-generated | Primary key. | Generated by database. | `1` |
| `name` | `name` | `String(100)` | Yes | No | None | Product display name. | Required, non-empty, unique. | `Small Business Loan` |
| `code` | `code` | `String(20)` | Yes | No | None | Product code. | Required, non-empty, unique. | `SBL001` |
| `description` | `description` | `TEXT` | No | Yes | `null` | Product description. | Optional. | `Working capital loan for small businesses` |
| `nominalInterestRate` | `nominal_interest_rate` | `BigDecimal(5,2)` | Yes | No | None | Product default interest rate. | Required on create, must be greater than zero. | `12.50` |
| `interestCalculationMethod` | `interest_calculation_method` | `Enum/String(40)` | Yes | No | `REDUCING_BALANCE_EQUAL_INSTALLMENTS` | Interest calculation policy. | Optional on create/update; defaults if omitted on create. | `FLAT_RATE` |
| `minAmount` | `min_amount` | `BigDecimal(15,2)` | Yes | No | None | Minimum loan principal allowed. | Required on create, must be greater than zero. | `50000.00` |
| `maxAmount` | `max_amount` | `BigDecimal(15,2)` | Yes | No | None | Maximum loan principal allowed. | Required on create, must be greater than zero and at least `minAmount`. | `5000000.00` |
| `minTerm` | `min_term` | `Integer` | Yes | No | None | Minimum term allowed. | Required on create, must be greater than zero. | `3` |
| `maxTerm` | `max_term` | `Integer` | Yes | No | None | Maximum term allowed. | Required on create, must be greater than zero and at least `minTerm`. | `24` |
| `termUnit` | `term_unit` | `Enum/String(20)` | Yes | No | `MONTHS` | Unit for min/max term. | Optional on create/update; defaults if omitted on create. | `MONTHS` |
| `defaultFrequency` | `default_frequency` | `Enum/String(20)` | Yes | No | `MONTHLY` | Default repayment frequency. | Optional on create/update; defaults if omitted on create. | `MONTHLY` |
| `isActive` | `is_active` | `Boolean` | Yes | No | `true` | Whether product can be used for active loan submission. | Inactive product is rejected during loan submission validation. | `true` |
| `createdBy` | `created_by` | `User FK` | No | Yes | `null` | User who created product. | If `createdById` is provided, user must exist. | `1` |
| `updatedBy` | `updated_by` | `User FK` | No | Yes | `null` | User who last updated product. | If `updatedById` is provided, user must exist. | `2` |
| `createdAt` | `created_at` | `LocalDateTime` | Yes | No | Current timestamp | Creation timestamp. | Set by `@PrePersist`. | `2026-08-04T10:15:30` |
| `updatedAt` | `updated_at` | `LocalDateTime` | Yes | No | Current timestamp | Last update timestamp. | Set by `@PrePersist` and `@PreUpdate`. | `2026-08-04T10:20:30` |

Removed or not active in the current product entity:

- Application fee configuration
- Disbursement fee configuration
- `requiresCollateral`
- `requiresGuarantor`

------------------------------------------------------

## 5. Business Workflow

```mermaid
flowchart TD
    A[Administrator creates loan product] --> B[Backend validates required fields]
    B --> C[Backend validates unique name and code]
    C --> D[Backend validates amount and term ranges]
    D --> E[Product is saved]
    E --> F[Loan officer creates loan application]
    F --> G[Loan application references product]
    G --> H[Loan can remain draft]
    H --> I[User submits loan]
    I --> J[Backend requires active product]
    J --> K[Backend validates amount against min/max]
    K --> L[Backend validates term against min/max]
    L --> M[Loan proceeds to approval workflow]
```

Business Scenarios:

Scenario 1:

A finance manager creates a product for small business loans.

Steps:

1. Open Loan Products.
2. Create product with name, code, interest rate, amount limits, term limits, term unit, and repayment frequency.
3. Save the product as active.
4. Loan officers select the product when creating loan applications.

Expected Result:

The product is available for loan applications and submission validation.

Scenario 2:

A loan officer creates a draft loan without a product.

Steps:

1. Create draft loan.
2. Leave `loanProductId` empty.
3. Save draft.

Expected Result:

The draft can exist, but submission later fails until an active product is selected.

Scenario 3:

A loan amount is above the product maximum.

Steps:

1. Product maximum is `5,000,000`.
2. Loan application uses amount `6,000,000`.
3. User submits the loan.

Expected Result:

Backend rejects submission with:

```text
Applied amount is outside loan product limits
```

Scenario 4:

A product is deactivated.

Steps:

1. Product `SBL001` is changed to inactive.
2. User tries to submit a loan using that product.

Expected Result:

Backend rejects submission with:

```text
Loan product is inactive
```

Scenario 5:

Product penalty settings change after loans already exist.

Expected Result:

AI should explain product defaults separately from loan-level overrides and should inspect the loan's applicable penalty settings before answering penalty questions.

State model:

```text
Created
  |
  v
Active
  |
  v
Used by loan applications
  |
  v
Inactive
```

Important distinction:

Product status is not the same as loan status. A product can be active or inactive. Loans have their own statuses such as draft, submitted, approved, disbursed, or closed.

------------------------------------------------------

## 6. Business Rules

Creation rules:

- Product request is required.
- Name is required.
- Code is required.
- Name must be unique.
- Code must be unique.
- Nominal interest rate is required and must be greater than zero.
- Minimum amount is required and must be greater than zero.
- Maximum amount is required and must be greater than zero.
- Maximum amount must be greater than or equal to minimum amount.
- Minimum term is required and must be greater than zero.
- Maximum term is required and must be greater than zero.
- Maximum term must be greater than or equal to minimum term.

Update rules:

- Update request is required.
- Provided name cannot be empty.
- Provided code cannot be empty.
- Provided name must remain unique.
- Provided code must remain unique.
- Provided numeric values must be greater than zero.
- If both min and max amount are provided, maximum amount must be greater than or equal to minimum amount.
- If both min and max term are provided, maximum term must be greater than or equal to minimum term.

Loan usage rules:

- Draft loans may exist without a product.
- Loan submission requires a loan product.
- Submission requires the product to be active.
- Applied amount must be between product `minAmount` and `maxAmount`.
- Loan term must be between product `minTerm` and `maxTerm`.

Decision Rules:

```text
IF loan product name already exists
THEN reject product creation or update.

IF loan product code already exists
THEN reject product creation or update.

IF maxAmount < minAmount
THEN reject product configuration.

IF maxTerm < minTerm
THEN reject product configuration.

IF product is inactive
THEN reject loan submission using that product.

IF loan amount < product minAmount
THEN reject loan submission.

IF loan amount > product maxAmount
THEN reject loan submission.

IF loan term < product minTerm
THEN reject loan submission.

IF loan term > product maxTerm
THEN reject loan submission.

IF a loan has a penalty override
THEN use loan-level penalty settings instead of product default for that loan.
```

------------------------------------------------------

## 7. Validation Rules

Backend validation messages from `LoanProductServiceImpl`:

| Condition | Message |
| --------- | ------- |
| Create/update request is null | `Loan product request is required` |
| Create name is missing | `Loan product name is required` |
| Create code is missing | `Loan product code is required` |
| Create duplicate name | `Loan product name already exists` |
| Create duplicate code | `Loan product code already exists` |
| Nominal interest rate missing | `Nominal interest rate is required` |
| Nominal interest rate <= 0 | `Nominal interest rate must be greater than 0` |
| Minimum amount missing | `Minimum amount is required` |
| Minimum amount <= 0 | `Minimum amount must be greater than 0` |
| Maximum amount missing | `Maximum amount is required` |
| Maximum amount <= 0 | `Maximum amount must be greater than 0` |
| Maximum amount < minimum amount | `Maximum amount must be greater than or equal to minimum amount` |
| Minimum term missing | `Minimum term is required` |
| Minimum term <= 0 | `Minimum term must be greater than 0` |
| Maximum term missing | `Maximum term is required` |
| Maximum term <= 0 | `Maximum term must be greater than 0` |
| Maximum term < minimum term | `Maximum term must be greater than or equal to minimum term` |
| Update name is empty | `Loan product name cannot be empty` |
| Update code is empty | `Loan product code cannot be empty` |
| User ID not found | `User not found` |
| Product ID not found | `Loan product not found` |

Loan submission validation messages from `LoanServiceImpl`:

| Condition | Message |
| --------- | ------- |
| Product missing during submission | `Active loan product is required before submitting a loan` |
| Product inactive | `Loan product is inactive` |
| Amount outside limits | `Applied amount is outside loan product limits` |
| Term outside limits | `Loan term is outside loan product limits` |

Frontend validation:

- Product creation form should require name, code, interest rate, min/max amount, and min/max term.
- Numeric fields should prevent zero and negative values.
- Max amount should not be lower than min amount.
- Max term should not be lower than min term.
- Product selection during loan submission should require an active product.

Database constraints:

- Unique constraints exist on `name` and `code`.
- Required columns are non-null in the entity mapping.

------------------------------------------------------

## 8. Permissions

Relevant permissions:

- `loans.products.view`
- `loans.products.create`
- `loans.products.update`
- `loans.products.delete`

Typical allowed users:

- Administrator
- Finance Manager
- Credit Manager

AI permission guidance:

If a user asks to create, update, deactivate, or delete a product, the AI should check whether the user has the corresponding product permission.

If a user asks only to view product details, the AI should require view permission.

Penalty product settings may require additional loan penalty or product permissions depending on the frontend permission mapping.

------------------------------------------------------

## 9. Accounting Impact

No direct journal entry is posted when creating, updating, activating, deactivating, or deleting a loan product.

Loan products affect accounting indirectly:

- Interest method influences repayment schedule calculations.
- Repayment schedules influence expected principal and interest.
- Repayments later create accounting impact.
- Penalty settings can lead to generated penalties and penalty income when collected.

Important rule:

Product configuration is policy. It is not an accounting transaction.

------------------------------------------------------

## 10. API Documentation

### Create Loan Product

Method:

```text
POST
```

URL:

```text
/api/loan-products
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

Successful response shape:

```json
{
  "success": true,
  "message": "Loan product created successfully",
  "data": {
    "id": 1,
    "name": "Small Business Loan",
    "code": "SBL001",
    "description": "Working capital loan for small businesses",
    "nominalInterestRate": 12.50,
    "interestCalculationMethod": "REDUCING_BALANCE_EQUAL_INSTALLMENTS",
    "minAmount": 50000.00,
    "maxAmount": 5000000.00,
    "minTerm": 3,
    "maxTerm": 24,
    "termUnit": "MONTHS",
    "defaultFrequency": "MONTHLY",
    "isActive": true,
    "createdById": 1,
    "createdByName": "Admin User",
    "updatedById": null,
    "updatedByName": null,
    "createdAt": "2026-08-04T10:15:30",
    "updatedAt": "2026-08-04T10:15:30"
  }
}
```

### List Loan Products

```http
GET /api/loan-products?page=0&size=10
Authorization: Bearer <token>
```

### Get Loan Product

```http
GET /api/loan-products/{id}
Authorization: Bearer <token>
```

### Update Loan Product

```http
PUT /api/loan-products/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Update behavior:

Only non-null request fields are applied.

### Delete Loan Product

```http
DELETE /api/loan-products/{id}
Authorization: Bearer <token>
```

Deletion behavior:

The service calls repository delete. If loans or other records still reference the product and database constraints prevent deletion, the delete operation can fail. In normal operations, deactivation is safer than deleting a product that has historical loans.

### Loan Product Penalty Settings

```http
GET /api/loan-products/{id}/penalty-settings
PUT /api/loan-products/{id}/penalty-settings
GET /api/loan-products/{id}/penalty-rules
POST /api/loan-products/{id}/penalty-rules
Authorization: Bearer <token>
Content-Type: application/json
```

Purpose:

Manage default penalty rules for loans created under the product.

Related loan-level penalty endpoints:

```http
GET /api/loans/{id}/penalty-settings
PUT /api/loans/{id}/penalty-override
DELETE /api/loans/{id}/penalty-override
```

------------------------------------------------------

## 11. AI Tool Mapping

Recommended AI tools:

`searchLoanProducts(page, size)`

Purpose:

List loan products for selection, browsing, or search-style responses.

Use when:

The user asks "show loan products", "what products do we have?", or "which products are available?"

`getLoanProduct(productId)`

Purpose:

Retrieve one product and explain its limits, rate, status, and repayment policy.

Use when:

The user gives a product ID or asks about a specific product.

`createLoanProduct(payload)`

Purpose:

Create a new product after validating required business fields.

Use when:

The user asks to create a new product and provides enough details.

`updateLoanProduct(productId, payload)`

Purpose:

Update product configuration.

Use when:

The user asks to change rate, limits, term, frequency, name, code, description, or active status.

`deactivateLoanProduct(productId)`

Purpose:

Mark a product inactive using the update API.

Use when:

The user wants to stop new loans from using a product while preserving history.

`deleteLoanProduct(productId)`

Purpose:

Delete a product record.

Use when:

The user explicitly asks to delete and the AI has warned that products used by loans may fail database constraints.

`validateLoanAgainstProduct(loanId)`

Purpose:

Explain whether a loan can be submitted under its selected product.

Use when:

The user asks why a loan cannot be submitted or why amount/term was rejected.

`getProductPenaltySettings(productId)`

Purpose:

Retrieve default product penalty rules.

Use when:

The user asks about late repayment or past maturity penalty rules for a product.

`compareLoanProducts(productIds)`

Purpose:

Compare product rates, limits, terms, frequencies, and active status.

Use when:

The user asks which product fits a borrower or a loan request.

Status note:

The CRUD APIs and penalty settings endpoints are implemented. Some tool names are AI wrappers around existing endpoints and validation logic.

------------------------------------------------------

## 12. Navigation

Frontend routes:

```text
/dashboard/loan-products
/dashboard/loan-products/:productId/penalty-settings
```

Navigation context:

If user says:

```text
Open loan products
```

AI should navigate to:

```text
/dashboard/loan-products
```

If user says:

```text
Open penalty settings for this product
```

AI should navigate to:

```text
/dashboard/loan-products/:productId/penalty-settings
```

If user asks:

```text
Can this loan use this product?
```

AI should not navigate first. It should retrieve the loan, retrieve the product, and validate product status, amount limits, and term limits.

------------------------------------------------------

## 13. Example User Questions

1. How do I create a loan product?
2. Show all loan products.
3. Show active loan products.
4. What is the maximum amount for Small Business Loan?
5. What is the minimum amount for this product?
6. What term is allowed for this product?
7. What interest rate does this product use?
8. What repayment frequency does this product use?
9. Why is this loan amount outside product limits?
10. Why is this loan term outside product limits?
11. Why can't I submit this loan?
12. Is this loan product active?
13. Can I deactivate this product?
14. Can I delete this product?
15. What happens if I delete a product already used by loans?
16. Does creating a loan product post accounting entries?
17. Does updating a loan product change old loans?
18. What are the penalty rules for this product?
19. Does this product have late repayment penalties?
20. Does this product have after-maturity penalties?
21. Which product should I use for a 2,000,000 RWF loan?
22. Which product allows 36 months?
23. Which products use monthly repayment?
24. Which products use flat rate interest?
25. Compare two loan products.
26. Change the max amount for this product.
27. Change the product interest rate.
28. Rename this loan product.
29. Make this loan product inactive.
30. Why do I get duplicate product code error?
31. Why do I get duplicate product name error?
32. What are the required fields for loan product creation?
33. What values are allowed for repayment frequency?
34. What values are allowed for interest method?
35. Can a draft loan exist without a product?
36. Can a submitted loan exist without a product?
37. What does product snapshot mean?
38. How do loan-level penalty overrides work?
39. Which loans use this product?
40. Is product policy the same as accounting?

------------------------------------------------------

## 14. AI Reasoning Guide

When the user asks to create a loan product:

1. Collect `name`, `code`, `nominalInterestRate`, `minAmount`, `maxAmount`, `minTerm`, and `maxTerm`.
2. If omitted, explain defaults for `interestCalculationMethod`, `termUnit`, `defaultFrequency`, and `isActive`.
3. Check that numeric values are greater than zero.
4. Check that max values are not lower than min values.
5. Create the product.
6. Return the saved product ID and key limits.

When the user asks why a loan cannot be submitted:

1. Retrieve the loan.
2. Check whether `loanProductId` exists.
3. Retrieve the product.
4. Check `isActive`.
5. Compare loan applied amount with product min/max amount.
6. Compare loan term with product min/max term.
7. Explain the exact failing rule and the backend error message.

When the user asks which product fits a requested loan:

1. Identify requested amount.
2. Identify requested term.
3. List active products.
4. Filter products where amount is inside min/max.
5. Filter products where term is inside min/max.
6. Compare interest method and repayment frequency when available.
7. Present eligible products and explain why they fit.

AI Explanation Rules:

If user asks:

```text
Why is this product not available?
```

AI should:

1. Check whether product exists.
2. Check whether `isActive` is false.
3. Check whether the user is trying to submit a loan outside product limits.
4. Explain the specific reason.

If user asks:

```text
Does product creation affect accounting?
```

AI should answer:

```text
No. A loan product is configuration policy. Accounting entries happen later through loans, repayments, penalties, expenses, depreciation, or manual journals.
```

If user asks:

```text
Should I delete or deactivate a product?
```

AI should answer:

```text
Deactivate is safer when the product has historical loans. Delete can fail if database records still reference the product.
```

AI response example:

User:

```text
Why can't loan 25 be submitted?
```

AI:

```text
The loan cannot be submitted because its selected loan product is inactive. The backend validation rule is: inactive products cannot be used for loan submission.
```

AI Response Templates:

Template:

```text
Loan Product Summary
```

Use when:

The user asks to view or explain a product.

Response structure:

```text
Product Name:
Product Code:
Status:
Interest Rate:
Interest Method:
Allowed Amount Range:
Allowed Term Range:
Default Repayment Frequency:
Penalty Defaults:
Available Actions:
```

Template:

```text
Loan Product Validation Result
```

Use when:

The user asks whether a loan can use a product.

Response structure:

```text
Loan:
Product:
Product Status:
Requested Amount:
Allowed Amount Range:
Requested Term:
Allowed Term Range:
Decision:
Reason:
Backend Rule:
Recommended Fix:
```

Template:

```text
Loan Product Comparison
```

Use when:

The user asks to compare products or choose the best product.

Response structure:

```text
Compared Products:
Amount Eligibility:
Term Eligibility:
Interest Rate:
Interest Method:
Repayment Frequency:
Penalty Defaults:
Recommended Product:
Reason:
```

Template:

```text
Loan Product Error Explanation
```

Use when:

The user provides a backend validation error.

Response structure:

```text
Error:
Meaning:
Cause:
Affected Field:
Backend Service:
Resolution:
Next Action:
```

------------------------------------------------------

## 15. Related Modules

Related modules:

- Loan Applications
- Loan Approval
- Loan Disbursement
- Repayments
- Loan Penalties
- Accounting
- User Roles

Relationship to loan workflow:

Loan Products:

Define allowed product policy.

Loan Applications:

Use the product for amount, term, interest method, and repayment frequency decisions.

Loan Approval:

Approves the specific loan, not the product itself.

Loan Disbursement:

Releases funds for an approved loan. Product creation itself does not disburse funds.

Repayments:

Use the loan's schedule and balances. Product settings influence schedule creation indirectly.

Loan Penalties:

Use product-level defaults unless a loan-level override applies.

Accounting:

Receives journal entries from financial transactions, not from product CRUD.

------------------------------------------------------

## 16. Keywords

Keywords:

- loan product
- product
- lending product
- loan type
- credit product
- product code
- interest method
- nominal interest rate
- product limits
- minimum amount
- maximum amount
- minimum term
- maximum term
- term unit
- repayment frequency
- active product
- inactive product
- product penalty
- penalty defaults
- loan penalty override
- product snapshot

Synonyms:

- Loan type
- Lending package
- Credit product
- Loan policy
- Product policy
- Loan template
- Lending template
- Loan category
- Facility type
- Credit facility

------------------------------------------------------

## 17. FAQs

Does a product create loans automatically?

No. A product is selected during loan application. It does not create loans by itself.

Can a draft loan exist without a product?

Yes. The backend allows draft creation without a product. Submission requires an active product.

Can a submitted loan exist without a product?

No. Submission validation requires an active loan product.

Does product creation post accounting entries?

No. Product creation is configuration only.

Does changing a product automatically change old loan balances?

No product CRUD action recalculates historical balances by itself. Existing loan behavior depends on the loan's saved values, schedules, and penalty settings.

Should I delete a product or deactivate it?

Deactivate it when it has historical use. Delete can fail when loans or other records reference the product.

Why do I need min and max amounts?

They protect product policy and prevent staff from submitting loans outside approved lending limits.

Why do I need min and max terms?

They prevent loan durations outside the product's approved policy.

------------------------------------------------------

## 18. Common Errors

Error:

```text
Loan product name already exists
```

Cause:

Another product already uses the same name.

Solution:

Use a unique product name or update the existing product.

Error:

```text
Loan product code already exists
```

Cause:

Another product already uses the same product code.

Solution:

Use a unique code such as `SBL002`.

Error:

```text
Maximum amount must be greater than or equal to minimum amount
```

Cause:

The configured maximum amount is lower than the minimum amount.

Solution:

Correct the range before saving.

Error:

```text
Maximum term must be greater than or equal to minimum term
```

Cause:

The configured maximum term is lower than the minimum term.

Solution:

Correct the term range before saving.

Error:

```text
Active loan product is required before submitting a loan
```

Cause:

The loan is being submitted without a selected product.

Solution:

Select an active loan product before submission.

Error:

```text
Loan product is inactive
```

Cause:

The selected product has `isActive=false`.

Solution:

Reactivate the product or choose another active product.

Error:

```text
Applied amount is outside loan product limits
```

Cause:

The loan amount is lower than `minAmount` or higher than `maxAmount`.

Solution:

Adjust the loan amount or select a product with matching limits.

Error:

```text
Loan term is outside loan product limits
```

Cause:

The loan term is lower than `minTerm` or higher than `maxTerm`.

Solution:

Adjust the loan term or select a product with matching term limits.

------------------------------------------------------

## 19. Developer Notes

Implementation notes:

- `LoanProductServiceImpl.createLoanProduct` validates required fields, uniqueness, positive values, and ranges.
- `LoanProductServiceImpl.updateLoanProduct` applies only non-null fields.
- `LoanProductServiceImpl.deleteLoanProduct` deletes through the repository without custom dependency cleanup.
- `LoanServiceImpl.validateSubmissionReady` requires a product before submission.
- `LoanServiceImpl.validateDraftLoanProductRules` validates product active status, amount limits, and term limits.
- `LoanProductMapper` maps `createdBy` and `updatedBy` names when the user relation exists.
- Enum converters support database string values for interest method, term unit, and repayment frequency.

Business Events:

```text
Product Created
↓
New product becomes selectable if active.

Product Updated
↓
Future loan validation uses the updated product limits.

Product Deactivated
↓
Loan submission using that product is rejected.

Loan Draft Created
↓
Product is optional at draft stage.

Loan Submitted
↓
Product is required and must be active.

Product Penalty Rule Created
↓
Default penalty behavior can apply to loans under that product.
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Product Created | High | Implemented by `LoanProductServiceImpl.createLoanProduct`. |
| Product Updated | High | Implemented by `LoanProductServiceImpl.updateLoanProduct`. |
| Product Deleted | High | Implemented by `LoanProductServiceImpl.deleteLoanProduct`. |
| Product Deactivated | High | Implemented through updating `isActive=false`. |
| Loan Submission Validates Product | High | Implemented by `LoanServiceImpl.validateSubmissionReady`. |
| Product Penalty Rule Created | High | Implemented in the loan penalty settings module. |
| Product Version Created | Low | Future feature, not implemented. |

AI service boundary:

The AI should describe data access through service ownership:

```text
LoanProductService
↓
LoanProductResponse
↓
AI answer
```

It should not describe operational answers as direct SQL execution.

Sample Record:

The following is illustrative training data, not a guaranteed live database result.

```json
{
  "id": 1,
  "name": "Small Business Loan",
  "code": "SBL001",
  "description": "Working capital loan for small businesses",
  "nominalInterestRate": 12.50,
  "interestCalculationMethod": "REDUCING_BALANCE_EQUAL_INSTALLMENTS",
  "minAmount": 50000.00,
  "maxAmount": 5000000.00,
  "minTerm": 3,
  "maxTerm": 24,
  "termUnit": "MONTHS",
  "defaultFrequency": "MONTHLY",
  "isActive": true
}
```

AI data quality guidance:

When generating training data, do not invent unsupported product fields such as application fee, disbursement fee, collateral requirement, or guarantor requirement unless those fields are later reintroduced in the backend.

------------------------------------------------------

## 20. Future Improvements

Future Feature:

Soft-delete or archive loan products instead of hard deletion.

Future Feature:

Dedicated endpoint for active loan products only.

Future Feature:

Branch-specific loan products.

Future Feature:

Product eligibility rules based on borrower type, borrower group, risk grade, or credit history.

Future Feature:

Product versioning so old loans can explicitly reference the exact product version used at application time.

Future Feature:

Product-level fee configuration if application and disbursement fees are reintroduced.

Future Feature:

AI recommendation engine that suggests the best product based on requested amount, term, borrower profile, and repayment capacity.
