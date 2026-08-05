# Profit & Loss

Knowledge Object Metadata:

| Field | Value |
|---|---|
| Knowledge Object | Profit & Loss |
| Module Number | 18 |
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

The Profit & Loss endpoint, date validation, revenue/expense section construction, net profit/loss calculation, and response DTOs are implemented directly in the backend accounting report service.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/accounting/controller/AccountingReportController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingReportService.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingReportServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/ProfitLossReportResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/ProfitLossSectionResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/ProfitLossAccountTypeResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/dto/response/ProfitLossAccountLineResponse.java`
- `src/main/java/org/example/iam_charity_backend/accounting/repository/JournalEntryLineRepository.java`
- `api-doc.md`
- `permissions-matrix.md`

---

## 1. Overview

The Profit & Loss module reports financial performance over a selected date range.

It shows whether the institution made a profit, made a loss, or broke even by comparing recognized revenue against recognized expenses.

Business objective:

Help management understand income, costs, and net performance for a period.

Why it exists:

Loan interest, fees, penalties, expenses, depreciation, gains, losses, and manual journals can affect operating performance. Profit & Loss summarizes these effects so the business can understand profitability.

How it fits into the finance system:

```mermaid
flowchart TD
    A[Journal Entry Lines] --> B[Revenue Accounts]
    A --> C[Expense Accounts]
    B --> D[Total Revenue]
    C --> E[Total Expenses]
    D --> F[Net Profit or Loss]
    E --> F
```

Important business distinction:

Profit & Loss is a report. It does not create accounting entries. It summarizes existing posted journal entry lines that belong to Revenue or Expenses account groups.

---

## 2. Business Concepts

Profit & Loss Statement:

A financial report that summarizes income and expenses during a reporting period.

Revenue:

Income recognized from the institution's operating and non-operating activities during the reporting period.

Examples:

- Interest on Loans.
- Fee and Commission on Loans.
- Penalty on Loans.
- Non-operating Revenue.
- Gain on Asset Disposal.

Expense:

Costs recognized during the reporting period to operate the institution, manage assets, recognize losses, or support lending activities.

Examples:

- Payroll Expenses.
- Rent Expense.
- Utilities Expense.
- Fuel and Transport Expense.
- Bank Charges.
- Depreciation and Amortization Expenses.
- Loss on Asset Disposal.

Total Revenue:

The total of all Revenue section account amounts in the selected period.

Total Expenses:

The total of all Expenses section account amounts in the selected period.

Net Profit:

The result when total revenue is greater than total expenses.

Net Loss:

The result when total expenses are greater than total revenue.

Break Even:

The result when total revenue equals total expenses.

Reporting Period:

The date range selected by `fromDate` and `toDate`.

Account Type:

The grouping under Revenue or Expenses, used to organize report lines.

Account Line:

An individual chart account amount inside a Profit & Loss account type.

Current Period Earnings:

The same revenue-minus-expenses concept is used by the Balance Sheet service to append current period earnings into Equity.

---

## 3. Database Mapping

AI usage rule:

The AI assistant must not generate database queries for users. It should use the backend Profit & Loss endpoint and trusted response models.

Backend Business Service:

| Service | Responsibility |
|---|---|
| `AccountingReportService` | Defines the Profit & Loss report operation. |
| `AccountingReportServiceImpl` | Validates date range, builds Revenue and Expenses sections, calculates totals, and returns net profit/loss. |
| `JournalEntryLineRepository` | Provides projected account activity used by the report service. |

Trusted Data Provider:

| Data Need | Use This Provider | Trusted Response |
|---|---|---|
| Generate Profit & Loss | `GET /api/accounting/reports/profit-loss` | `ProfitLossReportResponse` |
| Explain account movement | `GET /api/accounting/reports/general-ledger/accounts/{accountId}` | `GeneralLedgerReportResponse` |
| Inspect source journal lines | `GET /api/accounting/reports/general-journal` | `PageResponse<GeneralJournalLineResponse>` |
| Explain current earnings in Balance Sheet | `GET /api/accounting/reports/balance-sheet` | `BalanceSheetReportResponse` |

Primary tables involved through backend services:

| Table | Purpose |
|---|---|
| `journal_entries` | Supplies journal dates for period filtering. |
| `journal_entry_lines` | Supplies debit and credit activity. |
| `chart_of_accounts` | Supplies account code and name. |
| `account_types` | Supplies account type grouping. |
| `account_groups` | Supplies Revenue and Expenses classification. |

AI Knowledge Relationship Map:

```mermaid
flowchart TD
    A[Journal Lines] --> B[Chart Accounts]
    B --> C[Account Groups]
    C --> D[Revenue Section]
    C --> E[Expenses Section]
    D --> F[Total Revenue]
    E --> G[Total Expenses]
    F --> H[Net Profit Loss]
    G --> H
