# Accounting

Knowledge Object Metadata:

| Field | Value |
|---|---|
| Knowledge Object | Accounting |
| Module Number | 13 |
| Version | 1.0 |
| Status | Implemented |
| AI Ready | Yes |
| Dataset Ready | Yes |
| RAG Ready | Yes |
| Business Owner | Finance Team |
| Technical Owner | Backend Engineering Team |
| Primary Backend Package | `org.example.iam_charity_backend.accounting` |
| Related Packages | `chart_of_accounts`, `account_groups`, `account_types`, `cash_flow_types`, `bank_accounts`, `loans`, `expenses`, `assets` |
| Last Updated | 2026-08-04 |

AI Confidence:

High.

Reason:

The accounting knowledge in this document is based on implemented Spring Boot controllers, services, entities, DTOs, permissions documentation, and API documentation in the backend source code.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/accounting/controller/ManualJournalController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/controller/JournalEntryController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/controller/AccountingReportController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/ManualJournalServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingPostingService.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingReportServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/accounting/entity/JournalEntry.java`
- `src/main/java/org/example/iam_charity_backend/accounting/entity/JournalEntryLine.java`
- `src/main/java/org/example/iam_charity_backend/chart_of_accounts/controller/ChartOfAccountController.java`
- `src/main/java/org/example/iam_charity_backend/chart_of_accounts/service/ChartOfAccountServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/chart_of_accounts/entity/ChartOfAccount.java`
- `src/main/java/org/example/iam_charity_backend/account_groups/entity/AccountGroup.java`
- `src/main/java/org/example/iam_charity_backend/account_types/entity/AccountType.java`
- `src/main/java/org/example/iam_charity_backend/cash_flow_types/entity/CashFlowType.java`
- `api-doc.md`
- `permissions-matrix.md`

---

## 1. Overview

The Accounting module is the financial ledger layer of the finance system.

It provides:

- Chart of accounts management.
- Account group and account type lookup structure.
- Cash flow type classification.
- Manual journal creation.
- Journal entry listing and detail retrieval.
- General journal reporting.
- General ledger reporting.
- Trial balance reporting.
- Balance sheet reporting.
- Profit and loss reporting.
- Cash flow reporting.
- Centralized accounting posting for loans, repayments, expenses, and assets.

Business objective:

The module ensures that financial activity across the system is represented as balanced debit and credit journal entries.

Why it exists:

Loans, repayments, expenses, and assets affect financial position and performance. The Accounting module records those effects in a consistent ledger so the institution can produce reliable financial reports.

How it fits into the finance system:

```mermaid
flowchart TD
    A[Chart of Accounts] --> B[Business Transactions]
    B --> C[Accounting Posting Service]
    C --> D[Journal Entries]
    D --> E[General Journal]
    D --> F[General Ledger]
    D --> G[Trial Balance]
    D --> H[Balance Sheet]
    D --> I[Profit and Loss]
    D --> J[Cash Flow]
```

The accounting module is not only a reporting module. It is also the financial backbone that other modules use to create ledger effects.

---

## 2. Business Concepts

Accounting:

The process of recording, classifying, and summarizing financial transactions.

Chart of Accounts:

The structured list of accounts used to classify financial transactions.

Account Group:

The high-level category of an account. Implemented groups include concepts such as Assets, Liabilities, Equity, Revenue, and Expenses.

Account Type:

A classification under an account group, such as Cash and Bank, Loan Portfolio, Income, or Operating Expense.

Cash Flow Type:

A category used to classify how an account affects cash flow reporting.

Journal Entry:

A complete accounting transaction recorded on a journal date, with a reference, description, creator, and journal lines.

Journal Entry Line:

One debit or credit line inside a journal entry.

Debit:

An accounting amount recorded on the debit side of a journal line.

Credit:

An accounting amount recorded on the credit side of a journal line.

Balanced Journal:

A journal where total debit equals total credit.

Manual Journal:

A journal created manually by a user for adjustments, opening balances, corrections, or other accounting entries.

Generated Journal:

A journal created by a business workflow such as loan disbursement, repayment, expense payment, asset acquisition, or asset disposal.

General Journal:

A transaction register showing journal entry lines across the ledger.

General Ledger:

An account-by-account view of opening balance, period activity, running balance, and closing balance.

Trial Balance:

A report showing debit and credit totals for accounts in a period and whether the ledger balances.

Balance Sheet:

A report showing assets, liabilities, and equity as of a specific date.

Profit and Loss:

A report showing revenue, expenses, and net profit or loss over a date range.

Cash Flow:

A report showing receipts, payments, previous cash balance, net cash flow, and closing cash balance over a date range.

Current Period Earnings:

Profit or loss calculated from revenue and expenses and included in equity on the balance sheet.

Posting Service:

The backend service responsible for creating journal entries from operational workflows.

Normal Balance:

The expected balance direction for an account group. Assets and Expenses are debit-normal. Liabilities, Equity, and Revenue are credit-normal.

---

## 3. Database Mapping

AI usage rule:

The AI assistant must not generate database queries for users. It should use backend services, REST endpoints, and trusted response models.

Backend Business Services:

| Business Area | Backend Service | Responsibility |
|---|---|---|
| Manual journals | `ManualJournalService` | Creates and retrieves manually entered balanced journal entries. |
| Journal entries | `ManualJournalService` | Used by both manual journal and journal entry controllers. |
| Accounting reports | `AccountingReportService` | Produces general journal, ledger, trial balance, balance sheet, profit/loss, and cash flow reports. |
| Generated postings | `AccountingPostingService` | Creates accounting journals from loans, repayments, expenses, and assets. |
| Chart of accounts | `ChartOfAccountService` | Creates, lists, retrieves, updates, and deletes chart of account records. |

Trusted Data Providers:

| Data Need | Use This Provider | Trusted Response |
|---|---|---|
| Create manual journal | `POST /api/accounting/manual-journals` | `ManualJournalResponse` |
| Create journal entry | `POST /api/accounting/journal-entries` | `ManualJournalResponse` |
| List manual journals | `GET /api/accounting/manual-journals` | `PageResponse<ManualJournalResponse>` |
| List journal entries | `GET /api/accounting/journal-entries` | `PageResponse<ManualJournalResponse>` |
| General journal | `GET /api/accounting/reports/general-journal` | `PageResponse<GeneralJournalLineResponse>` |
| General ledger | `GET /api/accounting/reports/general-ledger` | `GeneralLedgerReportResponse` |
| General ledger summary | `GET /api/accounting/reports/general-ledger/accounts` | `GeneralLedgerSummaryResponse` |
| Trial balance | `GET /api/accounting/reports/trial-balance` | `TrialBalanceReportResponse` |
| Balance sheet | `GET /api/accounting/reports/balance-sheet` | `BalanceSheetReportResponse` |
| Profit and loss | `GET /api/accounting/reports/profit-loss` | `ProfitLossReportResponse` |
| Cash flow | `GET /api/accounting/reports/cash-flow` | `CashFlowReportResponse` |
| Monthly cash flow | `GET /api/accounting/reports/cash-flow-monthly` | `CashFlowMonthlyReportResponse` |
| Chart of accounts | `GET /api/chart-of-accounts` | `PageResponse<ChartOfAccountResponse>` |

Primary tables:

| Table | Purpose |
|---|---|
| `journal_entries` | Stores journal headers. |
| `journal_entry_lines` | Stores debit and credit lines. |
| `chart_of_accounts` | Stores ledger accounts. |
| `account_groups` | Stores high-level accounting groups. |
| `account_types` | Stores account type classifications. |
| `cash_flow_types` | Stores cash flow classifications. |

Relationships:

| Relationship | Meaning |
|---|---|
| Journal Entry to Journal Entry Lines | One journal entry has many lines. |
| Journal Entry Line to Chart of Account | Each journal line belongs to one account. |
| Chart of Account to Account Type | Each chart account has one account type. |
| Chart of Account to Account Group | Each chart account has one account group. |
| Chart of Account to Parent Account | A chart account may have a parent chart account. |
| Chart of Account to Cash Flow Type | A chart account may be classified for cash flow reporting. |
| Journal Entry to User | A journal may record the user who created it. |

AI Knowledge Relationship Map:

```mermaid
flowchart TD
    A[Account Group] --> B[Account Type]
    A --> C[Chart of Account]
    B --> C
    D[Cash Flow Type] --> C
    C --> E[Journal Entry Line]
    F[Journal Entry] --> E
    E --> G[Accounting Reports]
