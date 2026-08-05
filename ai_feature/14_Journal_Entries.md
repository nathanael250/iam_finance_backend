# Journal Entries

Knowledge Object Metadata:

| Field | Value |
|---|---|
| Knowledge Object | Journal Entries |
| Module Number | 14 |
| Version | 1.0 |
| Status | Implemented |
| AI Ready | Yes |
| Dataset Ready | Yes |
| RAG Ready | Yes |
| Business Owner | Finance Team |
| Technical Owner | Backend Engineering Team |
| Primary Backend Package | `org.example.iam_charity_backend.accounting` |
| Primary Business Service | `ManualJournalService` |
| Last Updated | 2026-08-04 |

AI Confidence:

High.

Reason:

Journal entry creation, listing, detail retrieval, entity fields, validation rules, response fields, and API endpoints are implemented directly in the inspected Spring Boot backend.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/accounting/controller/JournalEntryController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/controller/ManualJournalController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/ManualJournalServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/accounting/entity/JournalEntry.java`
- `src/main/java/org/example/iam_charity_backend/accounting/entity/JournalEntryLine.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/request/CreateManualJournalRequest.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/request/ManualJournalLineRequest.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/ManualJournalResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/ManualJournalLineResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingPostingService.java`
- `api-doc.md`
- `permissions-matrix.md`

---

## 1. Overview

Journal Entries are the core accounting records in the finance system.

They record debit and credit movements against chart of accounts.

Business objective:

Journal Entries preserve the double-entry accounting history needed for ledgers, trial balance, balance sheet, profit/loss, and cash flow reports.

Why this module exists:

Every financial transaction must be traceable, balanced, and classified against chart accounts. This module provides the record structure and APIs for creating and retrieving those accounting transactions.

How it fits into the finance system:

```mermaid
flowchart TD
    A[Manual User Entry] --> C[Journal Entry]
    B[Generated Business Workflow] --> C
    C --> D[Journal Lines]
    D --> E[General Journal]
    D --> F[General Ledger]
    D --> G[Financial Reports]
```

Implemented scope:

- Create manual journal entries.
- Create journal entries through `/api/accounting/journal-entries`.
- List journal entries with optional date/reference filters.
- Retrieve one journal entry with its lines.
- Validate debit/credit balancing.
- Support generated entries from business workflows through `AccountingPostingService`.

Important naming note:

The backend exposes both Manual Journal endpoints and Journal Entry endpoints. Both controllers use the same `ManualJournalService` implementation and the same request/response structures.

---

## 2. Business Concepts

Journal Entry:

The header record for an accounting transaction. It contains journal date, reference, description, creator, created timestamp, and journal lines.

Journal Entry Line:

One debit or credit amount posted to a chart account.

Manual Journal:

A journal entered by a user through the accounting UI or API. It can be used for opening balances, corrections, adjustments, and finance-only postings.

Generated Journal:

A journal created automatically by a business workflow such as loan disbursement, repayment, expense payment, asset acquisition, or asset disposal.

Journal Date:

The accounting date used for reporting. It determines which period the journal affects.

Reference:

A traceable identifier for the journal. Generated postings use patterns such as `LOAN-DISBURSEMENT-{id}`, `LOAN-REPAYMENT-{id}`, `EXPENSE-{id}`, `ASSET-ACQUISITION-{id}`, and `ASSET-DISPOSAL-{id}`.

Description:

Narrative explaining why the journal exists.

Created By:

The user associated with creating or triggering the journal.

Debit:

The debit side of an accounting line.

Credit:

The credit side of an accounting line.

Double-Entry Accounting:

The rule that every valid journal must have equal total debits and credits.

Balanced Journal:

A journal where total debit equals total credit and the total is greater than zero.

Chart Account:

The account affected by a journal line, such as Cash, Gross Loans Principal, Interest on Loans, or Expense account.

Posting:

The act of saving a journal entry into the ledger.

General Journal:

The report-style view of all journal lines.

General Ledger:

The account-by-account view of journal movements.

---

## 3. Database Mapping

AI usage rule:

The AI assistant must not instruct users to write database queries. It should use backend services, endpoints, and trusted response objects.

Backend Business Service:

| Service | Responsibility |
|---|---|
| `ManualJournalService` | Creates and retrieves journal entries from manual/journal endpoints. |
| `ManualJournalServiceImpl` | Implements validation, account lookup, optional user lookup, saving, filtering, and detail retrieval. |
| `AccountingPostingService` | Creates generated journal entries from business workflows. |

Trusted Data Providers:

| Data Need | Use This Provider | Trusted Response |
|---|---|---|
| Create manual journal | `POST /api/accounting/manual-journals` | `ManualJournalResponse` |
| Create journal entry | `POST /api/accounting/journal-entries` | `ManualJournalResponse` |
| List manual journals | `GET /api/accounting/manual-journals` | `PageResponse<ManualJournalResponse>` |
| List journal entries | `GET /api/accounting/journal-entries` | `PageResponse<ManualJournalResponse>` |
| Get one manual journal | `GET /api/accounting/manual-journals/{id}` | `ManualJournalResponse` |
| Get one journal entry | `GET /api/accounting/journal-entries/{id}` | `ManualJournalResponse` |
| Browse all journal lines | `GET /api/accounting/reports/general-journal` | `PageResponse<GeneralJournalLineResponse>` |

Primary tables:

| Table | Purpose |
|---|---|
| `journal_entries` | Stores journal headers. |
| `journal_entry_lines` | Stores debit and credit lines. |
| `chart_of_accounts` | Stores accounts used by journal lines. |
| `users` | Stores optional creator reference. |

Relationships:

| Relationship | Meaning |
|---|---|
| Journal Entry to Lines | One journal entry has many journal lines. |
| Journal Line to Chart Account | Each line affects one chart account. |
| Journal Entry to User | Journal may reference the creator. |

AI Knowledge Relationship Map:

```mermaid
flowchart TD
    A[User or Workflow] --> B[Journal Entry]
    B --> C[Journal Entry Line]
    D[Chart Account] --> C
    E[Created By User] --> B
    C --> F[Reports]