```

---

## 4. Entity Fields

Profit & Loss is a report module. It does not have its own persistent entity.

### ProfitLossReportResponse

| Field Name | Data Type | Required | Nullable | Description | Calculation / Source | Example Value |
|---|---:|---|---|---|---|---|
| `fromDate` | LocalDate | Yes | No | Start of reporting period. | Request parameter. | `2026-07-01` |
| `toDate` | LocalDate | Yes | No | End of reporting period. | Request parameter. | `2026-07-31` |
| `totalRevenue` | BigDecimal | Yes | No | Total Revenue section amount. | Revenue section total. | `9000000.00` |
| `totalExpenses` | BigDecimal | Yes | No | Total Expenses section amount. | Expenses section total. | `4600000.00` |
| `netProfitLoss` | BigDecimal | Yes | No | Net result for period. | `totalRevenue - totalExpenses`. | `4400000.00` |
| `sections` | List | Yes | No | Revenue and Expenses sections. | Built by account group. | Section list |

### ProfitLossSectionResponse

| Field Name | Data Type | Required | Nullable | Description | Example Value |
|---|---:|---|---|---|---|
| `section` | String | Yes | No | Section name. | `Revenue` |
| `total` | BigDecimal | Yes | No | Section total. | `9000000.00` |
| `accountTypes` | List | Yes | No | Account type groupings. | Revenue from Loans |

### ProfitLossAccountTypeResponse

| Field Name | Data Type | Required | Nullable | Description | Example Value |
|---|---:|---|---|---|---|
| `accountType` | String | Yes | No | Account type name. | `Revenue from Loan` |
| `total` | BigDecimal | Yes | No | Total for account type. | `8500000.00` |
| `accounts` | List | Yes | No | Account lines under type. | Interest on Loans |

### ProfitLossAccountLineResponse

| Field Name | Data Type | Required | Nullable | Description | Example Value |
|---|---:|---|---|---|---|
| `accountId` | Long | Yes | No | Chart account ID. | `15` |
| `accountCode` | String | Yes | No | Chart account code. | `4010` |
| `accountName` | String | Yes | No | Chart account name. | `Interest on Loans` |
| `amount` | BigDecimal | Yes | No | Calculated report amount. | `8500000.00` |

Implemented formulas:

| Metric | Formula |
|---|---|
| Revenue amount | Credit amount minus debit amount for Revenue accounts. |
| Expense amount | Debit amount minus credit amount for Expenses accounts. |
| Net Profit/Loss | Total Revenue minus Total Expenses. |

---

## 5. Business Workflow

### Workflow 1: Generate Profit & Loss

```mermaid
flowchart TD
    A[User opens Profit and Loss] --> B[Select fromDate]
    B --> C[Select toDate]
    C --> D[Call Profit Loss endpoint]
    D --> E[Validate date range]
    E --> F[Read Revenue and Expenses activity]
    F --> G[Build Revenue section]
    F --> H[Build Expenses section]
    G --> I[Calculate total revenue]
    H --> J[Calculate total expenses]
    I --> K[Calculate net profit loss]
    J --> K
    K --> L[Return report]
```

Profit & Loss structure:

```text
Revenue
- Loan Interest Income
- Fee and Commission Income
- Penalty Income
- Gain on Asset Disposal
- Other Revenue

Total Revenue

