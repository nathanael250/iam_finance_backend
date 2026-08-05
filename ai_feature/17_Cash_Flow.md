# Cash Flow

Source status: Implemented in the Spring Boot backend.

## 1. Overview

Cash Flow reports cash movements over a period, including accumulated and monthly cash flow reports.

## 2. Business Concepts

Cash flow: Movement of cash and cash equivalents.

Operating activities: Main business cash flows.

Investing activities: Asset/investment cash flows.

Financing activities: Capital/funding cash flows.

## 3. Database Mapping

Data comes from journal lines, chart accounts, and cash flow type mappings.

```sql
SELECT cft.name,
       SUM(jel.debit - jel.credit) AS amount
FROM journal_entry_lines jel
JOIN chart_of_accounts coa ON coa.id = jel.account_id
LEFT JOIN cash_flow_types cft ON cft.id = coa.cash_flow_type_id
GROUP BY cft.name;
```

## 4. Entity Fields

Report fields include section, line name, account, period, inflow, outflow, and net cash movement.

## 5. Business Workflow

```mermaid
flowchart TD
    A[Select date range] --> B[Read cash-account journals]
    B --> C[Classify by cash flow type]
    C --> D[Calculate inflows/outflows]
    D --> E[Return cash flow report]
```

## 6. Business Rules

- Report is period-based.
- Monthly report groups cash flow by month.
- Classification depends on account cash flow type setup.

## 7. Validation Rules

From and to dates must be valid.

## 8. Permissions

- `accounting.cash_flow.view`
- `accounting.cash_flow_monthly.view`

## 9. Accounting Impact

No posting impact. This is a report.

## 10. API Documentation

```http
GET /api/accounting/reports/cash-flow?fromDate=2026-07-01&toDate=2026-07-31
GET /api/accounting/reports/cash-flow-monthly?fromDate=2026-01-01&toDate=2026-12-31
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

| Tool | Use When |
|---|---|
| `getCashFlow()` | User asks cash movement for period |
| `getMonthlyCashFlow()` | User asks month-by-month cash flow |

## 12. Navigation

- `/dashboard/accounting/cash-flow`
- `/dashboard/accounting/cash-flow-monthly`

## 13. Example User Questions

1. Show cash flow for July.
2. Show monthly cash flow for 2026.
3. What cash came in?
4. What cash went out?
5. Which accounts affect cash flow?

## 14. AI Reasoning Guide

Use cash flow when user asks about cash movement, not profit.

## 15. Related Modules

- Accounting
- Bank Accounts
- Expenses
- Repayments
- Loan Disbursement
- Assets

## 16. Keywords

cash flow, monthly cash flow, inflow, outflow, operating activities, investing activities, financing activities.

## 17. FAQs

Q: Does cash flow report post journals?

A: No.

## 18. Common Errors

Invalid date range or missing cash flow type mapping.

## 19. Developer Notes

Cash flow types are maintained separately.

## 20. Future Improvements

Future Feature: Direct vs indirect cash flow modes.

