# Trial Balance

Knowledge Object Metadata:

| Field | Value |
|---|---|
| Knowledge Object | Trial Balance |
| Module Number | 15 |
| Version | 1.0 |
| Status | Implemented |
| AI Ready | Yes |
| Dataset Ready | Yes |
| RAG Ready | Yes |
| Business Owner | Finance Team |
| Technical Owner | Backend Engineering Team |
| Primary Backend Package | `org.example.iam_charity_backend.accounting` |
| Primary Business Service | `AccountingReportService` |
| Last Updated | 2026-08-04 |

AI Confidence:

High.

Reason:

The trial balance endpoint, request parameters, validation, response fields, account totals, difference calculation, and balanced flag are implemented directly in `AccountingReportController` and `AccountingReportServiceImpl`.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/accounting/controller/AccountingReportController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingReportService.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingReportServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/TrialBalanceReportResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/TrialBalanceAccountResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/repository/JournalEntryLineRepository.java`
- `src/main/java/org/example/iam_charity_backend/accounting/repository/TrialBalanceAccountProjection.java`
- `api-doc.md`
- `permissions-matrix.md`

---

## 1. Overview

The Trial Balance module produces an accounting report that lists debit totals, credit totals, and calculated balances for chart accounts within a selected date range.

Business objective:

Trial Balance helps finance users verify whether total debits equal total credits for a reporting period.

Why it exists:

In double-entry accounting, every posted journal should balance. Trial Balance gives finance users a fast way to confirm whether the ledger remains balanced after journal activity.

How it fits into the finance system:

```mermaid
flowchart TD
    A[Journal Entries] --> B[Journal Entry Lines]
    B --> C[Trial Balance Report]
    C --> D[Total Debit]
    C --> E[Total Credit]
    C --> F[Difference]
    F --> G{Balanced?}
```

Implemented scope:

- Generate Trial Balance for a required date range.
- Group account activity by account.
- Return account code, account name, account group, account type, debit total, credit total, and calculated balance.
- Return total debit, total credit, difference, and balanced flag.

Important business distinction:

Trial Balance is a report. It does not create, approve, reverse, or post accounting entries.

---

## 2. Business Concepts

Trial Balance:

An accounting report that compares total debits and total credits by account for a selected period.

Debit Total:

The sum of debit amounts posted to an account during the selected period.

Credit Total:

The sum of credit amounts posted to an account during the selected period.

Difference:

The report-level result of total debit minus total credit.

Balanced:

A boolean report result. It is true when the difference is zero.

Account Balance:

The calculated balance for an account based on its account group.

Debit-Normal Account:

An account where debit movement normally increases the balance. In the implemented report calculation, Assets and Expenses use debit-minus-credit balance logic.

Credit-Normal Account:

An account where credit movement normally increases the balance. In the implemented report calculation, Liabilities, Equity, and Revenue use credit-minus-debit balance logic.

Chart Account:

The ledger account shown in the Trial Balance.

Account Group:

The broad classification of the account, such as Assets, Liabilities, Equity, Revenue, or Expenses.

Account Type:

A narrower account classification under the account group.

Journal Entry Line:

The source accounting line that contributes debit and credit amounts to the Trial Balance.

Reporting Period:

The date range selected by `fromDate` and `toDate`.

---

## 3. Database Mapping

AI usage rule:

The AI assistant must not generate database queries for users. It should use the Trial Balance backend endpoint and trusted response object.

Backend Business Service:

| Service | Responsibility |
|---|---|
| `AccountingReportService` | Defines the Trial Balance report operation. |
| `AccountingReportServiceImpl` | Validates date range, retrieves account activity, calculates totals, difference, and balanced flag. |
| `JournalEntryLineRepository` | Provides account activity projections used by the report service. |

Trusted Data Provider:

| Data Need | Use This Provider | Trusted Response |
|---|---|---|
| Generate trial balance | `GET /api/accounting/reports/trial-balance` | `TrialBalanceReportResponse` |
| Drill into account movement | `GET /api/accounting/reports/general-ledger/accounts/{accountId}` | `GeneralLedgerReportResponse` |
| Inspect journal lines | `GET /api/accounting/reports/general-journal` | `PageResponse<GeneralJournalLineResponse>` |

Primary tables involved through backend services:

| Table | Purpose |
|---|---|
| `journal_entries` | Supplies journal dates for period filtering. |
| `journal_entry_lines` | Supplies debit and credit amounts. |
| `chart_of_accounts` | Supplies account identity, code, and name. |
| `account_types` | Supplies account type names. |
| `account_groups` | Supplies account group names and balance behavior. |

AI Knowledge Relationship Map:

```mermaid
flowchart TD
    A[Journal Entry] --> B[Journal Entry Line]
    C[Chart Account] --> B
    D[Account Type] --> C
    E[Account Group] --> C
    B --> F[Trial Balance Account Row]
    F --> G[Trial Balance Totals]