Expenses
- Payroll
- Rent
- Utilities
- Fuel and Transport
- Bank Charges
- Depreciation and Amortization
- Loss on Asset Disposal
- Other Operating Expenses

Total Expenses

Net Profit or Net Loss
```

### Workflow 2: Interpret Performance

```mermaid
flowchart TD
    A[Profit Loss Response] --> B[Review revenue]
    B --> C[Review expenses]
    C --> D[Compare totals]
    D --> E{Revenue greater than expenses?}
    E -- Yes --> F[Net Profit]
    E -- No --> G{Revenue less than expenses?}
    G -- Yes --> H[Net Loss]
    G -- No --> I[Break Even]
```

### Workflow 3: Drill into Revenue or Expense

```mermaid
flowchart TD
    A[User selects account line] --> B[Use accountId]
    B --> C[Open General Ledger account detail]
    C --> D[Review journal movements]
    D --> E[Open source journal entries]
```

### Business Scenarios

Scenario 1: Manager wants to know whether July was profitable.

Steps:

1. Open Profit & Loss.
2. Select `fromDate` as `2026-07-01`.
3. Select `toDate` as `2026-07-31`.
4. Generate the report.
5. Review Total Revenue.
6. Review Total Expenses.
7. Review Net Profit/Loss.
8. Drill into the largest revenue and expense accounts if needed.

Expected Result:

Management understands whether the institution made profit, made loss, or broke even in July.

Scenario 2: Accountant investigates low profit.

Steps:

1. Generate Profit & Loss for the selected period.
2. Compare Total Revenue against Total Expenses.
3. Review revenue account types.
4. Review expense account types.
5. Identify the largest expense accounts.
6. Open General Ledger for those accounts.
7. Inspect journal source references.

Expected Result:

The accountant can explain whether low profit came from reduced income, higher expenses, or both.

Scenario 3: Loan income is missing from the report.

Steps:

1. Generate Profit & Loss.
2. Check Revenue section.
3. Look for Interest on Loans, Fees, or Penalties.
4. If missing, inspect repayment journal entries.
5. Confirm repayment posting credited Revenue accounts.
6. Confirm chart account classification is Revenue.

Expected Result:

The user understands whether the issue is missing posting, wrong account classification, or no income activity in the period.

Scenario 4: Expense appears too high.

Steps:

1. Generate Profit & Loss.
2. Open Expenses section.
3. Identify the account type with the highest total.
4. Open account lines under that type.
5. Drill into General Ledger for the largest account.
6. Review source journal lines and references.

Expected Result:

The finance team can explain which expense category drove the total.

Scenario 5: Management asks why Balance Sheet equity changed.

Steps:

1. Open Balance Sheet for the as-of date.
2. Read Current Period Earnings.
3. Open Profit & Loss ending on the same date.
4. Compare Total Revenue and Total Expenses.
5. Explain that current earnings come from Profit & Loss.

Expected Result:

Management understands how performance affects the Equity section.

Events affecting Profit & Loss:

| Business Event | Possible P&L Effect | Explanation |
|---|---|---|
| Loan repayment received | Revenue may increase | Interest, fees, or penalties credited during repayment can appear as Revenue. |
| Manual journal posted to Revenue | Revenue may increase or decrease | Manual journals can affect P&L if they use Revenue accounts. |
| Manual journal posted to Expenses | Expenses may increase or decrease | Manual journals can affect P&L if they use Expense accounts. |
| Expense payment posted | Expenses increase | Paid expenses debit mapped expense accounts. |
| Asset depreciation posted | Expenses increase if implemented in journal posting | Depreciation expense belongs in Expenses when posted. |
| Asset disposal gain posted | Revenue increases | Gain on asset disposal is a Revenue-type account. |
| Asset disposal loss posted | Expenses increase | Loss on asset disposal is an Expense-type account. |
| Loan disbursement posted | Usually no direct P&L effect | Disbursement affects loan asset and cash/bank, not Revenue or Expenses. |
| Principal repayment posted | Usually no direct P&L effect | Principal reduces loan asset; interest/fees/penalties affect P&L. |

Report interpretation examples:

| Situation | Interpretation |
|---|---|
| Revenue is high and expenses are stable | Profit usually improves. |
| Revenue is flat and expenses increase | Profit decreases. |
| Revenue decreases and expenses remain stable | Profit decreases. |
| Expenses exceed revenue | Report shows net loss. |
| Revenue equals expenses | Institution breaks even. |
| Interest income is low | Review repayment activity and income account postings. |
| Expense total is unexpectedly high | Drill into expense account lines and ledger detail. |

---

## 6. Business Rules

### Implemented Rules

1. `fromDate` is required.
2. `toDate` is required.
3. `toDate` cannot be before `fromDate`.
4. Report includes Revenue account group activity.
5. Report includes Expenses account group activity.
6. Report excludes Assets, Liabilities, and Equity account groups.
7. Revenue accounts use credit-minus-debit amount logic.
8. Expense accounts use debit-minus-credit amount logic.
9. Revenue section total is sum of revenue account type totals.
10. Expenses section total is sum of expense account type totals.
11. Net profit/loss is total revenue minus total expenses.
12. Positive net profit/loss means profit.
13. Negative net profit/loss means loss.
14. Zero net profit/loss means break even.
15. Report sections are returned as Revenue and Expenses.
16. Report does not create accounting entries.
17. Report does not modify revenue or expense accounts.

### Decision Rules

IF totalRevenue > totalExpenses

THEN report Net Profit.

IF totalRevenue < totalExpenses

THEN report Net Loss.

IF totalRevenue = totalExpenses

THEN report Break Even.

IF user asks why profit decreased

THEN compare revenue and expense sections and identify major movements from account lines.

IF user asks why profit is negative

THEN explain that expenses exceed revenue and drill into expense accounts.

IF user asks for financial position

THEN use Balance Sheet instead.

IF user asks for debit/credit equality

THEN use Trial Balance instead.

IF user asks for cash movement

THEN use Cash Flow instead.

IF user asks whether loan disbursement created profit

THEN explain that disbursement usually affects assets and cash/bank, not Profit & Loss.

IF user asks whether repayment created profit

THEN explain that only the interest, fee, and penalty portions affect Revenue; principal affects the loan asset.

IF user asks why an account is missing

THEN check whether the chart account belongs to Revenue or Expenses.

IF user asks why current period earnings changed in Balance Sheet

THEN use Profit & Loss to explain the Revenue and Expenses behind that earnings value.

### Not Implemented or Not Confirmed

| Feature | Status | Notes |
|---|---|---|
| Comparative Profit & Loss endpoint | Not Implemented | Current endpoint accepts one date range. |
| Branch filter | Not Confirmed | Endpoint has no branch parameter. |
| Account group filter | Not Implemented | Endpoint is fixed to Revenue and Expenses. |
| Export endpoint | Not Confirmed | Permission exists, but no dedicated export endpoint was confirmed. |
| Print endpoint | Not Confirmed | Permission exists; may be frontend behavior. |

---

## 7. Validation Rules

Backend validation:

| Validation | Backend Message | AI Explanation |
|---|---|---|
| Missing `fromDate` | `From date is required` | The report needs a start date. |
| Missing `toDate` | `To date is required` | The report needs an end date. |
| `toDate` before `fromDate` | `To date cannot be before from date` | The selected period is invalid. |

Request parameters:

| Parameter | Required | Format | Example |
|---|---|---|---|
| `fromDate` | Yes | `YYYY-MM-DD` | `2026-07-01` |
| `toDate` | Yes | `YYYY-MM-DD` | `2026-07-31` |

Frontend validation:

The frontend should require both dates and prevent `toDate` from being earlier than `fromDate`.

Database constraints:

Profit & Loss relies on valid journal entries, journal lines, chart accounts, account groups, and account types.

---

## 8. Permissions

Relevant permissions from `permissions-matrix.md`:

| Permission | Meaning |
|---|---|
| `accounting.profit_loss.view` | View Profit & Loss report. |
| `accounting.profit_loss.filter` | Filter Profit & Loss by period. |
| `accounting.profit_loss.export` | Export report if supported. |
| `accounting.profit_loss.print` | Print report if supported. |

Related permissions:

| Permission | Why It Matters |
|---|---|
| `accounting.general_ledger.view_account` | Needed to drill into account lines. |
| `accounting.general_journal.view` | Needed to inspect source journal lines. |
| `accounting.balance_sheet.view` | Needed to view current period earnings in financial position. |

---

## 9. Accounting Impact

Profit & Loss has no posting impact.

It does not:

- Create journal entries.
- Debit accounts.
- Credit accounts.
- Close revenue or expense accounts.
- Transfer profit to equity.

It does:

- Summarize Revenue account activity.
- Summarize Expenses account activity.
- Calculate net profit or loss.
- Provide current-period performance insight.

Accounting interpretation:

Profit & Loss measures performance over time. It is different from Balance Sheet, which measures financial position at one date.

Accounting source behavior:

| Source | P&L Treatment |
|---|---|
| Revenue account credit | Increases Revenue. |
| Revenue account debit | Reduces Revenue. |
| Expense account debit | Increases Expenses. |
| Expense account credit | Reduces Expenses. |
| Asset account movement | Excluded from Profit & Loss. |
| Liability account movement | Excluded from Profit & Loss. |
| Equity account movement | Excluded from Profit & Loss. |

Report relationships:

| Report | What It Answers | Relationship to P&L |
|---|---|---|
| Profit & Loss | Did we make profit or loss over a period? | Primary performance report. |
| Balance Sheet | What is our position as of a date? | Includes current period earnings derived from P&L logic. |
| Cash Flow | What cash came in and went out? | Different from profit because not all income/expense is cash timing. |
| Trial Balance | Do debit and credit totals balance? | Validates accounting totals but does not explain performance. |
| General Ledger | What happened in one account? | Drilldown source for P&L account lines. |

---

## 10. API Documentation

Generate Profit & Loss:

```http
GET /api/accounting/reports/profit-loss?fromDate=2026-07-01&toDate=2026-07-31
Authorization: Bearer <token>
```

Success message:

`Profit and loss report retrieved successfully`

Response:

`ApiResponse<ProfitLossReportResponse>`

Response example:

```json
{
  "fromDate": "2026-07-01",
  "toDate": "2026-07-31",
  "totalRevenue": 9000000,
  "totalExpenses": 4600000,
  "netProfitLoss": 4400000,
  "sections": [
    {
      "section": "Revenue",
      "total": 9000000,
      "accountTypes": [
        {
          "accountType": "Revenue from Loan",
          "total": 8500000,
          "accounts": [
            {
              "accountId": 15,
              "accountCode": "4010",
              "accountName": "Interest on Loans",
              "amount": 8500000
            }
          ]
        }
      ]
    }
  ]
}
```

Sample management-style output:

```text
Profit & Loss
Period: 2026-07-01 to 2026-07-31