```

---

## 4. Entity Fields

### JournalEntry

Table:

`journal_entries`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `12` |
| `journalDate` | `journal_date` | LocalDate | Yes | No | None | Date of the journal. | Required for manual journal creation. | `2026-07-05` |
| `reference` | `reference` | String | No | Yes | None | Business reference for tracing transaction source. | Trimmed to null if blank. | `MJ-OPENING-001` |
| `description` | `description` | String | No | Yes | None | Journal narrative. | Trimmed to null if blank. | `Opening adjustment` |
| `createdBy` | `created_by` | User | No | Yes | None | User who created or triggered the entry. | Optional; if provided, user must exist. | `Admin` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | Set before persistence. | `2026-07-05T18:05:44` |
| `lines` | Not direct column | List | Yes | No | Empty list | Journal entry lines. | Manual journals require at least two lines. | Debit cash, credit equity |

### JournalEntryLine

Table:

`journal_entry_lines`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `44` |
| `journalEntry` | `journal_entry_id` | JournalEntry | Yes | No | None | Parent journal entry. | Required. | `12` |
| `account` | `account_id` | ChartOfAccount | Yes | No | None | Account affected by the line. | Required; account must exist. | `1010 Cash` |
| `debitAmount` | `debit_amount` | BigDecimal | No | Yes | `0.00` | Debit amount. | Cannot be negative; cannot be populated with credit on same line. | `500000.00` |
| `creditAmount` | `credit_amount` | BigDecimal | No | Yes | `0.00` | Credit amount. | Cannot be negative; cannot be populated with debit on same line. | `0.00` |
| `description` | `description` | String | No | Yes | None | Line-level explanation. | Trimmed to null if blank. | `Debit cash account` |

### ChartOfAccount

Table:

`chart_of_accounts`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `10` |
| `companyName` | `company_name` | String | Yes | No | `Great Company Admin` | Company or tenant name for the account. | Defaults when blank. | `Great Company Admin` |
| `code` | `code` | String | Yes | No | None | Account code. | Required; unique within company. | `1010` |
| `name` | `name` | String | Yes | No | None | Account name. | Required. | `Cash` |
| `accountType` | `account_type` | AccountType | Yes | No | None | Account type classification. | Required; must belong to selected account group. | `Cash and Bank` |
| `accountGroup` | `account_group_id` | AccountGroup | Yes | No | None | High-level account group. | Required. | `Assets` |
| `parent` | `parent_id` | ChartOfAccount | No | Yes | None | Parent account in account hierarchy. | Cannot be self. | `1000 Current Assets` |
| `cashFlowType` | `cash_flow_type_id` | CashFlowType | No | Yes | None | Cash flow classification. | Must exist if supplied. | `Operating activities` |
| `bringForward` | `bring_forward` | Boolean | Yes | No | `true` | Indicates whether balance is brought forward. | Optional in request; entity defaults true. | `true` |
| `ledger` | `ledger` | String | Yes | No | `View` | Ledger display/action marker. | Cannot be empty when updating. | `View` |
| `locked` | `locked` | Boolean | Yes | No | `false` | Prevents modification or deletion. | Locked accounts cannot be updated or deleted. | `false` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | Set before persistence. | `2026-06-29T10:00:00` |
| `updatedAt` | `updated_at` | LocalDateTime | Yes | No | Current timestamp | Last update timestamp. | Set on create and update. | `2026-06-29T10:00:00` |

### AccountGroup

Table:

`account_groups`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `1` |
| `name` | `name` | String | Yes | No | None | Group name. | Unique and required. | `Assets` |
| `description` | `description` | String | No | Yes | None | Group explanation. | Optional. | `Asset accounts` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | Set before persistence. | `2026-07-14T14:58:00` |

### AccountType

Table:

`account_types`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `3` |
| `group` | `group_id` | AccountGroup | Yes | No | None | Parent account group. | Required. | `Assets` |
| `name` | `name` | String | Yes | No | None | Account type name. | Unique and required. | `Cash and Bank` |
| `description` | `description` | String | No | Yes | None | Account type explanation. | Optional. | `Cash and bank accounts` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | Set before persistence. | `2026-07-14T14:58:00` |

### CashFlowType

Table:

`cash_flow_types`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `1` |
| `name` | `name` | String | Yes | No | None | Cash flow category name. | Unique and required. | `Operating activities` |
| `description` | `description` | String | No | Yes | None | Cash flow category explanation. | Optional. | `Cash flows from operations` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | Set before persistence. | `2026-07-14T15:35:00` |
| `updatedAt` | `updated_at` | LocalDateTime | No | Yes | Current timestamp | Last update timestamp. | Set on create and update. | `2026-07-14T15:35:00` |

---

## 5. Business Workflow

### Workflow 1: Configure accounting structure

```mermaid
flowchart TD
    A[Seed or create account groups] --> B[Seed or retrieve account types]
    B --> C[Create chart of account]
    C --> D[Validate account type belongs to group]
    D --> E[Assign optional parent account]
    E --> F[Assign optional cash flow type]
    F --> G[Account available for posting and reporting]
```

Expected Result:

The chart account can be used in journal lines, generated postings, and accounting reports.

### Workflow 2: Create manual journal

```mermaid
flowchart TD
    A[User enters journal date] --> B[User enters reference and description]
    B --> C[User adds at least two lines]
    C --> D[Backend validates accounts]
    D --> E[Backend validates each line]
    E --> F[Backend checks total debit equals total credit]
    F --> G[Journal entry saved]
    G --> H[Journal lines saved]
```

Expected Result:

A balanced journal entry is created and becomes visible in accounting reports.

### Workflow 3: Generate journal from loan disbursement

```mermaid
flowchart TD
    A[Loan disbursed] --> B[AccountingPostingService.postLoanDisbursement]
    B --> C[Debit Gross Loans Principal]
    C --> D[Credit source cash or bank account]
    D --> E[Save journal entry]