```

---

## 4. Entity Fields

### JournalEntry

Table:

`journal_entries`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `12` |
| `journalDate` | `journal_date` | LocalDate | Yes | No | None | Posting date. | Required when creating manual/journal entry. | `2026-07-05` |
| `reference` | `reference` | String | No | Yes | None | Business reference. | Blank values are trimmed to null. | `MJ-OPENING-001` |
| `description` | `description` | String | No | Yes | None | Journal narrative. | Blank values are trimmed to null. | `Opening adjustment` |
| `createdBy` | `created_by` | User | No | Yes | None | User who created or triggered entry. | Optional; if provided, user must exist. | `Admin` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | Set before persistence. | `2026-07-05T18:05:44` |
| `lines` | Not direct column | List | Yes | No | Empty list | Journal lines. | Create request requires at least two lines. | Debit cash, credit equity |

### JournalEntryLine

Table:

`journal_entry_lines`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `31` |
| `journalEntry` | `journal_entry_id` | JournalEntry | Yes | No | None | Parent journal. | Required. | `12` |
| `account` | `account_id` | ChartOfAccount | Yes | No | None | Affected chart account. | Required; must exist. | `1010 Cash` |
| `debitAmount` | `debit_amount` | BigDecimal | No | Yes | `0.00` | Debit amount. | Cannot be negative; cannot coexist with credit on same line. | `500000.00` |
| `creditAmount` | `credit_amount` | BigDecimal | No | Yes | `0.00` | Credit amount. | Cannot be negative; cannot coexist with debit on same line. | `0.00` |
| `description` | `description` | String | No | Yes | None | Line narrative. | Blank values are trimmed to null. | `Debit cash account` |

### CreateManualJournalRequest

| Field | Type | Required | Description | Example |
|---|---:|---|---|---|
| `journalDate` | LocalDate | Yes | Posting date. | `2026-07-05` |
| `reference` | String | No | Journal reference. | `MJ-OPENING-001` |
| `description` | String | No | Header description. | `Opening adjustment` |
| `createdById` | Long | No | User ID associated with journal. | `1` |
| `lines` | List | Yes | Journal lines. | Two or more lines |

### ManualJournalLineRequest

| Field | Type | Required | Description | Example |
|---|---:|---|---|---|
| `accountId` | Long | Yes | Chart account ID. | `10` |
| `debitAmount` | BigDecimal | Conditional | Debit amount if this is a debit line. | `500000` |
| `creditAmount` | BigDecimal | Conditional | Credit amount if this is a credit line. | `0` |
| `description` | String | No | Line explanation. | `Debit cash account` |

### ManualJournalResponse

| Field | Type | Description |
|---|---:|---|
| `id` | Long | Journal entry ID. |
| `journalDate` | LocalDate | Posting date. |
| `reference` | String | Journal reference. |
| `description` | String | Header narrative. |
| `createdById` | Long | Creator user ID. |
| `createdByName` | String | Creator display name. |
| `totalDebit` | BigDecimal | Sum of debit lines. |
| `totalCredit` | BigDecimal | Sum of credit lines. |
| `createdAt` | LocalDateTime | Creation timestamp. |
| `lines` | List | Journal lines with account code, account name, debit, credit, and description. |

---

## 5. Business Workflow

### Workflow 1: Create manual journal entry

```mermaid
flowchart TD
    A[User prepares journal] --> B[Enter journal date]
    B --> C[Enter reference and description]
    C --> D[Add journal lines]
    D --> E[Backend validates request]
    E --> F[Backend validates each account]
    F --> G[Backend totals debit and credit]
    G --> H{Debit equals credit?}
    H -- No --> I[Reject journal]
    H -- Yes --> J[Save journal entry]
    J --> K[Save journal lines]
    K --> L[Return ManualJournalResponse]