Revenue
Loan Interest Income              8,500,000
Fee and Commission Income           180,000
Penalty Income                      320,000
--------------------------------------------
Total Revenue                     9,000,000

Expenses
Payroll Expenses                  3,000,000
Rent Expense                        900,000
Utilities Expense                   300,000
Fuel and Transport                  150,000
Depreciation Expense                250,000
--------------------------------------------
Total Expenses                    4,600,000

Net Profit                        4,400,000
```

Sample loss output:

```text
Profit & Loss
Period: 2026-08-01 to 2026-08-31

Total Revenue                     2,800,000
Total Expenses                    3,250,000
--------------------------------------------
Net Loss                           -450,000
```

Sample break-even output:

```text
Profit & Loss
Period: 2026-09-01 to 2026-09-30

Total Revenue                     3,000,000
Total Expenses                    3,000,000
--------------------------------------------
Break Even                                0
```

---

## 11. AI Tool Mapping

| AI Tool | Use When | Inputs | Output |
|---|---|---|---|
| `getProfitLoss()` | User asks for income statement, profit, loss, revenue, or expenses. | fromDate, toDate | Profit & Loss report |
| `getProfitSummary()` | User wants a concise performance summary. | Profit & Loss response | Summary |
| `getRevenueBreakdown()` | User asks what income came from. | Profit & Loss sections | Revenue lines |
| `getExpenseBreakdown()` | User asks where money was spent. | Profit & Loss sections | Expense lines |
| `explainProfitChange()` | User asks why profit changed. | current and comparison reports if available | Explanation |
| `openLedgerForProfitLossAccount()` | User wants source movement for a line. | accountId, date range | General Ledger account detail |
| `explainRevenueShortfall()` | User asks why income is low. | revenue section, ledger drilldown | Revenue explanation |
| `explainExpenseIncrease()` | User asks why costs are high. | expense section, ledger drilldown | Expense explanation |
| `explainCurrentPeriodEarnings()` | User asks why Balance Sheet equity changed. | P&L response, Balance Sheet response | Earnings explanation |
| `classifyProfitLossQuestion()` | User asks a vague performance question. | user request | report/tool selection |

Tool usage rules:

- Use Profit & Loss for performance, income, expenses, profit, or loss.
- Use Balance Sheet for assets, liabilities, and equity.
- Use Cash Flow for receipts and payments.
- Use General Ledger for account-level movement.
- Do not claim comparison is implemented as one endpoint.
- Ask for a date range when the user gives no period.
- Use account lines returned by the report before naming a specific revenue or expense driver.
- Avoid saying cash increased just because profit increased; use Cash Flow for cash movement.

---

## 12. Navigation

Frontend route:

`/dashboard/accounting/profit-loss`

Related routes:

| Screen | Route |
|---|---|
| Profit & Loss | `/dashboard/accounting/profit-loss` |
| General Ledger | `/dashboard/accounting/general-ledger` |
| General Ledger Account Detail | `/dashboard/accounting/general-ledger/:accountId` |
| Balance Sheet | `/dashboard/accounting/balance-sheet` |
| General Journal | `/dashboard/accounting/general-journal` |

---

## 13. Example User Questions

1. Show Profit & Loss for July.
2. Did we make profit this month?
3. Why is profit negative?
4. What is total revenue?
5. What are total expenses?
6. Show revenue breakdown.
7. Show expense breakdown.
8. Which account produced most revenue?
9. Which expense is highest?
10. Why did profit decrease?
11. Why did expenses increase?
12. Why is interest income low?
13. Why is penalty income high?
14. Show Profit & Loss from January to July.
15. What is net profit?
16. What is net loss?
17. Are we breaking even?
18. Explain Profit & Loss in simple terms.
19. Does Profit & Loss create journal entries?
20. Does repayment affect Profit & Loss?
21. Does loan disbursement affect Profit & Loss?
22. Does an expense payment affect Profit & Loss?
23. Does asset depreciation affect Profit & Loss?
24. Does asset disposal gain affect Profit & Loss?
25. Open ledger for interest income.
26. Show source journal lines for rent expense.
27. What report should I use for financial position?
28. What report should I use for cash movement?
29. What report should I use to check if books balance?
30. Can I export Profit & Loss?
31. Why is revenue lower than last month?
32. Why are expenses higher than last month?
33. What caused the net loss?
34. What caused the net profit?
35. Which income accounts are included?
36. Which expense accounts are included?
37. Why is loan principal not revenue?
38. Why is loan disbursement not income?
39. Why is principal repayment not profit?
40. Why does interest repayment show as income?
41. Why do fees show as income?
42. Why do penalties show as income?
43. Which account should I check for interest income?
44. Which account should I check for bank charges?
45. How do expenses affect current earnings?
46. How does Profit & Loss affect Balance Sheet?
47. Show me the largest five expenses.
48. Show me the largest five revenue accounts.
49. Did operating expenses exceed revenue?
50. Did loan income cover expenses?
51. What is our operating performance?
52. Show me income by account type.
53. Show me expenses by account type.
54. What is the difference between revenue and cash receipts?
55. What is the difference between expense and cash payment?
56. What journal entries affected penalty income?
57. What journal entries affected payroll expense?
58. Is asset disposal gain included in Profit & Loss?
59. Is asset disposal loss included in Profit & Loss?
60. How should I explain this Profit & Loss to management?

---

## 14. AI Reasoning Guide

### AI Explanation Rules

If user asks:

Did we make profit?

AI should:

1. Ask for `fromDate` and `toDate` if missing.
2. Call `getProfitLoss()`.
3. Compare total revenue and total expenses.
4. State profit, loss, or break even.
5. Highlight major revenue and expense sections.

If user asks:

Why is profit negative?

AI should:

1. Retrieve Profit & Loss.
2. Confirm total expenses exceed total revenue.
3. Identify largest expense lines.
4. Check whether revenue is unusually low.
5. Recommend ledger drilldown for source transactions.

If user asks:

Why did profit change?

AI should:

1. Retrieve current period report.
2. Retrieve comparison period only if user provides or approves comparison dates.
3. Compare revenue and expense movements.
4. Explain major drivers.

If user asks:

Does this transaction affect Profit & Loss?

AI should:

1. Identify the accounts used by the transaction.
2. Check whether the accounts belong to Revenue or Expenses.
3. If yes, explain the P&L effect.
4. If no, explain that the transaction affects another report such as Balance Sheet or Cash Flow.

If user asks:

Why is loan disbursement missing from Profit & Loss?

AI should:

1. Explain loan disbursement is normally an asset/cash movement.
2. Explain it increases the loan asset and reduces cash/bank.
3. State that interest, fees, and penalties from repayment are the normal loan-related P&L items.

If user asks:

Why does Balance Sheet show current period earnings?

AI should:

1. Explain current period earnings are derived from Profit & Loss.
2. Explain the backend uses revenue minus expenses up to the as-of date.
3. Direct the user to Profit & Loss for the detailed breakdown.

### AI Response Templates

Profit & Loss Summary:

```text
Period:
Total Revenue:
Total Expenses:
Net Profit/Loss:
Status:
Main Drivers:
Recommended Drilldown:
```

Revenue Breakdown:

```text
Revenue Total:
Largest Revenue Accounts:
Business Meaning:
```

Expense Breakdown:

```text
Expense Total:
Largest Expense Accounts:
Business Meaning:
```

Performance Driver Explanation:

```text
Question:
Period:
Primary Driver:
Revenue Movement:
Expense Movement:
Evidence From Report:
Recommended Drilldown:
```

Report Selection Explanation:

```text
Use Profit & Loss for:
- Revenue
- Expenses
- Profit
- Loss
- Performance over time