```

Expected Result:

Loan portfolio increases and the source cash or bank account decreases.

### Workflow 4: Generate journal from repayment

```mermaid
flowchart TD
    A[Repayment recorded] --> B[AccountingPostingService.postLoanRepayment]
    B --> C[Debit received cash or bank account]
    C --> D[Credit principal if principal paid]
    D --> E[Credit interest if interest paid]
    E --> F[Credit fees if fees paid]
    F --> G[Credit penalties if penalties paid]
    G --> H[Save journal entry]
```

Expected Result:

Cash increases and principal, interest, fees, or penalty accounts are credited according to the repayment allocation.

### Workflow 5: Generate journal from expense payment

```mermaid
flowchart TD
    A[Expense paid] --> B[AccountingPostingService.postExpensePayment]
    B --> C[Validate expense category has expense account]
    C --> D[Debit expense account]
    D --> E[Credit cash or bank account]
    E --> F[Save journal entry]
```

Expected Result:

Expense increases and cash or bank balance decreases.

### Workflow 6: Generate journal from asset acquisition

```mermaid
flowchart TD
    A[Asset created] --> B{Capitalized?}
    B -- No --> C[No accounting journal]
    B -- Yes --> D[Debit asset category account]
    D --> E{Opening Balance?}
    E -- Yes --> F[Credit Branch Equity]
    E -- No --> G[Credit offset account]
    F --> H[Save journal entry]
    G --> H
```

Expected Result:

Capitalized assets increase fixed assets and credit either Branch Equity or the selected offset account.

### Workflow 7: Generate journal from asset disposal

```mermaid
flowchart TD
    A[Asset disposed] --> B[Validate proceeds and depreciation accounts]
    B --> C[Debit proceeds account if sale amount exists]
    C --> D[Debit accumulated depreciation if present]
    D --> E[Debit loss if loss exists]
    E --> F[Credit fixed asset cost]
    F --> G[Credit gain if gain exists]
    G --> H[Save journal entry]
```

Expected Result:

The fixed asset cost is removed and gain or loss is recognized where applicable.

### Workflow 8: Run accounting reports

```mermaid
flowchart TD
    A[User selects accounting report] --> B[User provides required dates or filters]
    B --> C[AccountingReportService validates dates]
    C --> D[Service reads journal line projections]
    D --> E[Service calculates totals and balances]
    E --> F[API returns report response]
