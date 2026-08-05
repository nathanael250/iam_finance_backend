# Branches

Source status: Implemented in the Spring Boot backend.

Primary source files: `branches/**`, `api-doc.md`.

## 1. Overview

Branches represent organization offices used to scope users, borrowers, loan officers, loans, groups, and reports.

## 2. Business Concepts

Branch: Operational location.

Branch code: Unique branch identifier.

Branch status: Active/inactive availability.

## 3. Database Mapping

Table: `branches`.

Referenced by users, borrowers, loan officers, loans, borrower groups, and reports.

## 4. Entity Fields

Fields include `name`, `code`, `phone`, `email`, `address`, `managerName`, `status`, timestamps.

## 5. Business Workflow

Create branch -> assign users/officers/borrowers -> create loans under branch -> filter reports by branch.

## 6. Business Rules

- Branch code should be unique.
- Branch must exist for borrower and group creation.
- Branch can be used for reporting filters.

## 7. Validation Rules

Validate required name/code and unique code according to branch service.

## 8. Permissions

- `settings.branches.view`
- `settings.branches.create`
- `settings.branches.update`
- `settings.branches.delete`

## 9. Accounting Impact

No direct accounting impact.

## 10. API Documentation

```http
POST /api/branches
GET /api/branches?page=0&size=10
GET /api/branches/{id}
PUT /api/branches/{id}
DELETE /api/branches/{id}
Authorization: Bearer <token>
```

## 11. AI Tool Mapping

Create/list/get/update/delete branches.

## 12. Navigation

- `/dashboard/branches`

## 13. Example User Questions

Create branch. Show branches. Which borrowers are in Kigali branch? Why branch not found?

## 14. AI Reasoning Guide

When foreign key errors mention branch, verify branch exists and active status if business rule requires it.

## 15. Related Modules

Users, Borrowers, Loan Officers, Loans, Reports.

## 16. Keywords

branch, office, location, branch code, manager.

## 17. FAQs

Q: Is branch required for borrowers?

A: Yes.

## 18. Common Errors

Branch not found, duplicate code, missing branch name.

## 19. Developer Notes

Branch is a central parent reference.

## 20. Future Improvements

Future Feature: Branch hierarchy/regions.