```

---

## 4. Entity Fields

Trial Balance is a response/report module. It does not have its own persistent entity.

### TrialBalanceReportResponse

| Field Name | Data Type | Required | Nullable | Description | Calculation / Source | Example Value |
|---|---:|---|---|---|---|---|
| `fromDate` | LocalDate | Yes | No | Start date for report period. | Request parameter. | `2026-07-01` |
| `toDate` | LocalDate | Yes | No | End date for report period. | Request parameter. | `2026-07-31` |
| `totalDebit` | BigDecimal | Yes | No | Sum of debit totals for all returned accounts. | Sum of account `debitTotal`. | `5000000.00` |
| `totalCredit` | BigDecimal | Yes | No | Sum of credit totals for all returned accounts. | Sum of account `creditTotal`. | `5000000.00` |
| `difference` | BigDecimal | Yes | No | Difference between total debit and total credit. | `totalDebit - totalCredit`. | `0.00` |
| `balanced` | Boolean | Yes | No | Indicates whether report totals balance. | True when difference equals zero. | `true` |
| `accounts` | List | Yes | No | Account-level trial balance rows. | Account projections mapped to response. | Account rows |

### TrialBalanceAccountResponse

| Field Name | Data Type | Required | Nullable | Description | Calculation / Source | Example Value |
|---|---:|---|---|---|---|---|
| `accountId` | Long | Yes | No | Chart account ID. | Chart account. | `10` |
| `accountCode` | String | Yes | No | Chart account code. | Chart account. | `1010` |
| `accountName` | String | Yes | No | Chart account name. | Chart account. | `Cash` |
| `accountGroup` | String | Yes | No | Account group name. | Account group. | `Assets` |
| `accountType` | String | Yes | No | Account type name. | Account type. | `Cash and Bank` |
| `debitTotal` | BigDecimal | Yes | No | Total debits for the account in the period. | Journal lines. | `1000000.00` |
| `creditTotal` | BigDecimal | Yes | No | Total credits for the account in the period. | Journal lines. | `250000.00` |
| `balance` | BigDecimal | Yes | No | Normal-balance result for the account. | Depends on account group. | `750000.00` |

Balance logic:

| Account Group | Balance Logic |
|---|---|
| Liabilities | Credit total minus debit total |
| Equity | Credit total minus debit total |
| Revenue | Credit total minus debit total |
| Assets | Debit total minus credit total |
| Expenses | Debit total minus credit total |
| Other/Unknown | Debit total minus credit total |

---

## 5. Business Workflow

### Workflow 1: Generate Trial Balance

```mermaid
flowchart TD
    A[User opens Trial Balance] --> B[Select fromDate]
    B --> C[Select toDate]
    C --> D[Call Trial Balance endpoint]
    D --> E[Validate date range]
    E --> F[Retrieve account activity]
    F --> G[Calculate account debit and credit totals]
    G --> H[Calculate account balances]
    H --> I[Calculate total debit and total credit]
    I --> J[Calculate difference]
    J --> K[Set balanced flag]
    K --> L[Return report]