Use another report when:
- User asks for assets/liabilities/equity: Balance Sheet
- User asks for cash receipts/payments: Cash Flow
- User asks if books balance: Trial Balance
- User asks transaction detail: General Journal or General Ledger
```

### Dataset Pattern

User:

Why did we make a loss in July?

AI reasoning:

```text
Retrieve Profit & Loss for July
Compare total revenue and total expenses
Identify largest expense accounts
Check revenue accounts
Explain loss driver without inventing unreturned data
```

Expected answer:

```text
The institution made a loss because total expenses exceeded total revenue for the selected period.
```

User:

Why is loan disbursement not showing as income?

AI reasoning:

```text
Classify loan disbursement
Recognize disbursement affects loan asset and source cash/bank
Explain Profit & Loss includes Revenue and Expenses only
Mention repayment interest, fees, and penalties are P&L revenue items
```

Expected answer:

```text
Loan disbursement is not income. It increases the loan asset and reduces the source cash or bank account. Profit & Loss will normally show loan income when repayments post interest, fees, or penalties to Revenue accounts.
```

User:

Explain why equity increased on the Balance Sheet.

AI reasoning:

```text
Retrieve Balance Sheet
Read currentPeriodEarnings
Retrieve Profit & Loss ending on the same as-of date if detail is needed
Explain that earnings flow into Equity as current period earnings
```

Expected answer:

```text
Equity increased because current period earnings are included in the Equity section. Those earnings come from Profit & Loss: total revenue minus total expenses up to the as-of date.
```

---

## 15. Related Modules

| Module | Relationship |
|---|---|
| Accounting | Parent reporting module. |
| Journal Entries | Source data for Profit & Loss. |
| Chart of Accounts | Account classification determines inclusion. |
| General Ledger | Drilldown into revenue and expense accounts. |
| Balance Sheet | Uses current period earnings in Equity. |
| Cash Flow | Explains cash movement, not profit. |
| Repayments | Interest, fees, and penalties can affect revenue. |
| Expenses | Paid or posted expenses affect expense accounts. |
| Assets | Depreciation and disposal gains/losses can affect report. |

---

## 16. Keywords

profit and loss, P&L, income statement, performance report, revenue, income, expenses, costs, net profit, net loss, break even, profitability, operating performance.

Synonyms:

| Internal Term | User Synonyms |
|---|---|
| Profit & Loss | P&L, income statement, profit report, loss report |
| Revenue | income, earnings, money earned, collections income |
| Expenses | costs, spending, operating costs, overhead |
| Net Profit/Loss | bottom line, result, surplus, deficit |

---

## 17. FAQs

Q: Does Profit & Loss create journal entries?

A: No. It is a report only.

Q: What dates are required?

A: `fromDate` and `toDate` are required.

Q: What does positive `netProfitLoss` mean?

A: Revenue is greater than expenses, so the result is profit.

Q: What does negative `netProfitLoss` mean?

A: Expenses are greater than revenue, so the result is loss.

Q: Why is current period earnings on Balance Sheet related to Profit & Loss?

A: Current period earnings are calculated from revenue minus expenses and appended to Equity in Balance Sheet.

Q: Does loan disbursement appear as revenue?

A: No. Loan disbursement normally affects the loan asset and cash/bank accounts. Interest, fees, and penalties from repayments are the normal loan-related revenue items.

Q: Does principal repayment appear as profit?

A: No. Principal repayment reduces the loan asset. Interest, fees, and penalties affect Profit & Loss when posted to Revenue accounts.

Q: Why is an expected income missing?

A: The transaction may not have posted a journal, or the chart account may not be classified under Revenue.

Q: Why is an expected expense missing?

A: The transaction may not have posted a journal, or the chart account may not be classified under Expenses.

Q: Can Profit & Loss show account-level source entries?

A: The report shows account lines. Use General Ledger or General Journal to inspect source entries.

Q: Why can profit be positive while cash is low?

A: Profit & Loss measures recognized revenue and expenses. Cash Flow measures actual cash receipts and payments.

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

Invalid report period.

Resolution:

Use a `toDate` on or after `fromDate`.

### Error: User expects cash movement

Cause:

Profit & Loss measures performance, not cash movement.

Resolution:

Use Cash Flow.

### Error: Expected income or expense missing

Cause:

The source transaction may not have posted a journal, or the chart account may not be classified as Revenue or Expenses.

Resolution:

Review source journal and chart account classification.

---

## 19. Developer Notes

### Implementation Notes

- Endpoint is `/api/accounting/reports/profit-loss`.
- Request parameters are `fromDate` and `toDate`.
- Service validates the date range.
- Service builds exactly two report sections: Revenue and Expenses.
- `netProfitLoss` is calculated as total revenue minus total expenses.
- Profit & Loss report response does not contain branch, comparison, or export metadata.
- Balance Sheet reuses profit/loss calculation to append Current Period Earnings.

### Business Events

| Event | Source | Result |
|---|---|---|
| Profit & Loss Generated | Accounting report endpoint | Report response returned. |
| Date Range Rejected | Accounting report service | Request fails validation. |
| Revenue Reviewed | User/frontend | User may drill into ledger. |
| Expense Reviewed | User/frontend | User may drill into ledger. |

Business Event Confidence:

High for report generation and validation.

Medium for export and print because permission documentation mentions them but dedicated endpoints were not confirmed.

### AI Service Boundary

The AI should use Profit & Loss for performance questions and should not claim that the report posts, closes, or modifies accounting entries.

---

## 20. Future Improvements

Future Feature:

Comparative Profit & Loss endpoint.

Future Feature:

Branch-level Profit & Loss filtering.

Future Feature:

Budget versus actual Profit & Loss.

Future Feature:

Export endpoints for Excel and PDF.

Future Feature:

AI-generated variance commentary.