```

Expected Result:

The user receives a report calculated from posted journal entry lines.

---

## 6. Business Rules

### Implemented Rules

1. A manual journal request is required.
2. Manual journal date is required.
3. Manual journal must contain at least two lines.
4. Each journal line is required.
5. Each journal line requires a chart account.
6. Debit amount cannot be negative.
7. Credit amount cannot be negative.
8. A journal line cannot have both debit and credit amounts.
9. A journal line must have either a debit or a credit amount.
10. Total debit must equal total credit.
11. Journal total must be greater than zero.
12. `createdById` is optional, but if supplied it must reference an existing user.
13. A chart of account request is required for create and update.
14. Chart of account code is required.
15. Chart of account name is required.
16. Chart of account type is required.
17. Chart of account group is required.
18. Chart account code must be unique within the company.
19. Account type must belong to the selected account group.
20. Chart account cannot be its own parent.
21. Locked chart accounts cannot be updated.
22. Locked chart accounts cannot be deleted.
23. Chart account code cannot be updated to an empty value.
24. Chart account name cannot be updated to an empty value.
25. Chart account ledger cannot be updated to an empty value.
26. Profit/loss requires from date and to date.
27. Trial balance requires from date and to date.
28. General ledger requires from date and to date.
29. Balance sheet requires as-of date.
30. Cash flow requires from date and to date.
31. Monthly cash flow requires from date and to date.
32. To date cannot be before from date where a date range is validated.
33. General journal supports optional date range, account, reference, sorting, and pagination.
34. General ledger opening balance is calculated before the selected from date.
35. General ledger running balance starts from opening balance.
36. Assets and Expenses use debit-normal balance calculation.
37. Liabilities, Equity, and Revenue use credit-normal balance calculation in financial statement reports.
38. Balance sheet includes current period earnings in equity.
39. Cash flow report carries previous cash balance into closing balance.
40. Monthly cash flow returns continuous calendar months within the selected range.
41. Non-capitalized asset acquisition does not create an accounting journal.
42. Purchased capitalized assets require an offset account unless the acquisition type is Opening Balance.
43. Opening balance asset acquisition credits Branch Equity.
44. Expense posting requires the expense category to be mapped to a chart of account.
45. Asset disposal with sale amount greater than zero requires a proceeds account.
46. Asset disposal with accumulated depreciation requires an accumulated depreciation account mapping.
47. Generated loan postings depend on required seeded chart account codes.

### Decision Rules

IF total debit does not equal total credit

THEN reject manual journal creation.

IF journal total is zero

THEN reject manual journal creation.

IF a line contains both debit and credit

THEN reject the journal line.

IF a line contains neither debit nor credit

THEN reject the journal line.

IF a chart account is locked

THEN prevent update or delete.

IF account type does not belong to selected account group

THEN reject chart of account creation or update.

IF chart account parent is the same account

THEN reject chart of account update.

IF a user asks for financial performance

THEN use Profit and Loss.

IF a user asks for financial position

THEN use Balance Sheet.

IF a user asks whether books balance

THEN use Trial Balance.

IF a user asks for account activity

THEN use General Ledger.

IF a user asks for transaction register

THEN use General Journal.

IF a user asks for cash movement

THEN use Cash Flow.

IF a user asks why a generated journal exists

THEN inspect the journal reference and explain the originating workflow.

### Not Implemented or Not Confirmed

| Rule | Status | Notes |
|---|---|---|
| Journal reversal endpoint | Not Confirmed | Permission exists for reverse, but no dedicated reversal controller was confirmed in the inspected backend files. |
| Accounting period close | Not Implemented | No period locking or month-end close workflow confirmed. |
| Draft and post workflow for manual journals | Not Confirmed | Current create endpoint saves journal directly after validation. |
| Journal attachment support | Not Confirmed | Permission recommendation exists, but no accounting attachment workflow confirmed. |
| Multi-company ledger separation beyond `companyName` field | Partially Implemented | Chart accounts have company name, but broader company isolation rules were not confirmed. |

---

## 7. Validation Rules

### Manual Journal Validation

| Validation | Backend Behavior | Error Meaning |
|---|---|---|
| Request is missing | Rejects request. | User did not provide journal payload. |
| Journal date missing | Rejects request. | Every accounting entry needs a posting date. |
| Fewer than two lines | Rejects request. | Double-entry accounting needs at least two lines. |
| Line is missing | Rejects request. | Invalid journal line payload. |
| Account missing | Rejects request. | Each line must affect a chart account. |
| Debit negative | Rejects request. | Amounts cannot be negative. |
| Credit negative | Rejects request. | Amounts cannot be negative. |
| Debit and credit both zero | Rejects request. | A line must record value. |
| Debit and credit both positive | Rejects request. | One line cannot be both debit and credit. |
| Total debit differs from total credit | Rejects request. | Journal is not balanced. |
| Journal total not greater than zero | Rejects request. | Zero-value journal is invalid. |
| Invalid account ID | Rejects request. | Chart account does not exist. |
| Invalid created-by user ID | Rejects request. | User does not exist. |

### Chart of Account Validation

| Validation | Backend Behavior | Error Meaning |
|---|---|---|
| Request missing | Rejects request. | User did not provide account payload. |
| Code missing on create | Rejects request. | Account code is required. |
| Name missing on create | Rejects request. | Account name is required. |
| Account type missing | Rejects request. | Account must have a type. |
| Account group missing | Rejects request. | Account must have a group. |
| Duplicate code in company | Rejects request. | Chart code already exists for company. |
| Invalid account type | Rejects request. | Account type does not exist. |
| Invalid account group | Rejects request. | Account group does not exist. |
| Account type and group mismatch | Rejects request. | Selected type belongs to another group. |
| Parent account is self | Rejects request. | Prevents circular self-parenting. |
| Locked account update | Rejects request. | Locked accounts are protected. |
| Locked account delete | Rejects request. | Locked accounts are protected. |
| Empty code on update | Rejects request. | Code cannot be blank. |
| Empty name on update | Rejects request. | Name cannot be blank. |
| Empty ledger on update | Rejects request. | Ledger cannot be blank. |

### Report Validation

| Report | Required Inputs | Validation |
|---|---|---|
| Profit and Loss | `fromDate`, `toDate` | Both required; to date cannot be before from date. |
| Trial Balance | `fromDate`, `toDate` | Both required; to date cannot be before from date. |
| General Ledger | `fromDate`, `toDate` | Both required; to date cannot be before from date. |
| General Journal | Optional dates | If both dates exist, to date cannot be before from date. |
| Balance Sheet | `asOfDate` | Required. |
| Cash Flow | `fromDate`, `toDate` | Both required; to date cannot be before from date. |
| Monthly Cash Flow | `fromDate`, `toDate` | Both required; to date cannot be before from date. |

Frontend validation:

The backend supports these validations. The frontend should mirror them before sending requests to reduce failed submissions.

Database constraints:

- Journal entry date is non-null.
- Journal entry line journal reference is non-null.
- Journal entry line account reference is non-null.
- Chart account company name, code, name, type, group, bring-forward, ledger, locked, created timestamp, and updated timestamp are non-null.
- Chart account company and code combination is unique.
- Account group name is unique.
- Account type name is unique.
- Cash flow type name is unique.

---

## 8. Permissions

Permissions are documented in `permissions-matrix.md`.

### Chart of Accounts

| Permission | Meaning |
|---|---|
| `accounting.chart_of_accounts.view` | View chart of accounts. |
| `accounting.chart_of_accounts.create` | Create chart account. |
| `accounting.chart_of_accounts.update` | Update chart account. |
| `accounting.chart_of_accounts.delete` | Delete chart account. |
| `accounting.chart_of_accounts.lock` | Lock account. |
| `accounting.chart_of_accounts.configure_parent` | Configure account hierarchy. |
| `accounting.chart_of_accounts.configure_cash_flow_type` | Configure cash flow classification. |

### Bank Accounts

| Permission | Meaning |
|---|---|
| `accounting.bank_accounts.view` | View bank accounts. |
| `accounting.bank_accounts.create` | Create bank account. |
| `accounting.bank_accounts.update` | Update bank account. |
| `accounting.bank_accounts.delete` | Delete or deactivate bank account. |
| `accounting.bank_accounts.link_gl_account` | Link bank account to a chart account. |

### Journal Entries

| Permission | Meaning |
|---|---|
| `accounting.journal_entries.view` | Open journal entry form or view entries. |
| `accounting.journal_entries.create` | Create manual journal. |
| `accounting.journal_entries.post` | Post accounting-sensitive journal action. |
| `accounting.journal_entries.attach_files` | Attach files to journal if supported by frontend/backend. |

### General Journal

| Permission | Meaning |
|---|---|
| `accounting.general_journal.view` | View general journal. |
| `accounting.general_journal.export` | Export general journal. |
| `accounting.general_journal.print` | Print general journal. |
| `accounting.general_journal.view_entry` | View journal entry detail. |
| `accounting.general_journal.reverse` | Reverse journal entry if reversal is supported. |

### General Ledger

| Permission | Meaning |
|---|---|
| `accounting.general_ledger.view` | View general ledger summary. |
| `accounting.general_ledger.view_account` | View one account ledger. |
| `accounting.general_ledger.export` | Export general ledger. |
| `accounting.general_ledger.print` | Print general ledger. |
| `accounting.general_ledger.view_journal_entry` | Drill down to journal entry. |

### Reports

| Permission | Meaning |
|---|---|
| `accounting.trial_balance.view` | View trial balance. |
| `accounting.trial_balance.filter` | Filter trial balance. |
| `accounting.trial_balance.expand_account` | Expand account detail. |
| `accounting.trial_balance.export` | Export trial balance. |
| `accounting.trial_balance.print` | Print trial balance. |
| `accounting.trial_balance.open_ledger` | Open ledger from trial balance. |
| `accounting.balance_sheet.view` | View balance sheet. |
| `accounting.balance_sheet.filter` | Filter balance sheet. |
| `accounting.balance_sheet.export` | Export balance sheet. |
| `accounting.balance_sheet.print` | Print balance sheet. |
| `accounting.profit_loss.view` | View profit and loss. |
| `accounting.profit_loss.filter` | Filter profit and loss. |
| `accounting.profit_loss.export` | Export profit and loss. |
| `accounting.profit_loss.print` | Print profit and loss. |
| `accounting.cash_flow.view` | View accumulated cash flow. |
| `accounting.cash_flow.filter` | Filter cash flow. |
| `accounting.cash_flow.export` | Export cash flow. |
| `accounting.cash_flow.print` | Print cash flow. |
| `accounting.cash_flow_monthly.view` | View monthly cash flow. |
| `accounting.cash_flow_monthly.filter` | Filter monthly cash flow. |
| `accounting.cash_flow_monthly.export` | Export monthly cash flow. |
| `accounting.cash_flow_monthly.print` | Print monthly cash flow. |

Accounting-sensitive workflow permissions:

| Permission | Why It Matters |
|---|---|
| `loans.disbursements.post_journal` | Loan disbursement creates ledger entries. |
| `loans.repayments.post_journal` | Repayment creates ledger entries. |
| `expenses.records.post_journal` | Paid expense creates ledger entries. |
| `assets.records.post_journal` | Asset events can create ledger entries. |

Role behavior:

The source code confirms permission names in project documentation. Exact role-to-permission assignments should be read from RBAC seed data or administration screens.

---

## 9. Accounting Impact

The Accounting module stores and reports journal entries. It also receives generated journal entries from operational workflows.

### Manual Journal Impact

Manual journal:

- Debit selected debit accounts.
- Credit selected credit accounts.
- Total debit must equal total credit.
- Journal total must be greater than zero.

Example:

| Line | Account | Debit | Credit |
|---|---|---:|---:|
| 1 | Cash | 500,000 | 0 |
| 2 | Branch Equity | 0 | 500,000 |

Accounting meaning:

Cash increased and equity increased by the same amount.

### Loan Disbursement Impact

Implemented by:

`AccountingPostingService.postLoanDisbursement`

Journal reference pattern:

`LOAN-DISBURSEMENT-{disbursementId}`

Posting:

| Debit | Credit |
|---|---|
| Gross Loans - Principal (`1210`) | Source cash or bank account |

Accounting meaning:

The loan portfolio increases and the cash or bank source decreases.

### Loan Repayment Impact

Implemented by:

`AccountingPostingService.postLoanRepayment`

Journal reference pattern:

`LOAN-REPAYMENT-{repaymentId}`

Posting:

| Debit | Credit |
|---|---|
| Received cash or bank account | Gross Loans - Principal (`1210`) when principal is paid |
|  | Interest on Loans (`4010`) when interest is paid |
|  | Fee and Commission on Loans (`4020`) when fees are paid |
|  | Penalty on Loans (`4030`) when penalties are paid |

Accounting meaning:

Cash increases. The loan principal balance decreases and income accounts increase where interest, fees, or penalties are collected.

### Expense Payment Impact

Implemented by:

`AccountingPostingService.postExpensePayment`

Journal reference pattern:

`EXPENSE-{expenseId}`

Posting:

| Debit | Credit |
|---|---|
| Expense category mapped account | Expense cash or bank account |

Accounting meaning:

Expense increases and cash or bank balance decreases.

### Asset Acquisition Impact

Implemented by:

`AccountingPostingService.postAssetAcquisition`

Journal reference pattern:

`ASSET-ACQUISITION-{assetId}`

Posting for capitalized asset:

| Debit | Credit |
|---|---|
| Asset category asset account | Branch Equity (`3010`) for Opening Balance acquisitions |
| Asset category asset account | Offset account for purchased assets |

No journal:

Non-capitalized asset acquisition returns no accounting journal.

Accounting meaning:

Capitalized assets increase fixed assets. The credit side depends on whether the asset is an opening balance or a purchased asset.

### Asset Disposal Impact

Implemented by:

`AccountingPostingService.postAssetDisposal`

Journal reference pattern:

`ASSET-DISPOSAL-{disposalId}`

Posting:

| Debit | Credit |
|---|---|
| Proceeds account if sale amount exists | Fixed asset cost |
| Accumulated depreciation if present | Gain on Asset Disposal (`4520`) if gain exists |
| Loss on Asset Disposal (`5150`) if loss exists |  |

Accounting meaning:

The disposed asset cost is removed, accumulated depreciation is cleared, and gain or loss is recognized.

### Report Impact

Accounting reports do not create journal entries.

Reports summarize posted journal entries and journal lines.

---

## 10. API Documentation

All endpoints require authenticated access unless security configuration explicitly allows otherwise.

### Manual Journals

Create manual journal:

```http
POST /api/accounting/manual-journals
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