```

Expected Result:

The user receives account totals and a clear indicator of whether total debits equal total credits.

### Workflow 2: Investigate Unbalanced Trial Balance

```mermaid
flowchart TD
    A[Trial Balance is unbalanced] --> B[Read difference]
    B --> C[Review account rows]
    C --> D[Open General Journal for period]
    D --> E[Open General Ledger for suspect accounts]
    E --> F[Inspect journal entries]
    F --> G[Correct using approved journal process]
```

Expected Result:

Finance team identifies source accounts or journal entries that need review.

### Workflow 3: Drill Down From Trial Balance

```mermaid
flowchart TD
    A[User selects account row] --> B[Use accountId]
    B --> C[Open General Ledger account detail]
    C --> D[Review opening balance, movements, closing balance]
    D --> E[Open journal entries if needed]
```

Expected Result:

The user can trace an account balance back to journal movements.

---

## 6. Business Rules

### Implemented Rules

1. `fromDate` is required.
2. `toDate` is required.
3. `toDate` cannot be before `fromDate`.
4. Trial Balance includes journal lines within the selected date range.
5. Account rows are grouped by chart account.
6. Account rows include account code, account name, account type, and account group.
7. Debit total is calculated from debit amounts in journal lines.
8. Credit total is calculated from credit amounts in journal lines.
9. Report total debit is the sum of account debit totals.
10. Report total credit is the sum of account credit totals.
11. Report difference is total debit minus total credit.
12. `balanced` is true only when difference equals zero.
13. Liability, Equity, and Revenue account balances are credit-normal.
14. Asset and Expense account balances are debit-normal.
15. Trial Balance does not create accounting entries.
16. Trial Balance does not modify journal entries.
17. Trial Balance does not close a period.
18. Trial Balance is based on posted journal lines available to the report service.

### Decision Rules

IF user asks "are the books balanced"

THEN generate Trial Balance.

IF `balanced` is true

THEN explain that total debit equals total credit for the selected period.

IF `balanced` is false

THEN explain the difference and recommend reviewing General Journal and General Ledger.

IF user asks "why is an account showing a balance"

THEN drill into General Ledger for that account.

IF user asks "which entry caused this"

THEN use General Journal or General Ledger detail, not Trial Balance alone.

IF user asks "show account movement"

THEN use General Ledger.

IF user asks "show transaction lines"

THEN use General Journal.

IF user asks "fix the imbalance"

THEN explain that Trial Balance is diagnostic and corrections should be made through approved journal workflows.

IF user asks for Trial Balance without dates

THEN ask for `fromDate` and `toDate`.

### Not Implemented or Not Confirmed

| Feature | Status | Notes |
|---|---|---|
| Export endpoint | Not Confirmed | Permissions mention export, but no dedicated export endpoint was confirmed in inspected report controller. |
| Print endpoint | Not Confirmed | Permission exists; printing may be frontend behavior. |
| Expand account inside Trial Balance endpoint | Not Implemented in endpoint | Use General Ledger account detail for drilldown. |
| Period close validation | Not Implemented | Trial Balance validates dates only. |
| Branch-specific Trial Balance filter | Not Confirmed | Endpoint accepts date range only. |
| Account group filter on Trial Balance endpoint | Not Implemented | General Ledger supports group filters; Trial Balance endpoint does not. |

---

## 7. Validation Rules

Backend validation:

| Validation | Backend Message | AI Explanation |
|---|---|---|
| Missing `fromDate` | `From date is required` | The report needs a start date. |
| Missing `toDate` | `To date is required` | The report needs an end date. |
| `toDate` before `fromDate` | `To date cannot be before from date` | The selected period is invalid. |

Request parameter rules:

| Parameter | Required | Format | Example |
|---|---|---|---|
| `fromDate` | Yes | `YYYY-MM-DD` | `2026-07-01` |
| `toDate` | Yes | `YYYY-MM-DD` | `2026-07-31` |

Frontend validation:

The frontend should require both dates and prevent users from submitting a `toDate` earlier than `fromDate`.

Database constraints:

Trial Balance uses existing accounting data. It relies on journal entry lines having valid journal entries and chart accounts.

---

## 8. Permissions

Relevant permissions from `permissions-matrix.md`:

| Permission | Meaning |
|---|---|
| `accounting.trial_balance.view` | View Trial Balance. |
| `accounting.trial_balance.filter` | Search or filter Trial Balance by date. |
| `accounting.trial_balance.expand_account` | Expand account transaction detail if frontend supports drilldown. |
| `accounting.trial_balance.export` | Export Trial Balance if supported. |
| `accounting.trial_balance.print` | Print Trial Balance if supported. |
| `accounting.trial_balance.open_ledger` | Open General Ledger for an account. |

Related permissions:

| Permission | Why It Matters |
|---|---|
| `accounting.general_ledger.view_account` | Needed for account drilldown. |
| `accounting.general_journal.view` | Needed to inspect source journal lines. |
| `accounting.general_journal.view_entry` | Needed to open journal entry detail. |
| `accounting.journal_entries.create` | Needed to create correcting journal entries if allowed. |
| `accounting.journal_entries.post` | Needed for accounting-sensitive posting actions. |

---

## 9. Accounting Impact

Trial Balance has no posting impact.

It does not:

- Debit accounts.
- Credit accounts.
- Create journal entries.
- Reverse journal entries.
- Close accounting periods.
- Update account balances.

It does:

- Summarize journal line debits.
- Summarize journal line credits.
- Calculate report difference.
- Identify whether the selected period is balanced.
- Help users decide where to investigate.

Accounting interpretation:

If total debit equals total credit, the ledger passes the basic double-entry equality check for the selected period.

If total debit does not equal total credit, the ledger needs investigation. The Trial Balance alone shows the symptom; General Journal and General Ledger help trace the cause.

---

## 10. API Documentation

Generate Trial Balance:

```http
GET /api/accounting/reports/trial-balance?fromDate=2026-07-01&toDate=2026-07-31
Authorization: Bearer <token>
```

Required parameters:

| Parameter | Required | Description | Example |
|---|---|---|---|
| `fromDate` | Yes | Start of report period. | `2026-07-01` |
| `toDate` | Yes | End of report period. | `2026-07-31` |

Success message:

`Trial balance report retrieved successfully`

Response:

`ApiResponse<TrialBalanceReportResponse>`

Response example:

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

Common error responses:

| Error | Meaning |
|---|---|
| `From date is required` | Missing start date. |
| `To date is required` | Missing end date. |
| `To date cannot be before from date` | Invalid date order. |

Related drilldown APIs:

```http
GET /api/accounting/reports/general-ledger/accounts/{accountId}?fromDate=2026-07-01&toDate=2026-07-31
GET /api/accounting/reports/general-journal?fromDate=2026-07-01&toDate=2026-07-31&accountId=10
```

---

## 11. AI Tool Mapping

| AI Tool | Use When | Inputs | Output |
|---|---|---|---|
| `getTrialBalance()` | User asks for Trial Balance or whether books balance. | fromDate, toDate | Trial Balance report |
| `explainTrialBalance()` | User wants interpretation of totals. | Trial Balance response | Business explanation |
| `findUnbalancedDifference()` | User asks why report is unbalanced. | totalDebit, totalCredit, difference | Difference explanation |
| `getTrialBalanceAccountRows()` | User asks which accounts have debit or credit balances. | Trial Balance response | Filtered account rows |
| `openLedgerForTrialBalanceAccount()` | User wants account drilldown. | accountId, fromDate, toDate | General Ledger account detail |
| `getGeneralJournalForAccount()` | User wants source journal lines. | accountId, fromDate, toDate | General Journal lines |
| `suggestCorrectionWorkflow()` | User asks how to fix imbalance. | report result | Guidance to approved journal process |

Tool usage rules:

- Use `getTrialBalance()` when user says "trial balance", "books balanced", "debit equals credit", or "accounting check".
- Use `openLedgerForTrialBalanceAccount()` when the user points to one account row.
- Use `getGeneralJournalForAccount()` when the user asks for source transactions.
- Do not use Trial Balance to explain cash movement; use Cash Flow.
- Do not use Trial Balance to explain profit; use Profit and Loss.
- Do not create correcting journals automatically unless the user explicitly asks and permissions/workflow allow it.

---

## 12. Navigation

Frontend route:

`/dashboard/accounting/trial-balance`

Related routes:

| Screen | Route |
|---|---|
| Trial Balance | `/dashboard/accounting/trial-balance` |
| General Ledger | `/dashboard/accounting/general-ledger` |
| General Ledger Account Detail | `/dashboard/accounting/general-ledger/:accountId` |
| General Journal | `/dashboard/accounting/general-journal` |
| Journal Entry Detail/List | `/dashboard/accounting/manual-journals` |

Navigation context:

If user says:

Open Trial Balance.

Navigate:

`/dashboard/accounting/trial-balance`

If user says:

Investigate this account.

Navigate:

`/dashboard/accounting/general-ledger/:accountId`

If user says:

Show journal lines behind this account.

Navigate:

`/dashboard/accounting/general-journal`

---

## 13. Example User Questions

1. Show Trial Balance for July.
2. Generate Trial Balance from 01 July to 31 July.
3. Are the books balanced this month?
4. Do total debits equal total credits?
5. What is the Trial Balance difference?
6. Why is Trial Balance unbalanced?
7. Which accounts have debit balances?
8. Which accounts have credit balances?
9. Show cash on the Trial Balance.
10. Show loan portfolio balance on Trial Balance.
11. Show revenue accounts in Trial Balance.
12. Show expense accounts in Trial Balance.
13. Why is cash showing a debit balance?
14. Why is interest income showing a credit balance?
15. What is the balance of account 1010?
16. Open ledger for account 1010.
17. Show transactions behind this Trial Balance row.
18. Why does this account appear in Trial Balance?
19. Does Trial Balance include all journal entries?
20. Does Trial Balance create journal entries?
21. Can I fix Trial Balance directly?
22. What report should I use after Trial Balance?
23. Show Trial Balance for today.
24. Show Trial Balance for this financial year.
25. What date range is required for Trial Balance?
26. Why do I need from date and to date?
27. Why is from date required?
28. Why is to date required?
29. Can Trial Balance show branch balances?
30. Can Trial Balance filter by account group?
31. Export Trial Balance.
32. Print Trial Balance.
33. Expand this account.
34. Open General Ledger from Trial Balance.
35. Show unbalanced amount.
36. Which report verifies accounting balance?
37. Which report shows financial position?
38. Which report shows profit?
39. Which report shows cash flow?
40. What is the difference between Trial Balance and Balance Sheet?
41. What is the difference between Trial Balance and General Ledger?
42. What is the difference between Trial Balance and General Journal?
43. Why is a liability balance positive?
44. Why is a revenue balance positive?
45. Why is an expense balance positive?
46. Does Trial Balance include opening balances?
47. Does Trial Balance include repayments?
48. Does Trial Balance include expenses?
49. Does Trial Balance include asset postings?
50. Which journal caused this Trial Balance movement?

---

## 14. AI Reasoning Guide

### AI Explanation Rules

If user asks:

Are the books balanced?

AI should:

1. Ask for `fromDate` and `toDate` if missing.
2. Call `getTrialBalance()`.
3. Read `totalDebit`, `totalCredit`, `difference`, and `balanced`.
4. If balanced is true, state that debits equal credits.
5. If balanced is false, state the difference and recommend drilldown.

If user asks:

Why is Trial Balance unbalanced?

AI should:

1. Retrieve Trial Balance for the selected period.
2. Confirm `balanced=false`.
3. Show total debit, total credit, and difference.
4. Identify unusual account rows if available.
5. Recommend General Journal and General Ledger drilldown.
6. Avoid inventing a specific cause unless journal lines prove it.

If user asks:

Explain this account balance.

AI should:

1. Read account group.
2. Determine debit-normal or credit-normal behavior.
3. Compare debit total and credit total.
4. Explain the calculated balance.
5. Offer to open General Ledger for transaction-level detail.

If user asks:

Fix the Trial Balance.

AI should:

1. Explain Trial Balance is a report and cannot be fixed directly.
2. Identify whether difference exists.
3. Recommend reviewing journal entries.
4. Use approved journal correction workflow if user has permission.

### AI Response Templates

Trial Balance Summary:

```text
Period:
Total Debit:
Total Credit:
Difference:
Balanced:
Interpretation:
Recommended Drilldown:
```

Unbalanced Trial Balance:

```text
Status:
Difference:
Likely Investigation Path:
1. Review General Journal for the period.
2. Drill into accounts with unusual balances.
3. Open source journal entries.
4. Correct through approved journal workflow.
```

Account Row Explanation:

```text
Account:
Group:
Type:
Debit Total:
Credit Total:
Balance:
Normal Balance Rule:
Business Meaning:
```

Report Selection:

```text
Use Trial Balance when:
- The user asks if debits equal credits.
- The user wants account totals for a period.
- The user wants an accounting accuracy check.
```

### Dataset Pattern

User:

Are the books balanced for July 2026?

AI reasoning:

```text
Use Trial Balance
Set fromDate 2026-07-01
Set toDate 2026-07-31
Read totalDebit and totalCredit
Check balanced flag
Return concise accounting interpretation
```

Expected answer:

```text
For July 2026, total debit equals total credit, so the Trial Balance is balanced.
```

User:

Why is Trial Balance off by 50,000?

AI reasoning:

```text
Retrieve Trial Balance
Confirm difference
Explain that Trial Balance only identifies the imbalance
Open General Journal and General Ledger for investigation
Avoid guessing the journal unless supporting lines are retrieved
```

Expected answer:

```text
The Trial Balance difference is 50,000. This means total debits and credits do not match for the selected period. Review the General Journal and drill into accounts with unusual totals to identify the source entry.
```

---

## 15. Related Modules

| Module | Relationship |
|---|---|
| Accounting | Parent module for financial reporting. |
| Journal Entries | Source data for Trial Balance. |
| General Journal | Transaction-line drilldown for Trial Balance questions. |
| General Ledger | Account-level drilldown from Trial Balance rows. |
| Chart of Accounts | Provides account code, name, group, and type. |
| Balance Sheet | Uses account balances to show financial position. |
| Profit and Loss | Uses revenue and expense activity to show performance. |
| Cash Flow | Uses cash movement classifications; not the same as Trial Balance. |
| User Roles | Controls access to view, filter, export, print, and open ledger. |

---

## 16. Keywords

Trial Balance:

trial balance, TB, debit credit report, accounting check, books balance, balance check, account totals.

Balance:

balanced, unbalanced, difference, debit total, credit total, account balance, debit balance, credit balance.

Drilldown:

open ledger, expand account, show account movement, source journal, journal lines, transaction detail.

Synonyms:

| Internal Term | User Synonyms |
|---|---|
| Trial Balance | TB, books check, debit credit summary, accounting balance report |
| Total Debit | debit side, debit total, total debits |
| Total Credit | credit side, credit total, total credits |
| Difference | imbalance, variance, gap, out of balance amount |
| Balanced | books balanced, debits equal credits, no difference |
| Account Row | account line, account balance, ledger account summary |

---

## 17. FAQs

Q: Does Trial Balance create journal entries?

A: No. Trial Balance is a report only.

Q: What does `balanced=true` mean?

A: Total debit equals total credit for the selected period.

Q: What does `difference` mean?

A: It is total debit minus total credit.

Q: Which dates are required?

A: `fromDate` and `toDate` are required.

Q: Can `toDate` be before `fromDate`?

A: No. The backend rejects that date range.

Q: Can Trial Balance explain which exact journal caused a problem?

A: Not by itself. Use General Journal or General Ledger drilldown to inspect source entries.

Q: Can Trial Balance filter by account group?

A: The implemented endpoint accepts only date range. Use General Ledger for account group filtering.

Q: Why do liability, equity, and revenue balances use credit-normal calculation?

A: These account groups normally increase with credits, so the report calculates their balance as credit total minus debit total.

Q: Why do asset and expense balances use debit-normal calculation?

A: These account groups normally increase with debits, so the report calculates their balance as debit total minus credit total.

Q: What should I do if Trial Balance is unbalanced?

A: Review General Journal and General Ledger for the selected period, then correct using approved journal workflows.

---

## 18. Common Errors

### Error: From date is required

Cause:

The request did not include `fromDate`.

Resolution:

Provide a valid start date.

### Error: To date is required

Cause:

The request did not include `toDate`.

Resolution:

Provide a valid end date.

### Error: To date cannot be before from date

Cause:

The selected end date is earlier than the start date.

Resolution:

Use an end date on or after the start date.

### Error: No journal data appears

Cause:

There may be no journal lines in the selected period.

Resolution:

Confirm the date range and check whether journals were posted.

### Error: User expects source transactions in Trial Balance

Cause:

Trial Balance shows summarized account totals, not transaction lines.

Resolution:

Open General Ledger or General Journal for transaction detail.

### Error: User expects Trial Balance to fix imbalance

Cause:

Trial Balance is a diagnostic report, not a correction workflow.

Resolution:

Use journal review and approved correction process.

---

## 19. Developer Notes

### Implementation Notes

- Endpoint is implemented in `AccountingReportController`.
- Route is `/api/accounting/reports/trial-balance`.
- Service method is `AccountingReportService.getTrialBalanceReport(fromDate, toDate)`.
- Implementation validates required date range.
- Account rows come from `JournalEntryLineRepository.findTrialBalanceAccounts`.
- Account rows are mapped to `TrialBalanceAccountResponse`.
- Report totals are calculated in service from mapped response rows.
- `difference` is `totalDebit - totalCredit`.
- `balanced` is true only when difference equals zero.
- Balance calculation is based on account group.
- Trial Balance endpoint does not accept account ID, account group, branch, or account type filters.

### Business Events

| Event | Source | Result |
|---|---|---|
| Trial Balance Generated | Accounting report endpoint | Report response returned. |
| Date Range Rejected | Accounting report service | Report request fails validation. |
| Account Row Reviewed | Frontend/user action | User can drill into General Ledger. |
| Unbalanced Report Identified | Trial Balance response | User is directed to journal/ledger investigation. |

Business Event Confidence:

High for report generation and date validation because they are implemented in backend source.

Medium for export, print, and expand-account behavior because permission documentation mentions them but dedicated backend endpoints were not confirmed.

### AI Service Boundary

The AI should:

- Use Trial Balance only for debit/credit equality and account summary questions.
- Use General Ledger for account movement.
- Use General Journal for transaction lines.
- Use Journal Entries for source journal details.
- Avoid claiming Trial Balance creates or corrects entries.
- Avoid guessing the cause of an imbalance without journal evidence.

### Sample Record

Trial Balance Example:

| Field | Value |
|---|---|
| Period | `2026-07-01` to `2026-07-31` |
| Total Debit | `5,000,000` |
| Total Credit | `5,000,000` |
| Difference | `0` |
| Balanced | `true` |

Account Row Example:

| Field | Value |
|---|---|
| Account Code | `1010` |
| Account Name | `Cash` |
| Account Group | `Assets` |
| Account Type | `Cash and Bank` |
| Debit Total | `1,000,000` |
| Credit Total | `250,000` |
| Balance | `750,000` |

---

## 20. Future Improvements

Future Feature:

Dedicated export endpoint for Excel and PDF Trial Balance outputs.

Future Feature:

Branch-level Trial Balance filtering.

Future Feature:

Account group and account type filters on Trial Balance endpoint.

Future Feature:

Direct Trial Balance account drilldown response that includes summarized ledger movements.

Future Feature:

Variance explanation engine that identifies unusual account movements.

Future Feature:

Period close integration so Trial Balance can show closed/open period status.

Future Feature:

AI-generated Trial Balance commentary for management review.
