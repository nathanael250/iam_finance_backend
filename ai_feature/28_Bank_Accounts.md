# Bank Accounts

Source status: Implemented in the Spring Boot backend.

Primary source files: `bank_accounts/**`, `api-doc.md`.

## 1. Overview

Bank Accounts configure cash/bank accounts used by accounting-sensitive workflows.

## 2. Business Concepts

Bank account: Financial account used as cash/source/destination.

Default account: Account selected by default.

Soft delete: Delete sets `active=false`.

## 3. Database Mapping

Table: `bank_accounts`, usually linked to chart of accounts.

## 4. Entity Fields

Fields include account name, bank name, account number, chart account, default flag, active flag, and timestamps.

## 5. Business Workflow

Create bank account -> mark default if needed -> use in posting workflows -> deactivate when not used.

## 6. Business Rules

- `GET /api/bank-accounts/default` returns default.
- `DELETE /api/bank-accounts/{id}` is soft delete and sets `active=false`.
- Active filter is supported.

## 7. Validation Rules

Validate required bank/account fields and linked chart account.

## 8. Permissions

- `accounting.bank_accounts.view`
- `accounting.bank_accounts.create`
- `accounting.bank_accounts.update`
- `accounting.bank_accounts.delete`

## 9. Accounting Impact

No direct journal on setup; bank accounts are used by posting workflows.

## 10. API Documentation

```http
GET /api/bank-accounts?active=true
GET /api/bank-accounts/default
GET /api/bank-accounts/{id}
POST /api/bank-accounts
PUT /api/bank-accounts/{id}
DELETE /api/bank-accounts/{id}
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

Create/list/get/update/deactivate bank accounts; fetch default bank account for payment workflows.

## 12. Navigation

- `/dashboard/accounting/bank-accounts`

## 13. Example User Questions

Show bank accounts. What is default account? Deactivate bank account. Which account is used for disbursement?

## 14. AI Reasoning Guide

For payment posting questions, connect bank account setup to accounting posting source/destination.

## 15. Related Modules

Accounting, Disbursements, Repayments, Expenses, Assets.

## 16. Keywords

bank account, cash account, default account, payment account, source account.

## 17. FAQs

Q: Does delete remove the bank account?

A: It is documented as soft delete with `active=false`.

## 18. Common Errors

Missing chart account, inactive account, default account not configured.

## 19. Developer Notes

Used by accounting-sensitive workflows.

## 20. Future Improvements

Future Feature: Bank reconciliation.