```

Expected Result:

The journal is saved only if it is valid and balanced.

### Workflow 2: List journal entries

```mermaid
flowchart TD
    A[User opens journal list] --> B[Optional filters]
    B --> C[fromDate]
    B --> D[toDate]
    B --> E[reference]
    B --> F[page and size]
    C --> G[Validate date range if both dates exist]
    D --> G
    E --> H[Find filtered journal entries]
    F --> H
    G --> H
    H --> I[Load lines for each returned entry]
    I --> J[Return paged response]
```

Expected Result:

The user receives a paginated list of journal entries with their lines.

### Workflow 3: Get journal entry detail

```mermaid
flowchart TD
    A[User selects journal] --> B[API receives journal ID]
    B --> C[Find journal with lines]
    C --> D{Found?}
    D -- No --> E[Return not found]
    D -- Yes --> F[Map to response]
    F --> G[Return journal detail]
```

Expected Result:

The user can inspect header fields, totals, account lines, debit amounts, and credit amounts.

### Workflow 4: Generated journal from business workflow

```mermaid
flowchart TD
    A[Business Event] --> B[AccountingPostingService]
    B --> C[Create JournalEntry]
    C --> D[Add debit lines]
    C --> E[Add credit lines]
    D --> F[Save journal]
    E --> F
    F --> G[Journal visible in reports]
