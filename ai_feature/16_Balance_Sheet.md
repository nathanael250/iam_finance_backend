# Balance Sheet

Knowledge Object Metadata:

| Field | Value |
|---|---|
| Knowledge Object | Balance Sheet |
| Module Number | 16 |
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

The balance sheet endpoint, required parameter, validation, section structure, current-period earnings logic, totals, difference calculation, and balanced flag are implemented directly in the backend accounting report service.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/accounting/controller/AccountingReportController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingReportService.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingReportServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/BalanceSheetReportResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/BalanceSheetSectionResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/BalanceSheetAccountTypeResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/BalanceSheetAccountLineResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/repository/JournalEntryLineRepository.java`
- `api-doc.md`
- `permissions-matrix.md`

---

## 1. Overview

The Balance Sheet module produces a financial position report as of a selected date.

It shows:

- Assets.
- Liabilities.
- Equity.
- Current period earnings.
- Total liabilities and equity.
- Whether the balance sheet balances.

Business objective:

The Balance Sheet helps management understand what the institution owns, what it owes, and the residual equity at a specific point in time.

Why it exists:

Finance teams need a report that summarizes financial position, not only period performance. The Balance Sheet answers the question: "What is the financial position as of this date?"

How it fits into the finance system:

```mermaid
flowchart TD
    A[Journal Entry Lines up to As-Of Date] --> B[Assets]
    A --> C[Liabilities]
    A --> D[Equity]
    E[Revenue and Expenses up to As-Of Date] --> F[Current Period Earnings]
    F --> D
    B --> G[Balance Sheet]
    C --> G
    D --> G
    G --> H[Balance Check]
```

Important business distinction:

Balance Sheet is a report. It does not create accounting entries and does not close accounting periods.

---

## 2. Business Concepts

Balance Sheet:

A financial statement that shows assets, liabilities, and equity as of a specific date.

As-Of Date:

The cutoff date for the report. The implemented endpoint requires `asOfDate`.

Assets:

Resources controlled by the institution, such as cash, bank balances, loans receivable, and fixed assets.

Liabilities:

Obligations owed by the institution.

Equity:

Residual interest after liabilities are deducted from assets.

Current Period Earnings:

The calculated profit or loss from revenue and expense activity up to the as-of date. The backend appends this into the Equity section.

Total Assets:

The sum of all asset account amounts in the report.

Total Liabilities:

The sum of all liability account amounts in the report.

Total Equity:

The sum of equity account amounts plus current period earnings.

Total Liabilities and Equity:

Total liabilities plus total equity.

Difference:

Total assets minus total liabilities and equity.

Balanced:

A boolean result showing whether the Balance Sheet equation balances.

Balance Sheet Equation:

Assets should equal Liabilities plus Equity.

Account Type:

The grouping inside a section, such as Cash and Bank or Fixed Assets.

Account Line:

The individual chart account amount inside an account type.

---

## 3. Database Mapping

AI usage rule:

The AI assistant must not generate database queries for users. It should use backend report services and trusted response models.

Backend Business Service:

| Service | Responsibility |
|---|---|
| `AccountingReportService` | Defines the balance sheet report operation. |
| `AccountingReportServiceImpl` | Validates as-of date, builds Assets/Liabilities/Equity sections, appends current period earnings, and calculates balance check. |
| `JournalEntryLineRepository` | Provides projected account activity used by the report service. |

Trusted Data Provider:

| Data Need | Use This Provider | Trusted Response |
|---|---|---|
| Generate Balance Sheet | `GET /api/accounting/reports/balance-sheet` | `BalanceSheetReportResponse` |
| Explain current earnings | `GET /api/accounting/reports/profit-loss` | `ProfitLossReportResponse` |
| Drill into account movement | `GET /api/accounting/reports/general-ledger/accounts/{accountId}` | `GeneralLedgerReportResponse` |
| Verify debit/credit totals | `GET /api/accounting/reports/trial-balance` | `TrialBalanceReportResponse` |

Primary tables involved through backend services:

| Table | Purpose |
|---|---|
| `journal_entries` | Supplies journal dates for the as-of cutoff. |
| `journal_entry_lines` | Supplies debit and credit activity. |
| `chart_of_accounts` | Supplies account code and name. |
| `account_types` | Supplies account type grouping. |
| `account_groups` | Supplies Assets, Liabilities, and Equity classification. |

AI Knowledge Relationship Map:

```mermaid
flowchart TD
    A[Journal Lines] --> B[Chart Accounts]
    B --> C[Account Groups]
    C --> D[Assets Section]
    C --> E[Liabilities Section]
    C --> F[Equity Section]
    G[Revenue and Expenses] --> H[Current Period Earnings]
    H --> F
    D --> I[Balance Sheet Response]
    E --> I
    F --> I
