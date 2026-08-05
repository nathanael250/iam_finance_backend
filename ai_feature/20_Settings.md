# Settings

Knowledge Object Metadata:

| Field | Value |
|---|---|
| Knowledge Object | Settings |
| Module Number | 20 |
| Version | 1.0 |
| Status | Implemented Across Multiple Backend Modules |
| AI Ready | Yes |
| Dataset Ready | Yes |
| RAG Ready | Yes |
| Business Owner | Administration Team |
| Technical Owner | Backend Engineering Team |
| Primary Backend Packages | `branches`, `users`, `roles`, `rbac`, `loan_products`, `loan_officers`, `document_types`, `number_sequences`, `chart_of_accounts`, `bank_accounts`, `account_groups`, `account_types`, `cash_flow_types` |
| Last Updated | 2026-08-04 |

AI Confidence:

High for documented modules with inspected controllers/services/entities.

Reason:

Settings is not one backend controller. It is a hub of configuration modules that are implemented across several packages and permission groups.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/branches/**`
- `src/main/java/org/example/iam_charity_backend/users/**`
- `src/main/java/org/example/iam_charity_backend/roles/**`
- `src/main/java/org/example/iam_charity_backend/rbac/**`
- `src/main/java/org/example/iam_charity_backend/loan_products/**`
- `src/main/java/org/example/iam_charity_backend/loan_officers/**`
- `src/main/java/org/example/iam_charity_backend/document_types/**`
- `src/main/java/org/example/iam_charity_backend/number_sequences/**`
- `src/main/java/org/example/iam_charity_backend/chart_of_accounts/**`
- `src/main/java/org/example/iam_charity_backend/bank_accounts/**`
- `api-doc.md`
- `permissions-matrix.md`

---

## 1. Overview

Settings is the administration and configuration area of the finance system.

It prepares the system for operations by configuring:

- Branches.
- Users.
- Roles and permissions.
- Loan officers.
- Document types.
- Loan products.
- Number sequences.
- Chart of accounts.
- Account groups.
- Account types.
- Cash flow types.
- Bank accounts.
- Expense categories.
- Vendors.
- Asset lookups and asset categories.

Business objective:

Ensure required master data exists before users create borrowers, loans, repayments, expenses, assets, accounting journals, and reports.

Important distinction:

Settings usually does not create business transactions. Settings controls how later transactions behave.

---

## 2. Business Concepts

Settings Hub:

The administrative entry point for setup screens.

Master Data:

Configuration records used by operational modules.

Branch:

Organizational unit that can own users, borrowers, loans, officers, and reports.

User:

Staff login account.

Role:

Access profile that controls permissions.

Permission:

Fine-grained access code for screens and workflow actions.

Loan Product:

Lending product configuration used when creating loans.

Loan Officer:

Staff or field officer responsible for borrowers and loans.

Document Type:

Controlled document classification for borrower and collateral documents.

Number Sequence:

Configurable numbering rule used to generate consistent IDs.

Chart of Accounts:

Accounting account setup used by journal posting and reports.

Bank Account:

Cash/bank configuration linked to a chart account.

Lookup:

Controlled list used by forms, such as asset status, asset condition, or acquisition type.

---

## 3. Database Mapping

AI usage rule:

The AI assistant must not generate database queries for users. It should use the relevant backend service or endpoint for each settings area.

Backend Business Services:

| Settings Area | Backend Service |
|---|---|
| Branches | `BranchService` |
| Users | `UserService` |
| Roles | `RoleService` |
| RBAC | `RbacService` |
| Loan Products | `LoanProductService` |
| Loan Officers | `LoanOfficerService` |
| Document Types | `DocumentTypeService` |
| Number Sequences | `NumberSequenceService` |
| Chart of Accounts | `ChartOfAccountService` |
| Bank Accounts | `BankAccountService` |
| Account Groups | `AccountGroupService` |
| Account Types | `AccountTypeService` |
| Cash Flow Types | `CashFlowTypeService` |

Trusted Data Providers:

| Need | Endpoint Family |
|---|---|
| Branch setup | `/api/branches` |
| User setup | `/api/users` |
| Role setup | `/api/roles` |
| Permission catalog and assignments | `/api/permissions`, `/api/roles/{roleId}/permissions`, `/api/users/{userId}/roles` |
| Loan product setup | `/api/loan-products` |
| Loan officer setup | `/api/loan-officers` |
| Document type setup | `/api/document-types` |
| Number sequence setup | `/api/number-sequences` |
| Accounting setup | `/api/chart-of-accounts`, `/api/account-groups`, `/api/account-types`, `/api/cash-flow-types` |
| Bank account setup | `/api/bank-accounts` |
| Expense setup | `/api/expense-categories`, `/api/vendors` |
| Asset setup | `/api/assets/lookups/*`, asset category/type endpoints |

Primary tables:

`branches`, `users`, `roles`, `permissions`, `role_permissions`, `user_roles`, `loan_products`, `loan_officers`, `document_types`, `number_sequences`, `chart_of_accounts`, `bank_accounts`, `expense_categories`, `vendors`, and asset/collateral lookup tables.

---

## 4. Entity Fields

Settings entities vary by module.

Common field patterns:

| Field | Meaning |
|---|---|
| `id` | Primary identifier. |
| `name` | User-facing name. |
| `code` | Unique or business identifier where applicable. |
| `description` | Optional explanation. |
| `status` / `active` | Availability of the setting. |
| `createdAt` | Creation timestamp. |
| `updatedAt` | Last update timestamp. |

Important settings-specific fields:

| Module | Important Fields |
|---|---|
| Branches | name, code, address/contact/status fields where implemented. |
| Users | name, email, password, role, branch, status. |
| Roles | name, description, systemRole, active. |
| Permissions | code, label, routePath, menuPermission, workflowPermission, accountingSensitive. |
| Loan Products | product terms, interest, repayment, penalties, status. |
| Number Sequences | sequence name, pattern, current value, increment/reset behavior. |
| Chart Accounts | companyName, code, name, account group/type, parent, cash flow type, locked. |
| Bank Accounts | bank/cash account identity and linked chart account. |
| Loan Officers | user, branch, firstName, lastName, phone, status. |

---

## 5. Business Workflow

```mermaid
flowchart TD
    A[Create Administration Settings] --> B[Create Branches]
    B --> C[Create Users and Roles]
    C --> D[Assign Permissions]
    D --> E[Configure Loan Products]
    E --> F[Configure Number Sequences]
    F --> G[Configure Accounting Accounts]
    G --> H[Configure Bank Accounts]
    H --> I[Configure Operational Lookups]
    I --> J[System Ready for Transactions]
```

Business Scenarios:

Scenario 1: New institution setup.

Steps:

1. Create branches.
2. Create users.
3. Create roles and permissions.
4. Configure loan products.
5. Configure accounting accounts and bank accounts.
6. Configure document and asset lookups.

Expected Result:

Users can start creating borrowers, loans, expenses, assets, and reports.

Scenario 2: Accounting posting fails.

Steps:

1. Identify the workflow that failed.
2. Check whether the required chart account exists.
3. Check whether the required bank/cash account is configured.
4. Check whether category mapping exists.

Expected Result:

The missing configuration is fixed before retrying the transaction.

Scenario 3: User cannot access a screen.

Steps:

1. Check the route permission.
2. Check user effective permissions.
3. Check role permission assignment.
4. Check user role status and expiry.

Expected Result:

Access is corrected through role/permission settings.

---

## 6. Business Rules

Implemented and documented rules:

1. Settings should be configured before dependent transactions.
2. Users require roles and active status to use protected areas.
3. Role permission replacement overwrites the previous role permission set.
4. Locked chart accounts cannot be updated or deleted.
5. Number sequences should be used by services instead of manually typing business numbers.
6. Loan products control loan terms and penalty defaults.
7. Bank accounts must link to accounting accounts for cash/bank posting.
8. Expense categories need account mappings before expense payment posting.
9. Asset categories need account mappings for capitalized acquisition/disposal behavior.
10. Lookup seeders create default records for several modules on startup.

Decision Rules:

IF transaction creation fails because a reference is missing

THEN check the related setting first.

IF accounting posting fails

THEN check chart accounts, bank accounts, and category mappings.

IF numbering fails

THEN check number sequence configuration.

IF access fails

THEN check effective permissions.

IF a setting is locked

THEN do not update or delete it.

---

## 7. Validation Rules

Common validations:

- Required names.
- Required codes where implemented.
- Unique names/codes where constrained.
- Valid foreign key references.
- Valid status values.
- Valid role/permission/user references.
- Valid account mappings.
- Valid sequence patterns.

Frontend should:

- Prevent blank required names/codes.
- Warn before deleting settings used by other modules.
- Warn before replacing role permission sets.
- Surface locked account state clearly.

---

## 8. Permissions

Settings permissions include:

| Permission | Meaning |
|---|---|
| `settings.home.view` | Open Settings hub. |
| `settings.branches.view/create/update/delete` | Manage branches. |
| `settings.roles.view/create/update/delete` | Manage roles. |
| `settings.roles.assign_permissions` | Assign permissions to roles. |
| `settings.users.view/create/update/delete` | Manage users. |
| `settings.users.reset_password` | Reset user passwords. |
| `settings.users.assign_access` | Assign roles, branches, and data scope. |
| `loans.products.*` | Manage loan products. |
| `accounting.chart_of_accounts.*` | Manage chart accounts. |
| `accounting.bank_accounts.*` | Manage bank accounts. |
| `expenses.categories.*` | Manage expense categories. |
| `expenses.vendors.*` | Manage vendors. |
| `assets.categories.*` | Manage asset categories. |

---

## 9. Accounting Impact

Settings usually do not post journals directly.

They affect accounting indirectly:

| Setting | Accounting Effect |
|---|---|
| Chart of Accounts | Determines where journals post. |
| Bank Accounts | Determines cash/bank debit and credit accounts. |
| Loan Products | Influences loan and penalty behavior. |
| Expense Categories | Determines expense account debited on payment. |
| Asset Categories | Determines asset, depreciation, gain, and loss accounts. |
| Permissions | Controls who can perform accounting-sensitive actions. |

---

## 10. API Documentation

Common settings endpoint families:

```http
/api/branches
/api/users
/api/roles
/api/permissions
/api/loan-officers
/api/document-types
/api/loan-products
/api/number-sequences
/api/account-groups
/api/account-types
/api/cash-flow-types
/api/chart-of-accounts
/api/bank-accounts
/api/expense-categories
/api/vendors
/api/assets/lookups/*
Authorization: Bearer <token>
```

AI rule:

Use the specific module knowledge object for exact request/response shapes.

---

## 11. AI Tool Mapping

| AI Tool | Use When |
|---|---|
| `openSettingsHub()` | User wants administration area. |
| `configureBranch()` | User creates/updates branches. |
| `configureUserAccess()` | User manages users, roles, or permissions. |
| `configureLoanProduct()` | User changes loan product settings. |
| `configureNumberSequence()` | User changes numbering behavior. |
| `configureChartOfAccounts()` | User changes accounting accounts. |
| `configureBankAccount()` | User changes cash/bank setup. |
| `configureExpenseCategory()` | User fixes expense posting mappings. |
| `configureAssetLookups()` | User manages asset lookup settings. |
| `checkReadiness()` | User asks what setup is missing before transactions. |

---

## 12. Navigation

| Screen | Route |
|---|---|
| Settings Hub | `/dashboard/settings` |
| Branches | `/dashboard/branches` |
| Users | `/dashboard/users` |
| Roles | `/dashboard/roles` |
| Document Types | `/dashboard/document-types` |
| Loan Products | `/dashboard/loan-products` |
| Product Penalty Settings | `/dashboard/loan-products/:productId/penalty-settings` |
| Chart of Accounts | `/dashboard/accounting/chart-of-accounts` |
| Bank Accounts | `/dashboard/accounting/bank-accounts` |
| Expense Categories | `/dashboard/expense-categories` |
| Vendors | `/dashboard/vendors` |
| Asset Categories | `/dashboard/asset-categories` |

---

## 13. Example User Questions

1. What settings must be configured first?
2. How do I create a branch?
3. How do I create a user?
4. How do I create a role?
5. How do I assign permissions?
6. Why can't this user access accounting?
7. How do I configure loan products?
8. How do I configure penalty settings?
9. How do I configure number sequences?
10. Why is loan number generation failing?
11. How do I configure chart of accounts?
12. Why is this account locked?
13. How do I create a bank account?
14. Why did expense posting fail?
15. Which settings affect asset posting?
16. Which settings affect repayments?
17. Which settings affect loan approval?
18. Which settings affect reports?
19. Can settings create journal entries?
20. Show me the setup readiness checklist.

---

## 14. AI Reasoning Guide

If user reports setup error:

1. Identify the module.
2. Identify required settings for that module.
3. Check whether missing setting has its own endpoint/tool.
4. Guide user to configure only the missing dependency.

If user reports access error:

1. Identify route/action.
2. Determine required permission.
3. Retrieve effective permissions.
4. Recommend role/permission update.

AI Response Template:

```text
Setting Area:
Missing/Invalid Configuration:
Affected Workflow:
Required Fix:
Navigation:
Related Module:
```

---

## 15. Related Modules

All operational modules depend on Settings.

Strong dependencies:

- Borrowers depend on branches, users, loan officers, document types.
- Loans depend on loan products, branches, officers, number sequences, penalties.
- Repayments depend on bank accounts and accounting accounts.
- Expenses depend on categories, vendors, accounts.
- Assets depend on categories, lookups, accounts.
- Accounting depends on chart accounts, account groups, account types, cash flow types, bank accounts.

---

## 16. Keywords

settings, administration, configuration, setup, master data, lookup, branch, user, role, permission, loan product, number sequence, chart of accounts, bank account, expense category, vendor, asset category, document type.

Synonyms:

| Internal Term | User Synonyms |
|---|---|
| Settings | setup, configuration, admin, master data |
| Lookup | dropdown values, reference data, list values |
| Number Sequence | numbering, auto-number, generated number |
| Chart Account | GL account, ledger account, account code |

---

## 17. FAQs

Q: Does Settings create transactions?

A: Usually no. Settings enable and control later transactions.

Q: Why do I need chart accounts before posting?

A: Posting workflows need accounts to debit and credit.

Q: Why do I need roles and permissions?

A: They control who can access screens and perform sensitive actions.

Q: Should AI modify settings directly?

A: Only through approved backend endpoints and with user confirmation for sensitive changes.

---

## 18. Common Errors

| Error | Cause | Fix |
|---|---|---|
| Missing branch | Branch not created or invalid ID. | Create/select valid branch. |
| Missing role | Role does not exist. | Create/select valid role. |
| Missing account | Chart account missing. | Configure chart account. |
| Locked account | Protected account. | Do not update/delete; create another account if needed. |
| Duplicate code/name | Unique constraint. | Use unique value. |
| Missing bank account | No cash/bank setup. | Configure bank account. |
| Missing expense mapping | Category lacks account. | Map category to chart account. |
| Invalid sequence | Numbering not configured. | Configure number sequence. |

---

## 19. Developer Notes

- Settings is a cross-module knowledge object.
- Exact field definitions belong in the specific module knowledge object.
- Several default lookup records are seeded at startup.
- Permission metadata should be developer-defined and assigned by administrators.
- AI should prefer specific module tools over a generic settings tool when possible.

Business Events:

| Event | Result |
|---|---|
| Branch configured | Organization structure available. |
| Role permissions changed | User access can change. |
| Number sequence changed | Future generated numbers can change. |
| Chart account changed | Future accounting behavior can change. |
| Bank account changed | Future cash/bank posting can change. |

---

## 20. Future Improvements

Future Feature:

Central settings readiness checklist.

Future Feature:

Setup wizard for new institutions.

Future Feature:

Settings dependency validator before transaction creation.

Future Feature:

Settings audit trail and rollback.

Future Feature:

AI setup assistant for missing configuration diagnosis.