```

Expected Result:

Operational modules create accounting entries without the user manually entering debit and credit lines.

---

## 6. Business Rules

### Implemented Rules

1. Journal request is required.
2. Journal date is required.
3. A journal must have at least two lines.
4. Every journal line is required.
5. Every journal line requires `accountId`.
6. `accountId` must reference an existing chart account.
7. Debit amount defaults to zero when not provided.
8. Credit amount defaults to zero when not provided.
9. Debit amount cannot be negative.
10. Credit amount cannot be negative.
11. A journal line must have either debit or credit amount.
12. A journal line cannot have both debit and credit amount.
13. Total debit must equal total credit.
14. Journal total must be greater than zero.
15. Blank reference is stored as null.
16. Blank description is stored as null.
17. Blank line description is stored as null.
18. `createdById` is optional.
19. If `createdById` is supplied, the user must exist.
20. Listing supports optional `fromDate`, `toDate`, and `reference`.
21. Listing rejects date range when `toDate` is before `fromDate`.
22. Page number is normalized to zero or greater.
23. Page size is normalized to one or greater.
24. Detail retrieval requires an existing journal entry ID.
25. Journal entry lines are saved through the parent journal entry.

### Decision Rules

IF journal date is missing

THEN reject the journal.

IF fewer than two lines are supplied

THEN reject the journal.

IF a line has no account

THEN reject the journal.

IF a line has negative debit or credit

THEN reject the journal.

IF a line has debit and credit together

THEN reject the journal.

IF a line has no debit and no credit

THEN reject the journal.

IF total debit differs from total credit

THEN reject the journal.

IF total debit equals total credit but both are zero

THEN reject the journal.

IF `createdById` is present but not found

THEN reject the journal.

IF a user asks to create a journal using account names

THEN first resolve those names to chart account IDs.

IF a user asks why a journal exists

THEN inspect the reference and line descriptions.

IF reference starts with `LOAN-DISBURSEMENT`

THEN explain loan disbursement posting.

IF reference starts with `LOAN-REPAYMENT`

THEN explain repayment posting.

IF reference starts with `EXPENSE`

THEN explain expense payment posting.

IF reference starts with `ASSET-ACQUISITION`

THEN explain asset acquisition posting.

IF reference starts with `ASSET-DISPOSAL`

THEN explain asset disposal posting.

### Not Implemented or Not Confirmed

| Feature | Status | Notes |
|---|---|---|
| Journal reversal endpoint | Not Confirmed | Permission documentation mentions reverse, but no dedicated reversal controller was confirmed. |
| Draft journal status | Not Implemented | Current create endpoint saves after validation. |
| Journal approval workflow | Not Implemented | No approval state machine confirmed for manual journals. |
| Journal update endpoint | Not Implemented | No update endpoint confirmed in journal controllers. |
| Journal delete endpoint | Not Implemented | No delete endpoint confirmed in journal controllers. |
| Journal file attachment endpoint | Not Confirmed | Permission exists, but no accounting attachment controller was confirmed. |

---

## 7. Validation Rules

### Create Validation

| Validation | Backend Message | AI Explanation |
|---|---|---|
| Missing request | `Manual journal request is required` | The request body was empty or invalid. |
| Missing journal date | `Journal date is required` | The journal needs a posting date. |
| Missing or insufficient lines | `Manual journal must have at least two lines` | A double-entry journal needs at least two lines. |
| Missing line | `Journal line is required` | One of the submitted lines is null or invalid. |
| Missing account | `Journal line account is required` | Every line must reference a chart account. |
| Negative debit or credit | `Debit and credit amounts cannot be negative` | Amounts must be positive and placed on the correct side. |
| No debit or credit | `Journal line must have a debit or credit amount` | A line cannot be empty. |
| Both debit and credit on one line | `Journal line cannot have both debit and credit amounts` | Split into two lines. |
| Unbalanced totals | `Total debit must equal total credit` | Total debits and credits differ. |
| Zero total journal | `Journal total must be greater than zero` | Journal has no accounting value. |
| Invalid account | `Chart of account not found` | The selected account does not exist. |
| Invalid user | `User not found` | The selected creator user does not exist. |

### List Validation

| Validation | Backend Behavior |
|---|---|
| `toDate` before `fromDate` | Rejects request. |
| Negative page | Uses page `0`. |
| Page size less than one | Uses size `1`. |
| Blank reference | Treats as no reference filter. |

### Data Integrity Validation

| Field | Constraint |
|---|---|
| `journal_entries.journal_date` | Required. |
| `journal_entries.created_at` | Required and set on create. |
| `journal_entry_lines.journal_entry_id` | Required. |
| `journal_entry_lines.account_id` | Required. |
| `journal_entry_lines.debit_amount` | Precision 15, scale 2. |
| `journal_entry_lines.credit_amount` | Precision 15, scale 2. |

Frontend validation:

The frontend should validate required date, minimum two lines, account selection, one side per line, positive amounts, and equal totals before calling the backend.

---

## 8. Permissions

Relevant permissions from permission documentation:

| Permission | Meaning |
|---|---|
| `accounting.journal_entries.view` | View journal entry screen or records. |
| `accounting.journal_entries.create` | Create a manual journal entry. |
| `accounting.journal_entries.post` | Post a journal entry. |
| `accounting.journal_entries.attach_files` | Attach files if attachment workflow is supported. |
| `accounting.general_journal.view` | View general journal listing. |
| `accounting.general_journal.view_entry` | View one journal entry from general journal. |
| `accounting.general_journal.reverse` | Reverse journal entry if reversal workflow is supported. |
| `accounting.general_journal.export` | Export general journal. |
| `accounting.general_journal.print` | Print general journal. |

Accounting-sensitive related permissions:

| Permission | Related Journal Source |
|---|---|
| `loans.disbursements.post_journal` | Loan disbursement journal. |
| `loans.repayments.post_journal` | Loan repayment journal. |
| `expenses.records.post_journal` | Expense payment journal. |
| `assets.records.post_journal` | Asset acquisition or disposal journal. |

Role behavior:

The permission names are documented. Exact role assignments should be verified in RBAC seed data or the role administration module.

---

## 9. Accounting Impact

Journal Entries are the accounting impact record.

They do not summarize accounting. They are the source data that accounting reports summarize.

### Manual Journal Impact

A manual journal affects the selected chart accounts directly.

Example:

| Line | Account | Debit | Credit |
|---|---|---:|---:|
| 1 | Cash | 500,000 | 0 |
| 2 | Branch Equity | 0 | 500,000 |

Business meaning:

Cash increases and equity increases.

### Generated Journal Impact

Generated journals are created by business workflows.

| Source Workflow | Reference Pattern | Typical Accounting Meaning |
|---|---|---|
| Loan Disbursement | `LOAN-DISBURSEMENT-{id}` | Loan principal increases and cash/bank decreases. |
| Loan Repayment | `LOAN-REPAYMENT-{id}` | Cash/bank increases and loan principal/income accounts are credited. |
| Expense Payment | `EXPENSE-{id}` | Expense increases and cash/bank decreases. |
| Asset Acquisition | `ASSET-ACQUISITION-{id}` | Capitalized asset increases and offset/equity account is credited. |
| Asset Disposal | `ASSET-DISPOSAL-{id}` | Asset cost is removed and gain/loss/proceeds effects are recorded. |

### Report Impact

Journal entries feed:

- General Journal.
- General Ledger.
- Trial Balance.
- Balance Sheet.
- Profit and Loss.
- Cash Flow.

Report generation itself does not create journal entries.

---

## 10. API Documentation

### Create Manual Journal

```http
POST /api/accounting/manual-journals
Authorization: Bearer <token>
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

