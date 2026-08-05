# Loan Monitoring

Source status: Implemented in the Spring Boot backend.

Primary source files: `LoanDueController.java`, `LoanDueServiceImpl.java`, `LoanArrearsController.java`, `LoanArrearsServiceImpl.java`, `api-doc.md`.

## 1. Overview

Loan Monitoring provides operational visibility into due loans, upcoming loans, no-repayment loans, loans in arrears, past maturity loans, principal outstanding loans, and loans late by month count.

## 2. Business Concepts

Loan Dues: Installments due today or selected date.

Loans In Arrears: Installments with due date before today and unpaid amount.

Past Maturity: Whole loan term has ended and money remains outstanding.

Upcoming Due: Installments due within future day window.

No Repayment: Loans without repayment activity.

## 3. Database Mapping

Data sources: `loans`, `loan_repayment_schedules`, `loan_repayments`, `borrowers`, `branches`, `loan_officers`.

```sql
SELECT l.id, l.loan_number, s.due_date, s.total_due, s.total_paid
FROM loans l
JOIN loan_repayment_schedules s ON s.loan_id = l.id
WHERE s.due_date < CURRENT_DATE
  AND s.total_paid < s.total_due;
```

## 4. Entity Fields

Key DTO fields include borrower/loan identity, branch, loan officer, due date, overdue count, overdue principal, overdue interest, overdue fees, overdue penalties, total overdue, days overdue, maturity date, and loan balance.

## 5. Business Workflow

```mermaid
flowchart TD
    A[Select monitoring report] --> B[Read active loans and schedules]
    B --> C[Apply due/arrears/maturity rule]
    C --> D[Aggregate summary or paginate details]
```

## 6. Business Rules

- Loan Dues: due date equals selected date/today concept.
- Arrears: due date is before today and installment remains unpaid.
- Past Maturity: maturity date passed and balance remains.
- Past maturity treats all unpaid schedules as overdue after maturity.
- Future next due should not be shown as overdue.

## 7. Validation Rules

Validate page/size, days/months filters, and date filters where provided.

## 8. Permissions

- `loan_monitoring.dues.view`
- `loan_monitoring.arrears.view`
- `loan_monitoring.past_maturity.view`

## 9. Accounting Impact

No posting impact. Monitoring is read-only.

## 10. API Documentation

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
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

Use `getLoanDues()`, `getLoansInArrears()`, `getPastMaturityLoans()`, `getUpcomingDues()`, `getNoRepaymentLoans()`, and matching summary tools.

## 12. Navigation

- `/dashboard/loan-dues`
- `/dashboard/loans-in-arrears`
- `/dashboard/past-maturity`

## 13. Example User Questions

Show loans in arrears. Why is this loan past maturity? Show due loans. What is the oldest unpaid installment? Show 3 months late loans.

## 14. AI Reasoning Guide

Always distinguish dues, arrears, and past maturity. Do not call a loan in arrears merely because payment is due today.

## 15. Related Modules

Loans, Repayments, Collection Sheets, Reports.

## 16. Keywords

loan dues, arrears, overdue, past maturity, late loan, missed installment, unpaid schedule.

## 17. FAQs

Q: Is due today the same as arrears?

A: No. Arrears starts after due date passes unpaid.

## 18. Common Errors

Confusing due, arrears, and past maturity.

## 19. Developer Notes

Arrears response includes oldest unpaid due date and component amounts.

## 20. Future Improvements

Future Feature: Branch-level aging buckets.

