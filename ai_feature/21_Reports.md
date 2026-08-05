# Reports

Knowledge Object Metadata:

| Field | Value |
|---|---|
| Knowledge Object | Reports |
| Module Number | 21 |
| Version | 1.0 |
| Status | Implemented Across Multiple Backend Modules |
| AI Ready | Yes |
| Dataset Ready | Yes |
| RAG Ready | Yes |
| Business Owner | Finance and Operations Teams |
| Technical Owner | Backend Engineering Team |
| Primary Backend Areas | Accounting Reports, Loan Monitoring, Collection Sheets, Assets, Expenses |
| Last Updated | 2026-08-04 |

AI Confidence:

High for report families documented in backend APIs and module-specific knowledge files.

Reason:

Reports are implemented across multiple controllers and services rather than one unified report controller.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/accounting/controller/AccountingReportController.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingReportServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/controller/**`
- `src/main/java/org/example/iam_charity_backend/loans/service/**`
- `src/main/java/org/example/iam_charity_backend/assets/**`
- `src/main/java/org/example/iam_charity_backend/expenses/**`
- `api-doc.md`
- `permissions-matrix.md`

---

## 1. Overview

Reports provide read-only views over operational, portfolio, collection, asset, expense, and accounting data.

Business objective:

Help users monitor work, identify risk, understand financial performance, and make decisions without changing transactional data.

Report families:

- Loan monitoring reports.
- Collection sheet reports.
- Asset reports.
- Expense summaries.
- Accounting reports.

Important distinction:

Reports should not create accounting entries or modify operational records. They summarize existing data.

---

## 2. Business Concepts

Operational Report:

A report used for day-to-day work, follow-up, collections, and monitoring.

Financial Report:

A report calculated from accounting journal entries and chart account classifications.

Summary Report:

A report that returns counts and totals instead of detailed records.

Detail Report:

A report that returns rows requiring user follow-up.

Date Range:

A period using `fromDate` and `toDate`.

As-Of Date:

A point-in-time cutoff date, used by reports such as Balance Sheet and Asset Register.

Loan Dues:

Loans with installments due today or in the selected date range.

Loans In Arrears:

Loans with missed installments whose due dates have passed and remain unpaid.

Past Maturity:

Loans whose maturity date has passed while a balance remains.

Collection Sheet:

Operational report for loan officers or collection teams to know who to collect from.

Financial Statement:

Accounting report such as Trial Balance, Balance Sheet, Profit & Loss, or Cash Flow.

---

## 3. Database Mapping

AI usage rule:

The AI assistant must not generate database queries for users. It should route report requests to the correct backend endpoint/tool.

Trusted Data Providers:

| Report Need | Endpoint Family |
|---|---|
| Loan dues/upcoming/overdue/no repayment | `/api/loans/dues/*` |
| Loans in arrears | `/api/loans/arrears` |
| Past maturity/principal outstanding/late loans | `/api/loans/dues/*` |
| Collection sheets | `/api/collection-sheets/*` |
| Asset reports | `/api/assets/reports/*` |
| Expense summary | `/api/expenses/summary` |
| Accounting reports | `/api/accounting/reports/*` |

Primary source areas:

| Area | Data Used |
|---|---|
| Loan Monitoring | Loans, repayment schedules, repayments, borrowers, officers. |
| Collections | Loans, borrowers, schedules, officer assignments. |
| Assets | Assets, categories, depreciation, disposals, assignments. |
| Expenses | Expenses, categories, vendors, statuses. |
| Accounting | Journal entries, journal lines, chart accounts. |

---

## 4. Entity Fields

Reports are response objects, not one shared entity.

Common report fields:

| Field | Meaning |
|---|---|
| `fromDate` | Start of period. |
| `toDate` | End of period. |
| `asOfDate` | Cutoff date. |
| `page` / `size` | Pagination controls. |
| `totalCount` | Total row count where summarized. |
| `totalAmount` | Aggregate amount. |
| `borrowerName` | Borrower on loan reports. |
| `loanNumber` | Loan reference on monitoring reports. |
| `accountCode` | Accounting account code on financial reports. |
| `debitAmount` / `creditAmount` | Accounting movement fields. |
| `balance` | Remaining or calculated amount. |

Report-specific fields:

| Report | Important Fields |
|---|---|
| Loan Dues | due date, installment amount, paid amount, remaining amount. |
| Arrears | oldest unpaid due date, days in arrears, overdue installments, overdue totals. |
| Past Maturity | maturity date, loan balance, overdue amount. |
| Collection Sheets | borrower, loan, expected collection, officer. |
| Asset Register | category, status, condition, cost, book value. |
| Trial Balance | account, debit total, credit total, difference. |
| Balance Sheet | assets, liabilities, equity, current earnings. |
| Profit & Loss | revenue, expenses, net profit/loss. |
| Cash Flow | receipts, payments, net cash flow, closing balance. |

---

## 5. Business Workflow

```mermaid
flowchart TD
    A[User asks a report question] --> B[Classify report family]
    B --> C[Identify required dates or filters]
    C --> D[Call backend report endpoint]
    D --> E[Apply implemented business rules]
    E --> F[Return report response]
    F --> G[AI explains result]
```

Business Scenarios:

Scenario 1: Collections team checks arrears.

Expected Result:

System returns loans with missed installments and overdue amounts.

Scenario 2: Accountant checks financial health.

Expected Result:

System returns Trial Balance, Balance Sheet, Profit & Loss, or Cash Flow depending on the question.

Scenario 3: Asset manager reviews fixed assets.

Expected Result:

System returns asset register, capitalized assets, depreciation schedule, or disposed asset report.

Scenario 4: Manager asks for performance.

Expected Result:

AI routes to Profit & Loss, not Balance Sheet or Cash Flow.

---

## 6. Business Rules

Implemented/reporting rules:

1. Reports are read-only unless explicitly documented otherwise.
2. Loan Dues is not the same as Loans In Arrears.
3. Loans In Arrears requires due date already passed and unpaid amount remaining.
4. Past Maturity requires maturity date passed and remaining balance.
5. Financial reports use posted journal lines.
6. Balance Sheet is as-of-date based.
7. Profit & Loss is date-range based.
8. Trial Balance checks debit and credit equality.
9. Cash Flow explains cash movement.
10. General Ledger explains account activity.
11. General Journal shows accounting transaction lines.
12. Asset reports use asset lifecycle data.
13. Expense summary uses expense records and status/category data.

Decision Rules:

IF user asks "who must pay today"

THEN use Loan Dues.

IF user asks "who missed payment"

THEN use Loans In Arrears.

IF user asks "loan after final maturity"

THEN use Past Maturity.

IF user asks "did we make profit"

THEN use Profit & Loss.

IF user asks "what do we own and owe"

THEN use Balance Sheet.

IF user asks "do books balance"

THEN use Trial Balance.

IF user asks "where did cash go"

THEN use Cash Flow.

IF user asks "what happened in this account"

THEN use General Ledger.

---

## 7. Validation Rules

Common validations:

- Required dates must be supplied.
- `toDate` must not be before `fromDate` where date range is validated.
- IDs must reference existing records where required.
- Page and size must be valid.
- Report type must be supported.
- As-of-date reports require a cutoff date.

AI should ask for missing dates before calling date-required reports.

---

## 8. Permissions

Report permissions include:

| Report Area | Permissions |
|---|---|
| Loan Dues | `loan_monitoring.dues.*` |
| Arrears | `loan_monitoring.arrears.*` |
| Past Maturity | `loan_monitoring.past_maturity.*` |
| Collection Sheets | collection sheet route/action permissions. |
| Asset Reports | `assets.reports.*` |
| General Journal | `accounting.general_journal.*` |
| General Ledger | `accounting.general_ledger.*` |
| Trial Balance | `accounting.trial_balance.*` |
| Balance Sheet | `accounting.balance_sheet.*` |
| Profit & Loss | `accounting.profit_loss.*` |
| Cash Flow | `accounting.cash_flow.*`, `accounting.cash_flow_monthly.*` |

---

## 9. Accounting Impact

Reports have no posting impact.

Financial reports explain existing accounting impact from journal entries.

Operational reports help users decide actions, but they do not themselves debit, credit, approve, disburse, repay, or close loans.

---

## 10. API Documentation

Loan Monitoring:

```http
GET /api/loans/dues/overdue
GET /api/loans/dues/overdue/summary
GET /api/loans/dues/upcoming
GET /api/loans/dues/upcoming/summary
GET /api/loans/dues/no-repayment
GET /api/loans/dues/no-repayment/summary
GET /api/loans/arrears
GET /api/loans/arrears/summary
GET /api/loans/dues/past-maturity
GET /api/loans/dues/past-maturity/summary
GET /api/loans/dues/principal-outstanding
GET /api/loans/dues/principal-outstanding/summary
GET /api/loans/dues/late
GET /api/loans/dues/late/summary
```

Collection Sheets:

```http
GET /api/collection-sheets/daily
GET /api/collection-sheets/missed
GET /api/collection-sheets/maturity
```

Assets:

```http
GET /api/assets/reports/register
GET /api/assets/reports/capitalized
GET /api/assets/reports/depreciation-schedule
GET /api/assets/reports/disposed
```

Accounting:

```http
GET /api/accounting/reports/general-journal
GET /api/accounting/reports/general-ledger
GET /api/accounting/reports/trial-balance
GET /api/accounting/reports/balance-sheet
GET /api/accounting/reports/profit-loss
GET /api/accounting/reports/cash-flow
GET /api/accounting/reports/cash-flow-monthly
```

Expenses:

```http
GET /api/expenses/summary
```

---

## 11. AI Tool Mapping

| AI Tool | Use When |
|---|---|
| `classifyReportRequest()` | User asks vague report question. |
| `getLoanDues()` | User asks due today/upcoming/overdue schedules. |
| `getLoansInArrears()` | User asks missed installments. |
| `getPastMaturityLoans()` | User asks loans past final maturity. |
| `getCollectionSheet()` | User asks field collection list. |
| `getAssetReport()` | User asks asset register/disposal/depreciation. |
| `getExpenseSummary()` | User asks expense totals. |
| `getTrialBalance()` | User asks books balanced. |
| `getBalanceSheet()` | User asks financial position. |
| `getProfitLoss()` | User asks profit/loss. |
| `getCashFlow()` | User asks cash movement. |
| `explainReport()` | User asks interpretation. |

---

## 12. Navigation

| Report | Route |
|---|---|
| Loan Dues | `/dashboard/loan-dues` |
| Loans In Arrears | `/dashboard/loans-in-arrears` |
| Past Maturity | `/dashboard/past-maturity` |
| No Repayment | `/dashboard/no-repayment` |
| Principal Outstanding | `/dashboard/principal-outstanding` |
| Late Loans | `/dashboard/late-loans` |
| Daily Collection Sheet | `/dashboard/collection-sheets/daily` |
| Missed Collection Sheet | `/dashboard/collection-sheets/missed` |
| Maturity Collection Sheet | `/dashboard/collection-sheets/maturity` |
| Asset Reports | `/dashboard/assets/reports/:reportType` |
| General Journal | `/dashboard/accounting/general-journal` |
| General Ledger | `/dashboard/accounting/general-ledger` |
| Trial Balance | `/dashboard/accounting/trial-balance` |
| Balance Sheet | `/dashboard/accounting/balance-sheet` |
| Profit & Loss | `/dashboard/accounting/profit-loss` |
| Cash Flow | `/dashboard/accounting/cash-flow` |
| Monthly Cash Flow | `/dashboard/accounting/cash-flow-monthly` |

---

## 13. Example User Questions

1. Show loans due today.
2. Show loans in arrears.
3. Show past maturity loans.
4. Show borrowers who missed payment.
5. Show collection sheet for today.
6. Show collection sheet for missed loans.
7. Show maturity collection sheet.
8. Show asset register.
9. Show capitalized assets.
10. Show depreciation schedule.
11. Show disposed assets.
12. Show expense summary.
13. Show general journal.
14. Show general ledger.
15. Show Trial Balance.
16. Show Balance Sheet.
17. Show Profit & Loss.
18. Show Cash Flow.
19. Which report shows profit?
20. Which report shows cash movement?
21. Which report shows missed payments?
22. Which report shows due today but not late?
23. Which report shows financial position?
24. Which report checks debit and credit equality?
25. Explain this report.

---

## 14. AI Reasoning Guide

AI report routing:

1. Identify the business question.
2. Map it to a report family.
3. Ask for required dates/filters.
4. Call the trusted report provider.
5. Explain results using the report's business meaning.
6. Offer drilldown to detail reports when needed.

AI Response Template:

```text
Report:
Purpose:
Filters Used:
Key Results:
Interpretation:
Recommended Drilldown:
Related Actions:
```

Dataset Pattern:

User:

Show loans that missed payment.

AI reasoning:

```text
Classify as arrears
Use Loans In Arrears
Do not use Loan Dues
Return overdue installment context
```

---

## 15. Related Modules

Reports depend on:

- Loan Monitoring.
- Collection Sheets.
- Assets.
- Expenses.
- Accounting.
- Journal Entries.
- Loan Officers.
- Borrowers.
- User Roles.

---

## 16. Keywords

reports, summary, dashboard, monitoring, dues, arrears, late loans, past maturity, collection sheet, asset report, expense summary, accounting report, financial statement, trial balance, balance sheet, profit loss, cash flow, general ledger.

Synonyms:

| Internal Term | User Synonyms |
|---|---|
| Reports | summaries, statements, monitoring pages, dashboards |
| Arrears | missed payment, overdue installment, late payment |
| Profit & Loss | income statement, P&L, profit report |
| Balance Sheet | financial position, assets and liabilities |
| Cash Flow | cash movement, receipts and payments |

---

## 17. FAQs

Q: Do reports change data?

A: No. Reports are read-only unless a specific endpoint says otherwise.

Q: Which report shows due today?

A: Loan Dues.

Q: Which report shows missed installments?

A: Loans In Arrears.

Q: Which report shows profit?

A: Profit & Loss.

Q: Which report shows financial position?

A: Balance Sheet.

---

## 18. Common Errors

| Error | Cause | Fix |
|---|---|---|
| Missing date | Report needs date input. | Ask user for date or period. |
| Wrong report selected | User wording was ambiguous. | Classify by business meaning. |
| No data returned | No matching records. | Confirm filters/date range. |
| User expects report to update data | Reports are read-only. | Route to operational action endpoint. |
| Confusing dues with arrears | Due today is not missed yet. | Use arrears only after due date passed and unpaid. |

---

## 19. Developer Notes

- Reports are spread across several backend modules.
- The AI should route to module-specific report tools instead of a generic report query.
- Financial reports use accounting report services.
- Operational reports use loan, asset, expense, or collection services.
- Export/print permissions exist in the permission matrix, but dedicated endpoints are not confirmed for every report.

Business Events:

| Event | Result |
|---|---|
| Report Generated | Read-only response returned. |
| Report Filtered | Response narrows by date/status/account/officer where supported. |
| Report Drilled Down | User opens detail report or source record. |

---

## 20. Future Improvements

Future Feature:

Unified report catalog endpoint.

Future Feature:

Report export service for Excel/PDF.

Future Feature:

Scheduled report delivery.

Future Feature:

Saved report filters.

Future Feature:

AI report recommendation engine.