Success:

`201 Created`

Response:

`ApiResponse<ManualJournalResponse>`

### List Manual Journals

```http
GET /api/accounting/manual-journals
Authorization: Bearer <token>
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

### Get One Manual Journal

```http
GET /api/accounting/manual-journals/{id}
Authorization: Bearer <token>
```

### Create Journal Entry

```http
POST /api/accounting/journal-entries
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

Same body as `POST /api/accounting/manual-journals`.

Success:

`201 Created`

Response:

`ApiResponse<ManualJournalResponse>`

### List Journal Entries

```http
GET /api/accounting/journal-entries
Authorization: Bearer <token>
```

Filters:

- `fromDate`
- `toDate`
- `reference`
- `page`
- `size`

Example:

```http
GET /api/accounting/journal-entries?reference=LOAN&page=0&size=10
```

### Get One Journal Entry

```http
GET /api/accounting/journal-entries/{id}
Authorization: Bearer <token>
```

### Response Example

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
      "accountCode": "1010",
      "accountName": "Cash",
      "debitAmount": 500000,
      "creditAmount": 0,
      "description": "Debit cash account"
    }
  ]
}
```

---

## 11. AI Tool Mapping

| AI Tool | Use When | Inputs | Output |
|---|---|---|---|
| `createManualJournal()` | User wants to post an adjustment or opening journal. | journalDate, reference, description, createdById, lines | Manual journal response |
| `createJournalEntry()` | User uses journal entry terminology instead of manual journal. | same as manual journal | Manual journal response |
| `listJournalEntries()` | User asks for journal entries. | fromDate, toDate, reference, page, size | Paged journal entries |
| `listManualJournals()` | User specifically asks for manual journals. | fromDate, toDate, reference, page, size | Paged manual journals |
| `getJournalEntry()` | User asks for one journal entry by ID. | journalEntryId | Journal detail |
| `getManualJournal()` | User asks for one manual journal by ID. | manualJournalId | Journal detail |
| `validateJournalDraft()` | User provides debit/credit draft before posting. | journal lines | Validation result |
| `resolveChartAccount()` | User provides account names or codes instead of IDs. | account code/name | chart account |
| `explainJournalEntry()` | User asks what a journal means. | journal detail | business explanation |
| `explainJournalSource()` | User asks why a generated journal exists. | reference | source workflow explanation |

Tool usage rules:

- Use `resolveChartAccount()` before posting if the user gives account names.
- Use `validateJournalDraft()` before creating journal from free-form user input.
- Use `createManualJournal()` for accounting adjustments, corrections, or opening balances.
- Use `createJournalEntry()` if the UI/API wording is journal entry.
- Use `listJournalEntries()` when user asks "show journals".
- Use `getJournalEntry()` when user gives a journal ID.
- Use `explainJournalSource()` when the reference looks generated.

---

## 12. Navigation

Frontend routes:

| Screen | Route |
|---|---|
| Journal Entry Form | `/dashboard/accounting/journal-entry` |
| Manual Journal Add | `/dashboard/accounting/manual-journals/add` |
| Manual Journals List | `/dashboard/accounting/manual-journals` |
| General Journal | `/dashboard/accounting/general-journal` |
| General Ledger | `/dashboard/accounting/general-ledger` |

Navigation context:

If user says:

Create a journal.

Navigate:

`/dashboard/accounting/journal-entry`

If user says:

Show manual journals.

Navigate:

`/dashboard/accounting/manual-journals`

If user says:

Show all journal postings.

Navigate:

`/dashboard/accounting/general-journal`

If user says:

Show account movement for this journal.

Navigate:

`/dashboard/accounting/general-ledger`

---

## 13. Example User Questions

1. How do I create a journal entry?
2. How do I post a manual journal?
3. Create an opening balance journal.
4. Create a journal to debit cash and credit equity.
5. Why is my journal not posting?
6. Why must debit equal credit?
7. What is wrong with this journal line?
8. Can one line have both debit and credit?
9. Can a journal have only one line?
10. Can a journal have zero total?
11. Show journal entry 12.
12. Show manual journal 12.
13. Show all journals for July.
14. Show all manual journals for July.
15. Show journals with reference MJ.
16. Show journals with reference LOAN.
17. Show loan disbursement journals.
18. Show loan repayment journals.
19. Show expense journals.
20. Show asset acquisition journals.
21. Show asset disposal journals.
22. Which account was debited?
23. Which account was credited?
24. What is total debit?
25. What is total credit?
26. Who created this journal?
27. When was this journal created?
28. What is this journal reference?
29. Why was LOAN-REPAYMENT-15 created?
30. Explain EXPENSE-9.
31. Explain ASSET-DISPOSAL-3.
32. What does journal date mean?
33. What does created date mean?
34. Which chart account should I use?
35. Find the cash account before I post.
36. Find the equity account before I post.
37. Validate this journal before posting.
38. My debit is 500000 and credit is 450000, what is wrong?
39. Can I reverse this journal?
40. Can I delete this journal?
41. Can I edit this journal?
42. Can I attach files to this journal?
43. Which permissions do I need to post journals?
44. Which report shows journal lines?
45. Which report shows account balances from journals?
46. Why does this journal appear in trial balance?
47. Why does this journal affect profit and loss?
48. Why does this journal affect balance sheet?
49. Why does this journal affect cash flow?
50. What is the difference between manual journal and generated journal?

---

## 14. AI Reasoning Guide

### AI Explanation Rules

If user asks:

Create this journal.

AI should:

1. Identify journal date.
2. Identify reference and description if supplied.
3. Resolve every account to a chart account ID.
4. Build journal lines.
5. Check each line has only debit or credit.
6. Check no amounts are negative.
7. Check total debit equals total credit.
8. If valid, call create journal tool.
9. If invalid, explain exact corrections.

If user asks:

Why did this journal fail?

AI should:

1. Check for missing journal date.
2. Count journal lines.
3. Check account IDs.
4. Check each line amount.
5. Compare total debit and credit.
6. Report the first backend rule that would fail.

If user asks:

Explain this journal.

AI should:

1. Retrieve journal by ID.
2. Read journal date, reference, description, creator, and lines.
3. Group debit lines and credit lines.
4. Explain what increased or decreased in business terms.
5. If reference is generated, map it to source workflow.

If user asks:

Can I reverse this journal?

AI should:

1. Explain that reverse permission exists in permission documentation.
2. State that a dedicated reversal endpoint was not confirmed in inspected source.
3. Avoid claiming reversal is implemented.
4. Suggest using approved accounting correction workflow if available.

### AI Response Templates

Journal Summary:

```text
Journal ID:
Date:
Reference:
Description:
Created By:
Total Debit:
Total Credit:
Status:
Business Meaning:
```

Journal Lines:

```text
Debit Lines:
- Account:
  Amount:
  Description:

Credit Lines:
- Account:
  Amount:
  Description:
```

Journal Validation:

```text
Can Post:
Total Debit:
Total Credit:
Difference:
Invalid Lines:
Required Fix:
```

Generated Journal Explanation:

```text
Reference:
Source Workflow:
Debit Effect:
Credit Effect:
Why It Was Created:
Related Module:
```

### Dataset Pattern

User:

Post a journal debiting Cash 500,000 and crediting Branch Equity 500,000.

AI reasoning:

```text
Resolve Cash account
Resolve Branch Equity account
Confirm journal date
Build two journal lines
Validate totals
Call createManualJournal()
Return journal ID and totals
```

Expected answer:

```text
The journal can be posted because total debit and total credit are both 500,000.
```

User:

Why is LOAN-DISBURSEMENT-8 in the journal?

AI reasoning:

```text
Recognize LOAN-DISBURSEMENT reference
Explain it came from loan disbursement
Debit Gross Loans Principal
Credit source cash or bank account
Mention it affects loan portfolio and cash
```

Expected answer:

```text
This journal was generated when a loan was disbursed. It increases the loan principal asset and reduces the source cash or bank account.
```

---

## 15. Related Modules

| Module | Relationship |
|---|---|
| Accounting | Parent module for ledger and reports. |
| Chart of Accounts | Journal lines must reference chart accounts. |
| Loan Disbursement | Creates generated disbursement journals. |
| Repayments | Creates generated repayment journals. |
| Expenses | Paid expenses create generated expense journals. |
| Assets | Capitalized acquisitions and disposals can create journals. |
| General Journal | Shows journal lines as transaction register. |
| General Ledger | Shows account movement from journal lines. |
| Trial Balance | Verifies debit and credit totals from journal lines. |
| Balance Sheet | Summarizes asset, liability, and equity balances from journal lines. |
| Profit and Loss | Summarizes revenue and expenses from journal lines. |
| Cash Flow | Summarizes cash movement from journal activity and cash flow classifications. |
| User Roles | Controls journal creation, viewing, posting, and sensitive actions. |

---

## 16. Keywords

Journal:

journal, journal entry, manual journal, accounting entry, accounting transaction, posting, ledger entry, finance entry.

Lines:

journal line, debit line, credit line, account line, debit amount, credit amount, line description.

Validation:

balanced journal, debit equals credit, unbalanced, missing account, missing journal date, negative amount, zero journal, both debit and credit.

Generated:

loan disbursement journal, loan repayment journal, expense journal, asset acquisition journal, asset disposal journal, generated posting, source workflow.

Synonyms:

| Internal Term | User Synonyms |
|---|---|
| Journal Entry | posting, transaction, accounting record, ledger record |
| Manual Journal | adjustment, opening balance, correction journal, manual posting |
| Debit | debit side, debit amount, amount debited |
| Credit | credit side, credit amount, amount credited |
| Reference | ref, transaction reference, source number, posting reference |
| Journal Date | posting date, accounting date, transaction date |

---

## 17. FAQs

Q: Can a journal entry be unbalanced?

A: No. The backend rejects journals unless total debit equals total credit.

Q: Can a journal have one line?

A: No. Manual journal creation requires at least two lines.

Q: Can one line contain both debit and credit?

A: No. The backend rejects a line with both debit and credit amounts.

Q: Can debit or credit be negative?

A: No. Debit and credit amounts cannot be negative.

Q: What happens if debit and credit are both blank?

A: Blank values default to zero, and the line is rejected if both sides are zero.

Q: Is `createdById` required?

A: No. It is optional, but if supplied it must reference an existing user.

Q: Are manual journals and journal entries different endpoints?

A: Yes, but they use the same backend service and same request/response structure.

Q: Can I update a journal?

A: No journal update endpoint was confirmed in the inspected backend.

Q: Can I delete a journal?

A: No journal delete endpoint was confirmed in the inspected backend.

Q: Can I reverse a journal?

A: A reverse permission is documented, but a dedicated reversal endpoint was not confirmed in the inspected backend.

Q: Where do journal entries appear?

A: They appear in general journal, general ledger, trial balance, balance sheet, profit/loss, and cash flow reports depending on accounts and dates.

Q: What does a loan repayment journal do?

A: It debits the received cash/bank account and credits principal, interest, fees, or penalty accounts according to repayment allocation.

Q: What does an expense journal do?

A: It debits the expense account and credits the paid cash/bank account.

---

## 18. Common Errors

### Error: Manual journal request is required

Cause:

The request body is missing.

Resolution:

Provide a valid journal request with date and lines.

### Error: Journal date is required

Cause:

No posting date was supplied.

Resolution:

Enter a journal date.

### Error: Manual journal must have at least two lines

Cause:

The journal has fewer than two lines.

Resolution:

Add debit and credit lines.

### Error: Journal line account is required

Cause:

A line has no chart account.

Resolution:

Select a valid chart account for every line.

### Error: Chart of account not found

Cause:

The selected `accountId` does not exist.

Resolution:

Search chart of accounts and use a valid account.

### Error: Debit and credit amounts cannot be negative

Cause:

The journal includes a negative amount.

Resolution:

Use positive amounts and choose the correct debit or credit side.

### Error: Journal line must have a debit or credit amount

Cause:

Both debit and credit are zero or missing.

Resolution:

Enter a value on one side.

### Error: Journal line cannot have both debit and credit amounts

Cause:

The same line includes both a debit and credit value.

Resolution:

Split the transaction into separate debit and credit lines.

### Error: Total debit must equal total credit

Cause:

The journal is unbalanced.

Resolution:

Adjust line amounts until total debit equals total credit.

### Error: Journal total must be greater than zero

Cause:

The journal balances at zero.

Resolution:

Enter a positive journal amount.

### Error: To date cannot be before from date

Cause:

List filters have invalid date order.

Resolution:

Use a `toDate` on or after `fromDate`.

### Error: Manual journal not found

Cause:

The requested journal ID does not exist.

Resolution:

Search journal entries and open a valid ID.

---

## 19. Developer Notes

### Implementation Notes

- `JournalEntryController` is mapped to `/api/accounting/journal-entries`.
- `ManualJournalController` is mapped to `/api/accounting/manual-journals`.
- Both controllers use `ManualJournalService`.
- `POST /api/accounting/journal-entries` returns message `Journal entry created successfully`.
- `POST /api/accounting/manual-journals` returns message `Manual journal created successfully`.
- Both create endpoints use `CreateManualJournalRequest`.
- Both list endpoints use `fromDate`, `toDate`, `reference`, `page`, and `size`.
- Both detail endpoints return `ManualJournalResponse`.
- `ManualJournalServiceImpl.createManualJournal()` performs all validation before saving.
- `JournalEntry.addLine()` sets the parent journal reference on each line.
- `JournalEntry.lines` uses cascade all and orphan removal.
- `getManualJournals()` loads line details for each returned entry before mapping.
- `getManualJournal()` retrieves the journal with lines and throws not found when absent.
- Generated journal entries are created in `AccountingPostingService`, not by these controllers directly.

### Business Events

| Event | Source | Result |
|---|---|---|
| Manual Journal Created | Manual journal endpoint | Balanced journal entry saved. |
| Journal Entry Created | Journal entry endpoint | Balanced journal entry saved through same service. |
| Journal Entries Listed | Journal entry endpoint | Paged journal summaries with lines returned. |
| Journal Entry Viewed | Journal entry endpoint | One journal with lines returned. |
| Loan Disbursement Posted | Accounting posting service | Generated journal with loan disbursement reference. |
| Loan Repayment Posted | Accounting posting service | Generated journal with repayment reference. |
| Expense Payment Posted | Accounting posting service | Generated journal with expense reference. |
| Asset Acquisition Posted | Accounting posting service | Generated journal with asset acquisition reference. |
| Asset Disposal Posted | Accounting posting service | Generated journal with asset disposal reference. |

Business Event Confidence:

High for create, list, detail, and generated posting events confirmed in source code.

Medium for reversal and attachment events because permissions mention them but implementation was not confirmed in inspected journal controllers.

### AI Service Boundary

The AI should use journal endpoints and services.

Do:

- Validate the journal before creating it.
- Resolve chart accounts before building lines.
- Explain generated references from known source patterns.
- Use report endpoints for journal line browsing and account movement.

Do not:

- Claim a journal can be edited, deleted, approved, or reversed unless an implemented endpoint is confirmed.
- Generate direct storage instructions for users.
- Treat reports as journal creation actions.

### Sample Records

Manual Journal:

| Field | Value |
|---|---|
| Journal Date | `2026-07-05` |
| Reference | `MJ-OPENING-001` |
| Description | `Opening adjustment` |
| Total Debit | `500000` |
| Total Credit | `500000` |

Journal Line:

| Field | Value |
|---|---|
| Account Code | `1010` |
| Account Name | `Cash` |
| Debit Amount | `500000` |
| Credit Amount | `0` |
| Description | `Debit cash account` |

Generated Reference Examples:

| Reference | Meaning |
|---|---|
| `LOAN-DISBURSEMENT-8` | Loan disbursement journal. |
| `LOAN-REPAYMENT-15` | Loan repayment journal. |
| `EXPENSE-9` | Expense payment journal. |
| `ASSET-ACQUISITION-4` | Asset acquisition journal. |
| `ASSET-DISPOSAL-3` | Asset disposal journal. |

---

## 20. Future Improvements

Future Feature:

Journal approval workflow with draft, reviewed, approved, posted, and rejected statuses.

Future Feature:

Journal reversal endpoint that creates a reversing entry instead of deleting the original journal.

Future Feature:

Journal update workflow for draft journals only.

Future Feature:

Journal attachments for receipts, approvals, and supporting evidence.

Future Feature:

Recurring journal templates for monthly adjustments.

Future Feature:

Journal import from spreadsheet with validation preview.

Future Feature:

AI-assisted journal draft creation from natural-language descriptions.

Future Feature:

Journal audit trail for all edits, approvals, reversals, and attachments.