```

---

## 4. Entity Fields

Balance Sheet is a report module. It does not have its own persistent entity.

### BalanceSheetReportResponse

| Field Name | Data Type | Required | Nullable | Description | Calculation / Source | Example Value |
|---|---:|---|---|---|---|---|
| `asOfDate` | LocalDate | Yes | No | Report cutoff date. | Request parameter. | `2026-07-31` |
| `totalAssets` | BigDecimal | Yes | No | Total assets. | Assets section total. | `10000000.00` |
| `totalLiabilities` | BigDecimal | Yes | No | Total liabilities. | Liabilities section total. | `3500000.00` |
| `totalEquity` | BigDecimal | Yes | No | Total equity including current period earnings. | Equity section total after earnings appended. | `6500000.00` |
| `currentPeriodEarnings` | BigDecimal | Yes | No | Profit/loss up to as-of date. | Revenue minus expenses up to as-of date. | `750000.00` |
| `totalLiabilitiesAndEquity` | BigDecimal | Yes | No | Liabilities plus equity. | `totalLiabilities + totalEquity`. | `10000000.00` |
| `difference` | BigDecimal | Yes | No | Balance check difference. | `totalAssets - totalLiabilitiesAndEquity`. | `0.00` |
| `balanced` | Boolean | Yes | No | Whether the balance sheet balances. | True when difference equals zero. | `true` |
| `sections` | List | Yes | No | Assets, Liabilities, Equity sections. | Built by account group. | Section list |

### BalanceSheetSectionResponse

| Field Name | Data Type | Required | Nullable | Description | Example Value |
|---|---:|---|---|---|---|
| `section` | String | Yes | No | Section name. | `Assets` |
| `total` | BigDecimal | Yes | No | Section total. | `10000000.00` |
| `accountTypes` | List | Yes | No | Account type groups in the section. | Cash and Bank |

### BalanceSheetAccountTypeResponse

| Field Name | Data Type | Required | Nullable | Description | Example Value |
|---|---:|---|---|---|---|
| `accountType` | String | Yes | No | Account type name. | `Cash and Bank` |
| `total` | BigDecimal | Yes | No | Total for the account type. | `2500000.00` |
| `accounts` | List | Yes | No | Account lines under this type. | Cash account |

### BalanceSheetAccountLineResponse

| Field Name | Data Type | Required | Nullable | Description | Example Value |
|---|---:|---|---|---|---|
| `accountId` | Long | No | Yes | Chart account ID. Current Period Earnings line may not have account ID. | `10` |
| `accountCode` | String | No | Yes | Chart account code. Current Period Earnings line may not have account code. | `1010` |
| `accountName` | String | Yes | No | Account name. | `Cash` |
| `amount` | BigDecimal | Yes | No | Account amount on balance sheet. | `2500000.00` |

Balance logic:

| Account Group | Balance Logic |
|---|---|
| Assets | Debit total minus credit total |
| Liabilities | Credit total minus debit total |
| Equity | Credit total minus debit total |

Current Period Earnings logic:

| Component | Logic |
|---|---|
| Revenue | Revenue amount up to as-of date |
| Expenses | Expense amount up to as-of date |
| Current Period Earnings | Revenue minus expenses |
| Equity Section | Current Period Earnings line appended to equity |

---

## 5. Business Workflow

### Workflow 1: Generate Balance Sheet

```mermaid
flowchart TD
    A[User opens Balance Sheet] --> B[Select asOfDate]
    B --> C[Call Balance Sheet endpoint]
    C --> D[Validate asOfDate]
    D --> E[Read Assets, Liabilities, Equity account activity]
    E --> F[Build sections by account group]
    F --> G[Group accounts by account type]
    G --> H[Calculate account amounts]
    H --> I[Calculate current period earnings]
    I --> J[Append earnings to Equity]
    J --> K[Calculate totals]
    K --> L[Calculate difference and balanced flag]
    L --> M[Return BalanceSheetReportResponse]