Response:

`ApiResponse<ManualJournalResponse>`

List manual journals:

```http
GET /api/accounting/manual-journals?fromDate=2026-07-01&toDate=2026-07-31&reference=MJ&page=0&size=10
```

Get one manual journal:

```http
GET /api/accounting/manual-journals/{id}
```

### Journal Entries

Create journal entry:

```http
POST /api/accounting/journal-entries
```

Notes:

This endpoint uses the same request, validation, and service implementation as manual journals.

List journal entries:

```http
GET /api/accounting/journal-entries?fromDate=2026-07-01&toDate=2026-07-31&reference=LOAN&page=0&size=10
```

Get one journal entry:

```http
GET /api/accounting/journal-entries/{id}
```

### Accounting Reports

General journal:

```http
GET /api/accounting/reports/general-journal
```

Supported query parameters:

- `fromDate`
- `toDate`
- `accountId`
- `reference`
- `sortBy`
- `sortDirection`
- `page`
- `size`

Supported `sortBy` values:

- `journalDate`
- `reference`
- `accountCode`
- `accountName`
- `debitAmount`
- `creditAmount`

General ledger:

```http
GET /api/accounting/reports/general-ledger?fromDate=2026-07-01&toDate=2026-07-31
```

Optional filters:

- `accountId`
- `accountGroup`
- `accountTypeId`

General ledger account summary:

```http
GET /api/accounting/reports/general-ledger/accounts?fromDate=2026-07-01&toDate=2026-07-31
```

General ledger account detail:

```http
GET /api/accounting/reports/general-ledger/accounts/{accountId}?fromDate=2026-07-01&toDate=2026-07-31
```

Trial balance:

```http
GET /api/accounting/reports/trial-balance?fromDate=2026-07-01&toDate=2026-07-31
```

Balance sheet:

```http
GET /api/accounting/reports/balance-sheet?asOfDate=2026-07-31
```

Profit and loss:

```http
GET /api/accounting/reports/profit-loss?fromDate=2026-07-01&toDate=2026-07-31
```

Cash flow:

```http
GET /api/accounting/reports/cash-flow?fromDate=2026-07-01&toDate=2026-07-31
```

Monthly cash flow:

```http
GET /api/accounting/reports/cash-flow-monthly?fromDate=2026-01-01&toDate=2026-12-31
```

### Chart of Accounts

Create chart account:

```http
POST /api/chart-of-accounts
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

List chart accounts:

```http
GET /api/chart-of-accounts?companyName=Great%20Company%20Admin&page=0&size=10
```

Get chart account:

```http
GET /api/chart-of-accounts/{id}
```

Get chart account by code:

```http
GET /api/chart-of-accounts/code/{code}?companyName=Great%20Company%20Admin
```

Update chart account:

```http
PUT /api/chart-of-accounts/{id}
```

Delete chart account:

```http
DELETE /api/chart-of-accounts/{id}
```

### Lookup Endpoints

Account groups:

```http
GET /api/account-groups
GET /api/account-groups/{id}
POST /api/account-groups
PUT /api/account-groups/{id}
DELETE /api/account-groups/{id}
```

Account types:

```http
GET /api/account-types
GET /api/account-types?groupId=1
GET /api/account-types/{id}
```

Cash flow types:

```http
GET /api/cash-flow-types
GET /api/cash-flow-types/{id}
POST /api/cash-flow-types
PUT /api/cash-flow-types/{id}
DELETE /api/cash-flow-types/{id}
```

Common errors:

| Error | Meaning |
|---|---|
| `Journal date is required` | Manual journal has no journal date. |
| `Manual journal must have at least two lines` | Journal does not meet double-entry minimum. |
| `Total debit must equal total credit` | Journal is not balanced. |
| `Journal total must be greater than zero` | Journal has no value. |
| `Chart of account not found` | Account ID or code does not exist. |
| `Chart of account code already exists for this company` | Duplicate account code. |
| `Locked chart of account cannot be updated` | Protected account cannot be changed. |
| `To date cannot be before from date` | Invalid report date range. |

---

## 11. AI Tool Mapping

AI tools should model business capabilities, not low-level storage access.

| AI Tool | Use When | Inputs | Output |
|---|---|---|---|
| `searchChartAccounts()` | User searches accounts by company, code, or name. | companyName, page, size, search term if supported | Chart account list |
| `getChartAccount()` | User asks for one account by ID. | accountId | Chart account detail |
| `getChartAccountByCode()` | User knows account code. | companyName, code | Chart account detail |
| `createChartAccount()` | User wants to add an account. | code, name, group, type, parent, cash flow type | Created chart account |
| `updateChartAccount()` | User wants to edit an unlocked account. | accountId, fields | Updated chart account |
| `deleteChartAccount()` | User wants to remove an unlocked account. | accountId | Deletion result |
| `createManualJournal()` | User wants to post an adjustment or opening journal. | journalDate, reference, description, lines | Manual journal response |
| `listJournalEntries()` | User wants journal entry records. | date filters, reference, page, size | Journal entry page |
| `getJournalEntry()` | User wants one journal entry. | journalEntryId | Journal entry detail |
| `getGeneralJournal()` | User wants transaction register. | date filters, account, reference, sorting, page, size | General journal page |
| `getGeneralLedger()` | User wants account activity over a period. | fromDate, toDate, account/group/type filters | General ledger report |
| `getGeneralLedgerAccount()` | User wants one account ledger. | accountId, fromDate, toDate | Account ledger detail |
| `getTrialBalance()` | User asks whether accounts balance. | fromDate, toDate | Trial balance report |
| `getBalanceSheet()` | User asks financial position as of a date. | asOfDate | Balance sheet report |
| `getProfitLoss()` | User asks financial performance over time. | fromDate, toDate | Profit/loss report |
| `getCashFlow()` | User asks cash movement over time. | fromDate, toDate | Cash flow report |
| `getMonthlyCashFlow()` | User asks cash flow by month. | fromDate, toDate | Monthly cash flow report |
| `explainJournalSource()` | User asks why a journal exists. | journal reference, journal detail | Business explanation |
| `validateJournalBalance()` | User drafts a manual journal and wants validation. | journal lines | Balance validation result |
| `explainAccountingReport()` | User asks for report interpretation. | report type, response data | Narrative explanation |

Tool usage rules:

- Use `searchChartAccounts()` before posting manual journals if the user gives account names instead of IDs.
- Use `getChartAccountByCode()` when the user provides account code such as `1010` or `4010`.
- Use `createManualJournal()` only after debit and credit totals are balanced.
- Use `getGeneralJournal()` when the user asks "show all postings" or "show journal lines".
- Use `getGeneralLedger()` when the user asks "show activity for cash" or "what happened to account X".
- Use `getTrialBalance()` when the user asks "do books balance".
- Use `getBalanceSheet()` when the user asks "what do we own and owe".
- Use `getProfitLoss()` when the user asks "did we make profit".
- Use `getCashFlow()` when the user asks "where did cash move".
- Use `explainJournalSource()` when journal reference starts with `LOAN-DISBURSEMENT`, `LOAN-REPAYMENT`, `EXPENSE`, `ASSET-ACQUISITION`, or `ASSET-DISPOSAL`.

---

## 12. Navigation

Frontend routes from permission documentation:

| Screen | Route |
|---|---|
| Chart of Accounts | `/dashboard/accounting/chart-of-accounts` |
| Bank Accounts | `/dashboard/accounting/bank-accounts` |
| Journal Entry Form | `/dashboard/accounting/journal-entry` |
| Add Manual Journal | `/dashboard/accounting/manual-journals/add` |
| Manual Journals | `/dashboard/accounting/manual-journals` |
| General Journal | `/dashboard/accounting/general-journal` |
| General Ledger | `/dashboard/accounting/general-ledger` |
| General Ledger Account Detail | `/dashboard/accounting/general-ledger/:accountId` |
| Trial Balance | `/dashboard/accounting/trial-balance` |
| Balance Sheet | `/dashboard/accounting/balance-sheet` |
| Profit and Loss | `/dashboard/accounting/profit-loss` |
| Cash Flow | `/dashboard/accounting/cash-flow` |
| Monthly Cash Flow | `/dashboard/accounting/cash-flow-monthly` |

Navigation context:

If user says:

Open chart of accounts.

Navigate:

`/dashboard/accounting/chart-of-accounts`

If user says:

Post a journal.

Navigate:

`/dashboard/accounting/journal-entry`

If user says:

Show all journal postings.

Navigate:

`/dashboard/accounting/general-journal`

If user says:

Open cash ledger.

Navigate:

`/dashboard/accounting/general-ledger/:accountId`

If user says:

Show financial position.

Navigate:

`/dashboard/accounting/balance-sheet`

If user says:

Show profit.

Navigate:

`/dashboard/accounting/profit-loss`

---

## 13. Example User Questions

1. Show the chart of accounts.
2. Find account code 1010.
3. What is the cash account?
4. Create a new expense account.
5. Why can't I update this locked account?
6. Why can't I delete this chart account?
7. What does account group mean?
8. What does account type mean?
9. Which accounts affect cash flow?
10. Add a manual journal.
11. Post an opening balance journal.
12. Why must debit equal credit?
13. What is wrong with this journal?
14. Why was my journal rejected?
15. Show manual journals for July.
16. Show journal entry MJ-OPENING-001.
17. Show all journal entries for this month.
18. Show all loan disbursement journals.
19. Show all loan repayment journals.
20. Why was this loan disbursement journal created?
21. Explain journal entry 12.
22. Show general journal for July.
23. Show all postings for account 1010.
24. Sort general journal by account code.
25. Show general ledger for cash.
26. Show opening balance for cash.
27. Show closing balance for cash.
28. What changed in the loan portfolio account?
29. Show general ledger summary.
30. Show ledger for Revenue accounts.
31. Show trial balance for July.
32. Are the books balanced?
33. Why is trial balance unbalanced?
34. Show balance sheet as of July 31.
35. What are total assets?
36. What are total liabilities?
37. What is current period earnings?
38. Show profit and loss for July.
39. Did we make profit this month?
40. Why did profit decrease?
41. Show revenue breakdown.
42. Show expense breakdown.
43. Show cash flow for July.
44. Show monthly cash flow for 2026.
45. What is previous cash balance?
46. What is closing cash balance?
47. Which event posted this expense journal?
48. Which accounts are used for loan repayments?
49. Which accounts are used for asset disposal?
50. What accounting entry is created when a loan is disbursed?
51. What accounting entry is created when a repayment is received?
52. What accounting entry is created when an expense is paid?
53. What accounting entry is created when an asset is acquired?
54. What accounting entry is created when an asset is disposed?
55. Can I reverse a journal entry?
56. Can I attach files to a journal?
57. Which permissions are needed to post journals?
58. Which screen opens the general ledger?
59. Which report should I use to see cash movement?
60. Which report should I use to see profit?

---

## 14. AI Reasoning Guide

### Request Classification

| User Intent | AI Should Use |
|---|---|
| Add or modify accounts | Chart of account tools and endpoints |
| Enter accounting adjustment | Manual journal tools |
| Browse postings | General journal |
| Inspect one account activity | General ledger |
| Verify accounting balance | Trial balance |
| Explain assets, liabilities, equity | Balance sheet |
| Explain revenue, expenses, profit | Profit and loss |
| Explain receipts and payments | Cash flow |
| Explain generated transaction | Journal reference and source workflow |

### AI Explanation Rules

If user asks:

Why is my manual journal failing?

AI should:

1. Check journal date exists.
2. Check at least two lines exist.
3. Check every line has account.
4. Check no line has negative amount.
5. Check no line has both debit and credit.
6. Check no line is zero on both sides.
7. Compare total debit and total credit.
8. Explain the exact failed rule.

If user asks:

Why did this journal get created?

AI should:

1. Retrieve journal detail.
2. Read journal reference.
3. Map reference prefix to source workflow.
4. Explain debit and credit accounts.
5. Explain business meaning.
6. Link the related business module if available.

If user asks:

Which report should I use?

AI should:

1. Identify the business question.
2. Map the question to the correct report.
3. Ask for missing date range or as-of date.
4. Retrieve report.
5. Explain result in business language.

If user asks:

Are the books balanced?

AI should:

1. Ask for from date and to date if missing.
2. Retrieve trial balance.
3. Compare total debit and total credit using response fields.
4. If balanced, state that the trial balance difference is zero.
5. If not balanced, state the difference and suggest reviewing journals in the period.

If user asks:

Why is profit negative?

AI should:

1. Retrieve profit and loss for the selected period.
2. Compare total revenue and total expenses.
3. Identify largest revenue and expense account lines from response sections.
4. Explain whether low revenue, high expenses, or both caused the loss.
5. Mention that the report summarizes posted journal entries and does not create entries itself.

If user asks:

Why is cash lower?

AI should:

1. Retrieve cash flow for the selected period.
2. Compare total receipts and total payments.
3. Review cash flow sections.
4. Explain the largest payment categories where available.
5. Compare previous balance, net cash flow, and closing balance.

### AI Response Templates

Borrowed format for consistent finance answers:

Accounting Report Summary:

```text
Report:
Period:
Main Result:
Key Totals:
Interpretation:
Recommended Drilldown:
Available Actions:
```

Journal Explanation:

```text
Journal:
Date:
Reference:
Source:
Debit Lines:
Credit Lines:
Business Meaning:
Related Module:
```

Manual Journal Validation:

```text
Status:
Total Debit:
Total Credit:
Difference:
Invalid Lines:
Required Fix:
```

Chart Account Summary:

```text
Account:
Code:
Group:
Type:
Parent:
Cash Flow Type:
Locked:
Available Actions:
```

### Dataset Generation Pattern

User:

Show the cash ledger for July.

AI reasoning:

```text
Identify report type
Use General Ledger
Ask or use fromDate and toDate
Resolve cash account if needed
Call getGeneralLedgerAccount()
Summarize opening balance, debits, credits, closing balance
Return route to general ledger account detail
```

Expected AI response:

```text
The cash ledger for July shows opening balance, period debits, period credits, and closing balance. Use the General Ledger account detail view for the full transaction list.
```

User:

Why was `LOAN-REPAYMENT-15` posted?

AI reasoning:

```text
Retrieve journal entry by reference or general journal filter
Recognize LOAN-REPAYMENT prefix
Explain repayment accounting
Debit received cash or bank account
Credit principal, interest, fees, or penalties depending on paid components
```

Expected AI response:

```text
This journal was generated from a loan repayment. It debits the received cash or bank account and credits the loan principal and income accounts according to the repayment allocation.
```

---

## 15. Related Modules

| Module | Relationship |
|---|---|
| Borrowers | Borrowers are linked to loans that generate accounting events after disbursement and repayment. |
| Loan Products | Products define loan behavior that later affects disbursement and repayment accounting. |
| Loan Applications | Approved and disbursed loans create accounting events. |
| Loan Approval | Approval prepares a loan for disbursement; approval itself does not create posting in confirmed accounting service. |
| Loan Disbursement | Disbursement posts Gross Loans Principal debit and cash or bank credit. |
| Repayments | Repayments post cash debit and principal/income credits. |
| Expenses | Paid expenses post expense debit and cash/bank credit. |
| Assets | Capitalized acquisitions and disposals can post accounting entries. |
| Journal Entries | Detailed module for journal entry behavior. |
| Trial Balance | Report derived from journal entry lines. |
| Balance Sheet | Report derived from journal entry lines and current period earnings. |
| Cash Flow | Report derived from journal activity and cash flow classifications. |
| Profit and Loss | Report derived from revenue and expense journal lines. |
| User Roles | Controls who can view, create, post, export, print, or reverse accounting records. |
| Settings | Lookup and seed data support accounting classifications. |

---

## 16. Keywords

Accounting:

accounting, accounts, books, ledger, financial records, finance ledger, double entry, bookkeeping, accounting module.

Chart of Accounts:

chart of accounts, account, GL account, general ledger account, account code, account name, account group, account type, parent account, locked account.

Journal:

journal, journal entry, manual journal, generated journal, posting, debit, credit, balanced entry, accounting adjustment, opening balance, transaction reference.

Reports:

general journal, general ledger, trial balance, balance sheet, profit and loss, profit/loss, income statement, cash flow, monthly cash flow, financial statement.

Loan accounting:

loan disbursement journal, repayment journal, gross loans principal, interest income, fee income, penalty income, source bank account, received account.

Expense accounting:

expense posting, paid expense, expense account, cash account, bank account, expense category mapping.

Asset accounting:

asset acquisition, capitalized asset, opening balance asset, asset disposal, accumulated depreciation, gain on disposal, loss on disposal, proceeds account.

Synonyms:

| Internal Term | User Synonyms |
|---|---|
| Chart of Accounts | account list, GL setup, ledger accounts, accounting codes |
| Journal Entry | posting, transaction, accounting record, double-entry record |
| Debit | debit side, money in for asset, expense increase |
| Credit | credit side, money out for asset, income increase |
| General Ledger | account statement, ledger detail, account movement |
| Trial Balance | books balance, debit credit check, accounting check |
| Balance Sheet | financial position, assets and liabilities, statement of position |
| Profit and Loss | income statement, profit report, loss report, performance report |
| Cash Flow | cash movement, receipts and payments, money movement |

---

## 17. FAQs

Q: What is the Accounting module?

A: It is the ledger layer that stores journal entries, chart accounts, and financial report outputs.

Q: Does every business action create a journal?

A: No. Confirmed generated journals include loan disbursement, loan repayment, paid expense, capitalized asset acquisition, and asset disposal.

Q: Does loan approval create a journal?

A: Not in the confirmed accounting posting service. Loan disbursement creates the loan accounting entry.

Q: Can a manual journal be unbalanced?

A: No. The backend rejects manual journals unless total debit equals total credit.

Q: Can a journal line have both debit and credit?

A: No. Each journal line must have only one side populated.

Q: Can a journal line have zero debit and zero credit?

A: No. The backend rejects zero-value lines.

Q: What is the difference between manual journal and journal entry endpoints?

A: Both controllers use the same `ManualJournalService` and the same create/list/detail behavior.

Q: What report tells me whether books balance?

A: Trial Balance.

Q: What report shows one account's activity?

A: General Ledger.

Q: What report shows all transaction lines?

A: General Journal.

Q: What report shows assets, liabilities, and equity?

A: Balance Sheet.

Q: What report shows revenue and expenses?

A: Profit and Loss.

Q: What report shows cash movement?

A: Cash Flow.

Q: Why does balance sheet include current period earnings?

A: The backend calculates profit/loss up to the as-of date and appends it to equity so unclosed earnings are reflected.

Q: Can locked chart accounts be changed?

A: No. Locked chart accounts cannot be updated or deleted.

Q: Why does account type need to match account group?

A: The backend validates that the selected account type belongs to the selected account group.

Q: What happens when a non-capitalized asset is acquired?

A: The accounting posting service returns no journal.

Q: What happens when an expense category has no account mapping?

A: Expense posting fails because the backend cannot determine which expense account to debit.

Q: What are `1210`, `4010`, `4020`, and `4030`?

A: They are seeded chart account codes used by generated loan postings: gross loans principal, interest on loans, fee and commission on loans, and penalty on loans.

---

## 18. Common Errors

### Error: Total debit must equal total credit

Cause:

The journal is not balanced.

Resolution:

Adjust debit or credit lines so both totals are equal.

AI response:

Tell the user the debit total, credit total, and difference if the draft values are available.

### Error: Journal total must be greater than zero

Cause:

The journal has no positive debit or credit amount.

Resolution:

Enter at least one debit and one credit amount with a value greater than zero.

### Error: Journal line cannot have both debit and credit amounts

Cause:

The same journal line contains values on both sides.

Resolution:

Split the entry into separate debit and credit lines.

### Error: Journal line must have a debit or credit amount

Cause:

The line has no value.

Resolution:

Enter either a debit amount or credit amount.

### Error: Debit and credit amounts cannot be negative

Cause:

A negative amount was submitted.

Resolution:

Use positive amounts and select the correct debit or credit side.

### Error: Chart of account not found

Cause:

The submitted account ID or code does not exist.

Resolution:

Search chart of accounts and choose a valid account.

### Error: Chart of account code already exists for this company

Cause:

Another account already uses the same code under the same company name.

Resolution:

Use a unique account code or update the existing account.

### Error: Account type does not belong to the selected account group

Cause:

The selected account type is assigned to another group.

Resolution:

Choose an account type that belongs to the selected account group.

### Error: Chart of account cannot be its own parent

Cause:

The account was selected as its own parent.

Resolution:

Choose another parent account or leave parent blank.

### Error: Locked chart of account cannot be updated

Cause:

The account is protected.

Resolution:

Do not edit the locked account. Create a new account if business rules allow.

### Error: Locked chart of account cannot be deleted

Cause:

The account is protected.

Resolution:

Keep the account. Use account status or alternative configuration if available.

### Error: To date cannot be before from date

Cause:

The report date range is invalid.

Resolution:

Use a to date on or after the from date.

### Error: Expense category is not mapped to a chart of account

Cause:

The expense category has no expense account mapping.

Resolution:

Configure the expense category account mapping before posting payment.

### Error: Offset account is required for purchased assets

Cause:

A capitalized purchased asset has no offset account.

Resolution:

Select the cash, bank, payable, or other offset account used to acquire the asset.

### Error: Proceeds account is required when disposal sale amount is greater than zero

Cause:

Asset disposal includes sale proceeds but no proceeds account.

Resolution:

Select the account receiving disposal proceeds.

---

## 19. Developer Notes

### Implementation Notes

- `ManualJournalController` exposes `/api/accounting/manual-journals`.
- `JournalEntryController` exposes `/api/accounting/journal-entries`.
- Both controllers delegate to `ManualJournalService`.
- `ManualJournalServiceImpl` validates manual journals before saving.
- `JournalEntry` cascades journal lines with orphan removal.
- `AccountingPostingService` centralizes generated accounting postings.
- `AccountingReportServiceImpl` is read-only and calculates reports from journal line projections.
- General journal pagination is performed after retrieving and sorting response rows.
- General ledger calculates opening balances before `fromDate`.
- General ledger running balance uses signed debit-minus-credit movement.
- Balance sheet appends current period earnings into equity.
- Cash flow monthly iterates month by month and includes months with no activity.
- `ChartOfAccountServiceImpl` protects locked accounts from update and delete.
- `ChartOfAccount.DEFAULT_COMPANY_NAME` is `Great Company Admin`.

### Business Events

| Event | Source | Accounting Result |
|---|---|---|
| Chart Account Created | Chart of Accounts | Account becomes available for posting. |
| Chart Account Updated | Chart of Accounts | Account metadata/classification changes if unlocked. |
| Chart Account Deleted | Chart of Accounts | Account removed if unlocked and deletion succeeds. |
| Manual Journal Created | Manual Journal | Balanced journal entry is saved. |
| Loan Disbursed | Loan Disbursement | Loan principal debit and cash/bank credit posted. |
| Loan Repayment Received | Repayment | Cash/bank debit and principal/income credits posted. |
| Expense Paid | Expenses | Expense debit and cash/bank credit posted. |
| Asset Acquired | Assets | Capitalized asset journal posted when applicable. |
| Asset Disposed | Assets | Disposal journal posted with cost, depreciation, proceeds, gain/loss. |
| Report Generated | Accounting Reports | No journal created; report summarizes existing postings. |

Business Event Confidence:

High for events implemented in `AccountingPostingService`, `ManualJournalServiceImpl`, and `ChartOfAccountServiceImpl`.

Medium for UI-only events such as export, print, attach files, or reverse where permission names exist but backend workflow was not confirmed in inspected accounting controllers.

### AI Service Boundary

The AI should not bypass backend business services.

Use:

- `ManualJournalService` for manual journal creation and retrieval.
- `AccountingReportService` for accounting reports.
- `AccountingPostingService` only as a conceptual source of generated postings; operational modules should trigger it through their normal workflows.
- `ChartOfAccountService` for chart account operations.

Do not:

- Invent ledger entries that were not returned by the backend.
- Claim reversal is implemented unless an implemented endpoint is confirmed.
- Tell users to directly modify ledger storage.
- Treat report generation as an accounting posting event.

### Sample Records

Chart Account Example:

| Field | Value |
|---|---|
| Code | `1010` |
| Name | `Cash` |
| Group | `Assets` |
| Type | `Cash and Bank` |
| Ledger | `View` |
| Locked | `false` |

Manual Journal Example:

| Field | Value |
|---|---|
| Journal Date | `2026-07-05` |
| Reference | `MJ-OPENING-001` |
| Description | `Opening adjustment` |
| Total Debit | `500000` |
| Total Credit | `500000` |

Generated Journal Example:

| Field | Value |
|---|---|
| Reference | `LOAN-REPAYMENT-15` |
| Source | Loan Repayment |
| Debit | Received cash or bank account |
| Credit | Principal, interest, fees, or penalties |

### AI Data Quality Guidance

When generating datasets:

- Include valid balanced manual journals.
- Include invalid unbalanced journals.
- Include locked account update failures.
- Include duplicate account code failures.
- Include report questions with missing dates.
- Include report questions with invalid date ranges.
- Include generated posting explanations from journal references.
- Include user language variations such as books, GL, ledger, statement, profit, loss, cash movement, and postings.

---

## 20. Future Improvements

Future Feature:

Dedicated journal reversal endpoint with reversal reason, reversal date, created-by user, and immutable link to the original journal.

Future Feature:

Accounting period close workflow to prevent backdated postings after month-end close.

Future Feature:

Draft, review, approve, and post lifecycle for manual journals.

Future Feature:

Journal attachments with evidence files and audit trail.

Future Feature:

Recurring journal templates.

Future Feature:

Automated suspense account monitoring for incomplete mappings.

Future Feature:

Advanced audit trail for chart account changes.

Future Feature:

Multi-branch or multi-company ledger isolation rules if required by business operations.

Future Feature:

Report export endpoints if not already handled by frontend.

Future Feature:

AI-generated accounting explanations attached to report responses for finance managers.