```

Expected Result:

The user receives a structured financial position report as of the selected date.

### Workflow 2: Interpret Balance Sheet

```mermaid
flowchart TD
    A[Balance Sheet Response] --> B[Review total assets]
    B --> C[Review total liabilities]
    C --> D[Review total equity]
    D --> E[Review current period earnings]
    E --> F[Check difference]
    F --> G{Balanced?}
    G -- Yes --> H[Explain financial position]
    G -- No --> I[Recommend Trial Balance and ledger review]
```

Expected Result:

The AI can explain whether the institution's financial position balances and what the main sections mean.

### Workflow 3: Drill into Balance Sheet Account

```mermaid
flowchart TD
    A[User selects account line] --> B[Use accountId]
    B --> C[Open General Ledger account detail]
    C --> D[Review movements up to as-of date]
    D --> E[Open source journal entries if needed]
```

Expected Result:

Users can trace a balance sheet amount back to ledger movements.

---

## 6. Business Rules

### Implemented Rules

1. `asOfDate` is required.
2. Balance Sheet includes account activity up to the selected as-of date.
3. Balance Sheet includes accounts classified as Assets, Liabilities, and Equity.
4. Assets section is built from asset account group rows.
5. Liabilities section is built from liability account group rows.
6. Equity section is built from equity account group rows.
7. Account lines are grouped by account type inside each section.
8. Asset amounts use debit-minus-credit normal balance logic.
9. Liability amounts use credit-minus-debit normal balance logic.
10. Equity amounts use credit-minus-debit normal balance logic.
11. Current period earnings are calculated from revenue and expenses up to `asOfDate`.
12. Current period earnings are appended to the Equity section.
13. Total assets equals Assets section total.
14. Total liabilities equals Liabilities section total.
15. Total equity equals Equity section total after current period earnings are added.
16. Total liabilities and equity equals total liabilities plus total equity.
17. Difference equals total assets minus total liabilities and equity.
18. `balanced` is true only when difference equals zero.
19. Balance Sheet does not create accounting entries.
20. Balance Sheet does not modify chart accounts.
21. Balance Sheet does not close profit/loss to retained earnings.

### Decision Rules

IF user asks for financial position

THEN use Balance Sheet.

IF user asks what the institution owns

THEN explain Assets.

IF user asks what the institution owes

THEN explain Liabilities.

IF user asks owner residual value

THEN explain Equity.

IF user asks why equity includes profit

THEN explain Current Period Earnings.

IF `balanced` is true

THEN explain that Assets equal Liabilities plus Equity.

IF `balanced` is false

THEN explain the difference and recommend Trial Balance and General Ledger review.

IF user asks why profit appears in Balance Sheet

THEN explain current period earnings are appended to Equity.

IF user asks for income and expense details

THEN use Profit and Loss.

IF user asks for account movement

THEN use General Ledger.

IF user asks for debit/credit equality

THEN use Trial Balance.

### Not Implemented or Not Confirmed

| Feature | Status | Notes |
|---|---|---|
| Comparative Balance Sheet endpoint | Not Implemented | Current endpoint accepts one `asOfDate`. |
| Branch filter | Not Confirmed | Endpoint has no branch parameter. |
| Account group filter | Not Implemented | Endpoint returns fixed sections. |
| Export endpoint | Not Confirmed | Permission exists, but no dedicated export endpoint was confirmed. |
| Print endpoint | Not Confirmed | Permission exists; may be frontend behavior. |
| Period close integration | Not Implemented | Balance Sheet does not check closed periods. |

---

## 7. Validation Rules

Backend validation:

| Validation | Backend Message | AI Explanation |
|---|---|---|
| Missing `asOfDate` | `As of date is required` | Balance Sheet requires a cutoff date. |

Request parameter:

| Parameter | Required | Format | Example |
|---|---|---|---|
| `asOfDate` | Yes | `YYYY-MM-DD` | `2026-07-31` |

Frontend validation:

The frontend should require a valid as-of date before calling the endpoint.

Database constraints:

Balance Sheet relies on valid journal entries, journal lines, chart accounts, account groups, and account types. It does not persist report data.

---

## 8. Permissions

Relevant permissions from `permissions-matrix.md`:

| Permission | Meaning |
|---|---|
| `accounting.balance_sheet.view` | View Balance Sheet. |
| `accounting.balance_sheet.filter` | Filter Balance Sheet by date/period if supported by frontend. |
| `accounting.balance_sheet.export` | Export Balance Sheet if supported. |
| `accounting.balance_sheet.print` | Print Balance Sheet if supported. |

Related permissions:

| Permission | Why It Matters |
|---|---|
| `accounting.general_ledger.view_account` | Needed to drill into account balances. |
| `accounting.trial_balance.view` | Needed to verify debit/credit equality. |
| `accounting.profit_loss.view` | Needed to explain current period earnings. |
| `accounting.general_journal.view` | Needed to inspect source journal lines. |

---

## 9. Accounting Impact

Balance Sheet has no posting impact.

It does not:

- Create journal entries.
- Debit accounts.
- Credit accounts.
- Reverse entries.
- Close revenue and expense accounts.
- Transfer earnings to retained earnings.

It does:

- Summarize posted account activity up to an as-of date.
- Classify accounts into Assets, Liabilities, and Equity.
- Add current period earnings into Equity.
- Check whether Assets equal Liabilities plus Equity.

Accounting interpretation:

Balance Sheet shows financial position at a point in time. It answers what the institution owns, owes, and has as equity on the selected date.

---

## 10. API Documentation

Generate Balance Sheet:

```http
GET /api/accounting/reports/balance-sheet?asOfDate=2026-07-31
Authorization: Bearer <token>
```

Required parameters:

| Parameter | Required | Description | Example |
|---|---|---|---|
| `asOfDate` | Yes | Report cutoff date. | `2026-07-31` |

Success message:

`Balance sheet report retrieved successfully`

Response:

`ApiResponse<BalanceSheetReportResponse>`

Response example:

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

Common error:

| Error | Meaning |
|---|---|
| `As of date is required` | Missing `asOfDate` parameter. |

Related APIs:

```http
GET /api/accounting/reports/profit-loss?fromDate=2026-01-01&toDate=2026-07-31
GET /api/accounting/reports/trial-balance?fromDate=2026-01-01&toDate=2026-07-31
GET /api/accounting/reports/general-ledger/accounts/{accountId}?fromDate=2026-01-01&toDate=2026-07-31
```

---

## 11. AI Tool Mapping

| AI Tool | Use When | Inputs | Output |
|---|---|---|---|
| `getBalanceSheet()` | User asks for financial position. | asOfDate | Balance Sheet report |
| `explainBalanceSheet()` | User wants interpretation of Assets, Liabilities, Equity. | Balance Sheet response | Business explanation |
| `explainCurrentPeriodEarnings()` | User asks why profit appears in Equity. | asOfDate, currentPeriodEarnings | Earnings explanation |
| `checkBalanceSheetEquation()` | User asks whether Balance Sheet balances. | totalAssets, totalLiabilitiesAndEquity, difference | Balance check explanation |
| `getProfitLossForEarnings()` | User wants details behind current earnings. | date range ending asOfDate | Profit/loss response |
| `openLedgerForBalanceSheetAccount()` | User wants account-level detail. | accountId, date range | General Ledger account detail |
| `compareBalanceSheets()` | User asks for comparison. | two as-of dates | Future Feature unless implemented elsewhere |

Tool usage rules:

- Use `getBalanceSheet()` when user asks "financial position", "assets and liabilities", "what do we own", or "balance sheet".
- Use `getProfitLossForEarnings()` when user asks why current period earnings changed.
- Use `openLedgerForBalanceSheetAccount()` when user asks why an account amount appears.
- Use Trial Balance when user asks whether debit equals credit.
- Use Profit and Loss when user asks about revenue, expenses, or profit performance.
- Do not claim comparative Balance Sheet is implemented as a dedicated endpoint.

---

## 12. Navigation

Frontend route:

`/dashboard/accounting/balance-sheet`

Related routes:

| Screen | Route |
|---|---|
| Balance Sheet | `/dashboard/accounting/balance-sheet` |
| General Ledger | `/dashboard/accounting/general-ledger` |
| General Ledger Account Detail | `/dashboard/accounting/general-ledger/:accountId` |
| Trial Balance | `/dashboard/accounting/trial-balance` |
| Profit and Loss | `/dashboard/accounting/profit-loss` |
| General Journal | `/dashboard/accounting/general-journal` |

Navigation context:

If user says:

Open Balance Sheet.

Navigate:

`/dashboard/accounting/balance-sheet`

If user says:

Explain this asset account.

Navigate:

`/dashboard/accounting/general-ledger/:accountId`

If user says:

Explain current period earnings.

Navigate:

`/dashboard/accounting/profit-loss`

---

## 13. Example User Questions

1. Show Balance Sheet as of July 31.
2. What is our financial position today?
3. What are total assets?
4. What are total liabilities?
5. What is total equity?
6. What is current period earnings?
7. Why is current period earnings included in equity?
8. Does the Balance Sheet balance?
9. Why does the Balance Sheet not balance?
10. What is total liabilities and equity?
11. What is the Balance Sheet difference?
12. Show asset accounts.
13. Show liability accounts.
14. Show equity accounts.
15. Show cash on the Balance Sheet.
16. Show loan portfolio on the Balance Sheet.
17. Show fixed assets on the Balance Sheet.
18. Explain this asset balance.
19. Explain this liability balance.
20. Explain this equity balance.
21. Open ledger for this account.
22. Which journal entries caused this asset balance?
23. Why did assets increase?
24. Why did liabilities decrease?
25. Why did equity change?
26. How is Balance Sheet different from Trial Balance?
27. How is Balance Sheet different from Profit and Loss?
28. How is Balance Sheet different from Cash Flow?
29. Does Balance Sheet create journal entries?
30. Does Balance Sheet close revenue accounts?
31. Can I export Balance Sheet?
32. Can I print Balance Sheet?
33. Can Balance Sheet filter by branch?
34. Show Balance Sheet for 2026-08-04.
35. What date do I need for Balance Sheet?
36. Why is as-of date required?
37. What does balanced=true mean?
38. What does difference mean?
39. What report shows profit details?
40. What report verifies debit and credit equality?
41. Why is loan disbursement affecting assets?
42. Why is repayment affecting cash and loans?
43. Why is asset acquisition affecting fixed assets?
44. Why is expense payment not directly shown as expense in Balance Sheet?
45. Where do expenses appear in Balance Sheet?
46. Why are earnings in equity?
47. Show liabilities and equity total.
48. Show Balance Sheet account sections.
49. Compare Balance Sheet to last month.
50. Explain Balance Sheet in simple words.

---

## 14. AI Reasoning Guide

### AI Explanation Rules

If user asks:

Show Balance Sheet.

AI should:

1. Ask for `asOfDate` if missing.
2. Call `getBalanceSheet()`.
3. Return total assets, total liabilities, total equity, current period earnings, difference, and balanced flag.
4. Summarize major sections.
5. Offer drilldown into account lines.

If user asks:

Why does Balance Sheet not balance?

AI should:

1. Retrieve Balance Sheet for the as-of date.
2. Read `difference` and `balanced`.
3. Explain the equation: Assets should equal Liabilities plus Equity.
4. Recommend Trial Balance for debit/credit check.
5. Recommend General Ledger drilldown for unusual account balances.
6. Avoid guessing a source journal without evidence.

If user asks:

Why is current period earnings in Equity?

AI should:

1. Explain that current period earnings are revenue minus expenses up to as-of date.
2. Explain backend appends current period earnings to Equity.
3. Use Profit and Loss if the user wants revenue and expense detail.

If user asks:

Explain an account amount.

AI should:

1. Locate the account line in the Balance Sheet response.
2. Identify section and account type.
3. Explain normal balance logic.
4. Use General Ledger to retrieve transaction detail if needed.

### AI Response Templates

Balance Sheet Summary:

```text
As Of Date:
Total Assets:
Total Liabilities:
Total Equity:
Current Period Earnings:
Total Liabilities and Equity:
Difference:
Balanced:
Interpretation:
Recommended Drilldown:
```

Section Explanation:

```text
Section:
Total:
Major Account Types:
Largest Account Lines:
Business Meaning:
```

Current Period Earnings Explanation:

```text
Current Period Earnings:
Meaning:
How Calculated:
Why It Appears In Equity:
Related Report:
```

Unbalanced Balance Sheet:

```text
Status:
Difference:
Equation:
Likely Investigation Path:
1. Run Trial Balance.
2. Review General Ledger.
3. Inspect source journal entries.
```

### Dataset Pattern

User:

Show Balance Sheet as of 31 July 2026.

AI reasoning:

```text
Use Balance Sheet
Set asOfDate 2026-07-31
Read totals and sections
Check balanced flag
Summarize financial position
Offer account drilldown
```

Expected answer:

```text
As of 2026-07-31, the Balance Sheet shows total assets, total liabilities, total equity, current period earnings, and whether Assets equal Liabilities plus Equity.
```

User:

Why is equity higher?

AI reasoning:

```text
Retrieve Balance Sheet
Review Equity section
Check currentPeriodEarnings
If earnings are significant, explain profit impact
Use Profit and Loss for revenue and expense details
```

Expected answer:

```text
Equity includes current period earnings. If profit increased up to the as-of date, the Equity section increases through the Current Period Earnings line.
```

---

## 15. Related Modules

| Module | Relationship |
|---|---|
| Accounting | Parent module for financial reports. |
| Journal Entries | Source data for Balance Sheet account activity. |
| Chart of Accounts | Supplies account classifications. |
| Trial Balance | Verifies debit and credit equality before interpreting reports. |
| General Ledger | Provides account-level drilldown. |
| General Journal | Provides source journal line detail. |
| Profit and Loss | Explains current period earnings. |
| Cash Flow | Explains cash movement separately from financial position. |
| Assets | Fixed asset acquisitions and disposals affect Balance Sheet. |
| Loan Disbursement | Loan portfolio and cash/bank changes affect Balance Sheet. |
| Repayments | Cash and loan principal changes affect Balance Sheet. |
| User Roles | Controls view, filter, export, and print access. |

---

## 16. Keywords

Balance Sheet:

balance sheet, statement of financial position, financial position, assets, liabilities, equity, as-of date.

Sections:

assets, liabilities, equity, current period earnings, total assets, total liabilities, total equity, total liabilities and equity.

Checks:

balanced, difference, balance sheet equation, assets equal liabilities plus equity, not balancing, imbalance.

Synonyms:

| Internal Term | User Synonyms |
|---|---|
| Balance Sheet | financial position, position statement, assets and liabilities report |
| Assets | what we own, resources, cash, bank, loans receivable, fixed assets |
| Liabilities | what we owe, obligations, debts, payables |
| Equity | net worth, capital, residual interest, owner funds |
| Current Period Earnings | current profit, retained profit for period, earnings, net income |
| As-Of Date | cutoff date, report date, position date |

---

## 17. FAQs

Q: Does Balance Sheet create journal entries?

A: No. It is a report.

Q: What date does Balance Sheet use?

A: It uses a required `asOfDate`.

Q: What does Balance Sheet show?

A: Assets, liabilities, equity, current period earnings, and whether the report balances.

Q: What is the Balance Sheet equation?

A: Assets should equal Liabilities plus Equity.

Q: What does `balanced=true` mean?

A: The difference between total assets and total liabilities plus equity is zero.

Q: What is current period earnings?

A: Revenue minus expenses up to the as-of date.

Q: Why is current period earnings in Equity?

A: The backend appends current period earnings to Equity so unclosed profit or loss is reflected in financial position.

Q: Should I use Balance Sheet to see profit?

A: Use Profit and Loss for profit details. Balance Sheet only includes the resulting current period earnings.

Q: Should I use Balance Sheet to check debits and credits?

A: Use Trial Balance for debit and credit equality.

Q: Should I use Balance Sheet to see transactions?

A: Use General Ledger or General Journal.

---

## 18. Common Errors

### Error: As of date is required

Cause:

The request did not include `asOfDate`.

Resolution:

Provide a valid as-of date.

### Error: User expects date range

Cause:

Balance Sheet is an as-of-date report, not a period range report.

Resolution:

Use one cutoff date. Use Profit and Loss or Cash Flow for period performance/movement.

### Error: User expects transaction detail

Cause:

Balance Sheet shows summarized account lines, not every transaction.

Resolution:

Open General Ledger for the account.

### Error: User expects Balance Sheet to explain profit

Cause:

Balance Sheet includes current period earnings but does not break down revenue and expenses.

Resolution:

Use Profit and Loss to explain earnings.

### Error: Balance Sheet not balancing

Cause:

Total assets do not equal total liabilities plus equity.

Resolution:

Run Trial Balance, inspect General Ledger, and review source journal entries.

---

## 19. Developer Notes

### Implementation Notes

- Endpoint is implemented in `AccountingReportController`.
- Route is `/api/accounting/reports/balance-sheet`.
- Request parameter is `asOfDate`.
- Service method is `AccountingReportService.getBalanceSheetReport(asOfDate)`.
- Missing as-of date throws `BadRequestException`.
- Balance Sheet sections are fixed as Assets, Liabilities, and Equity.
- Account rows are grouped by account type inside each section.
- Current period earnings are calculated using profit/loss logic up to the as-of date.
- Current period earnings are appended to the Equity section as account type `Current Earnings`.
- The Current Period Earnings line has account name but may not have account ID or account code.
- `difference` is calculated as total assets minus total liabilities and equity.
- `balanced` is true when difference equals zero.
- The endpoint does not accept branch, account group, account type, or comparative period parameters.

### Business Events

| Event | Source | Result |
|---|---|---|
| Balance Sheet Generated | Accounting report endpoint | Financial position report returned. |
| Missing As-Of Date | Accounting report service | Request rejected. |
| Current Earnings Appended | Accounting report service | Equity section includes earnings line. |
| Account Line Reviewed | User/frontend | User can drill into General Ledger. |
| Unbalanced Balance Sheet Identified | Balance Sheet response | User should verify Trial Balance and ledger details. |

Business Event Confidence:

High for report generation, as-of-date validation, current earnings append, and balance check because they are implemented in backend source.

Medium for export and print behavior because permission documentation mentions them but dedicated backend endpoints were not confirmed.

### AI Service Boundary

The AI should:

- Use Balance Sheet for financial position.
- Use Profit and Loss for revenue, expenses, and current earnings explanation.
- Use Trial Balance for debit/credit equality.
- Use General Ledger for account movement.
- Avoid claiming Balance Sheet posts or closes entries.
- Avoid claiming comparative or branch-filtered Balance Sheet is implemented.

### Sample Record

Balance Sheet Example:

| Field | Value |
|---|---|
| As Of Date | `2026-07-31` |
| Total Assets | `10,000,000` |
| Total Liabilities | `3,500,000` |
| Total Equity | `6,500,000` |
| Current Period Earnings | `750,000` |
| Total Liabilities and Equity | `10,000,000` |
| Difference | `0` |
| Balanced | `true` |

Account Line Example:

| Field | Value |
|---|---|
| Section | `Assets` |
| Account Type | `Cash and Bank` |
| Account Code | `1010` |
| Account Name | `Cash` |
| Amount | `2,500,000` |

---

## 20. Future Improvements

Future Feature:

Comparative Balance Sheet endpoint for two or more as-of dates.

Future Feature:

Branch-level Balance Sheet filtering.

Future Feature:

Account group and account type filters.

Future Feature:

Direct account drilldown payload embedded in Balance Sheet response.

Future Feature:

Export endpoints for Excel and PDF.

Future Feature:

Period close integration and closed-period labels.

Future Feature:

AI-generated management commentary for financial position.
