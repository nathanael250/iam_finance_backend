# IAM Finance Frontend Permission Matrix

This document defines the frontend modules, screens, hidden/button-accessed pages, and recommended permission actions for role configuration.

The goal is to support roles such as Loan Officer, Cashier, Accountant, Branch Manager, Administrator, and Supervisor by deciding exactly what each role can see and do.

## Permission Model Recommendation

Use permissions in this shape:

```text
module.feature.action
```

Examples:

```text
loans.applications.create
expenses.categories.update
accounting.journal_entries.post
borrowers.documents.upload
```

Recommended common actions:

| Action | Meaning |
|---|---|
| `view` | Can open the page or see the records. |
| `create` | Can add/register a new record. |
| `update` | Can edit an existing record. |
| `delete` | Can delete/remove a record. |
| `submit` | Can submit a record into a workflow. |
| `approve` | Can approve a workflow item. |
| `reject` | Can reject a workflow item. |
| `post` | Can post accounting journals or accounting-affecting transactions. |
| `reverse` | Can reverse/cancel a posted accounting transaction. |
| `upload` | Can upload files/images/documents. |
| `download` | Can download files/documents/reports. |
| `print` | Can print reports/documents. |
| `export` | Can export table/report data. |
| `waive` | Can waive penalty/fee amounts. |
| `configure` | Can manage settings/master data. |

## Route Visibility Rule

A user should only see a sidebar menu, settings link, page button, tab button, or action button if they have the permission required for that action.

Example:

- If a user has `expenses.records.view`, show Expenses.
- If a user does not have `expenses.records.create`, hide Add Expense.
- If a user does not have `loans.approvals.approve`, hide Approve Loan buttons.

---

# 1. Dashboard

## Dashboard Home

Frontend route:

```text
/dashboard
```

Recommended permissions:

| Permission | Description |
|---|---|
| `dashboard.home.view` | View dashboard KPIs, collections, alerts, and financial summary. |

---

# 2. Settings / Administration

Settings is accessed from the top navbar gear icon.

Frontend route:

```text
/dashboard/settings
```

Recommended permissions:

| Permission | Description |
|---|---|
| `settings.home.view` | Open the Settings hub. |

## Branches

Frontend route:

```text
/dashboard/branches
```

Recommended permissions:

| Permission | Description |
|---|---|
| `settings.branches.view` | View branches. |
| `settings.branches.create` | Create branches. |
| `settings.branches.update` | Edit branches. |
| `settings.branches.delete` | Delete branches. |

## Roles

Frontend route:

```text
/dashboard/roles
```

Recommended permissions:

| Permission | Description |
|---|---|
| `settings.roles.view` | View roles. |
| `settings.roles.create` | Create roles. |
| `settings.roles.update` | Edit roles. |
| `settings.roles.delete` | Delete roles. |
| `settings.roles.assign_permissions` | Assign permissions to roles. |

## Users

Frontend route:

```text
/dashboard/users
```

Recommended permissions:

| Permission | Description |
|---|---|
| `settings.users.view` | View users. |
| `settings.users.create` | Create staff user accounts. |
| `settings.users.update` | Edit staff users. |
| `settings.users.delete` | Delete/deactivate users. |
| `settings.users.reset_password` | Reset user password. |
| `settings.users.assign_access` | Assign user roles, branches, and data scope. |

---

# 3. Borrower Management

## Borrowers

Frontend routes:

```text
/dashboard/borrowers
/dashboard/borrowers/register
/dashboard/borrowers/:borrowerId/edit
```

Recommended permissions:

| Permission | Description |
|---|---|
| `borrowers.records.view` | View borrower list. |
| `borrowers.records.create` | Register borrower. |
| `borrowers.records.update` | Edit borrower. |
| `borrowers.records.delete` | Delete borrower. |
| `borrowers.records.view_details` | Open borrower profile/details. |
| `borrowers.records.upload_photo` | Upload borrower photo. |
| `borrowers.records.upload_required_documents` | Upload borrower required registration documents. |
| `borrowers.records.move_branch` | Move borrower to another branch. |
| `borrowers.records.restrict` | Add borrower restrictions. |
| `borrowers.records.export` | Export borrower list. |

## Borrower Groups

Frontend route:

```text
/dashboard/borrower-groups
```

Recommended permissions:

| Permission | Description |
|---|---|
| `borrowers.groups.view` | View borrower groups. |
| `borrowers.groups.create` | Create borrower groups. |
| `borrowers.groups.update` | Edit borrower groups. |
| `borrowers.groups.delete` | Delete borrower groups. |

## Borrower Group Members

Frontend route:

```text
/dashboard/borrower-group-members
```

Recommended permissions:

| Permission | Description |
|---|---|
| `borrowers.group_members.view` | View group members. |
| `borrowers.group_members.create` | Add borrower to group. |
| `borrowers.group_members.update` | Edit membership. |
| `borrowers.group_members.delete` | Remove borrower from group. |

## Document Types

Frontend route:

```text
/dashboard/document-types
```

Recommended permissions:

| Permission | Description |
|---|---|
| `borrowers.document_types.view` | View borrower document types. |
| `borrowers.document_types.create` | Create document type. |
| `borrowers.document_types.update` | Edit document type. |
| `borrowers.document_types.delete` | Delete document type. |

## Borrower Documents

Frontend route:

```text
/dashboard/borrower-documents
```

Recommended permissions:

| Permission | Description |
|---|---|
| `borrowers.documents.view` | View borrower documents. |
| `borrowers.documents.create` | Register borrower document metadata. |
| `borrowers.documents.update` | Edit borrower document metadata. |
| `borrowers.documents.delete` | Delete borrower document record. |
| `borrowers.documents.upload` | Upload borrower document file. |
| `borrowers.documents.download` | Download borrower document file. |

---

# 4. Loans

## Loan Products

Frontend route:

```text
/dashboard/loan-products
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.products.view` | View loan products. |
| `loans.products.create` | Create loan product. |
| `loans.products.update` | Edit loan product. |
| `loans.products.delete` | Delete loan product. |
| `loans.products.configure_penalties` | Manage product-level penalty settings. |

## Product Penalty Settings

Frontend route:

```text
/dashboard/loan-products/:productId/penalty-settings
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.product_penalties.view` | View product penalty settings. |
| `loans.product_penalties.create` | Add product penalty rule. |
| `loans.product_penalties.update` | Edit/copy product penalty rule. |
| `loans.product_penalties.delete` | Delete product penalty rule. |

## Loan List

Frontend route:

```text
/dashboard/loans
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.records.view` | View loans list. |
| `loans.records.view_details` | Open loan details. |
| `loans.records.export` | Export loans list. |

## Loan Application

Frontend routes:

```text
/dashboard/loans/application
/dashboard/loans/register
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.applications.view` | Open loan application form. |
| `loans.applications.create` | Create loan application. |
| `loans.applications.copy` | Copy an existing loan into a new application. |
| `loans.applications.update` | Edit loan application before approval/disbursement. |
| `loans.applications.submit` | Submit loan application for review. |

## Loan Approval

Frontend routes:

```text
/dashboard/approve-loans
/dashboard/loans/:loanId/approval-history
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.approvals.view` | View loans waiting for approval. |
| `loans.approvals.approve` | Approve loan. |
| `loans.approvals.reject` | Reject loan. |
| `loans.approvals.view_history` | View loan approval history. |

## Loan Disbursement

Frontend routes:

```text
/dashboard/disburse-loan
/dashboard/loans/:loanId/disburse
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.disbursements.view` | View loans pending disbursement. |
| `loans.disbursements.create` | Disburse approved loan. |
| `loans.disbursements.post_journal` | Allow backend journal posting for disbursement. |
| `loans.disbursements.reverse` | Reverse/cancel disbursement if backend supports it. |

## Loan Details

Frontend route:

```text
/dashboard/loans/:loanId
```

Loan details contains many tabs. Each tab should have its own permission.

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.details.view` | Open loan details page. |
| `loans.details.print` | Print loan details where available. |
| `loans.details.download_statement` | Download borrower loan statement. |
| `loans.details.send_sms` | Send SMS from loan details. |
| `loans.details.send_email` | Send email from loan details. |
| `loans.details.send_esignature` | Send e-signature request. |
| `loans.details.make_zero` | Make loan balance zero if supported. |

## Loan Terms Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.terms.view` | View loan terms tab. |
| `loans.terms.print` | Print loan terms. |
| `loans.terms.update_status_dates` | Update loan status dates/times. |

## Loan Schedule Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.schedule.view` | View repayment schedule. |
| `loans.schedule.view_original` | View original schedule. |
| `loans.schedule.view_adjusted` | View adjusted schedule. |
| `loans.schedule.update` | Edit schedule. |
| `loans.schedule.early_settlement` | Run early settlement. |
| `loans.schedule.add_disbursement` | Add additional disbursement. |
| `loans.schedule.print` | Print schedule. |
| `loans.schedule.download` | Download schedule. |

## Pending Dues Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.pending_dues.view` | View pending dues. |
| `loans.pending_dues.calculate_prorata` | Run pro-rata dues calculation. |
| `loans.pending_dues.early_settlement` | Start early settlement from pending dues. |

## Loan Penalty Settings Tab

Frontend route:

```text
/dashboard/loans/:loanId/penalty-settings
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.penalties.view` | View active penalty settings and generated penalties. |
| `loans.penalties.manage_product_settings` | Navigate to/manage product penalty settings. |
| `loans.penalties.create_override` | Create individual loan penalty override. |
| `loans.penalties.update_override` | Edit individual loan penalty override. |
| `loans.penalties.generate` | Trigger penalty generation if frontend exposes this. |
| `loans.penalties.waive` | Waive generated penalty. |
| `loans.penalties.view_journal` | View related penalty journal entry. |

## Repayments Tab / Add Repayment

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.repayments.view` | View loan repayments tab. |
| `loans.repayments.create` | Add repayment to loan. |
| `loans.repayments.approve` | Approve repayment if approval workflow is used. |
| `loans.repayments.reverse` | Reverse/cancel repayment. |
| `loans.repayments.post_journal` | Allow backend journal posting for repayment. |
| `loans.repayments.print_receipt` | Print repayment receipt. |

## Loan Collateral Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.collateral.view` | View collateral linked to loan. |
| `loans.collateral.create` | Add collateral. |
| `loans.collateral.update` | Edit collateral. |
| `loans.collateral.delete` | Delete collateral. |
| `loans.collateral.transfer` | Transfer collateral to another loan. |
| `loans.collateral.upload_images` | Upload collateral images. |
| `loans.collateral.upload_documents` | Upload collateral documents. |
| `loans.collateral.print` | Print loan collateral report. |

## Loan Expenses Tab

Expenses are created through the normal expense module and linked to a loan.

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.expenses.view` | View expenses linked to loan. |
| `loans.expenses.create_linked_expense` | Create expense linked to loan. |
| `loans.expenses.export` | Export linked loan expenses. |

## Other Income Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.other_income.view` | View other income linked to loan. |
| `loans.other_income.create` | Add other income. |
| `loans.other_income.update` | Edit other income. |
| `loans.other_income.delete` | Delete other income. |
| `loans.other_income.export` | Export other income. |
| `loans.other_income.print_receipt` | Print income receipt. |

## Agreements Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.agreements.view` | View loan agreements/documents tab. |
| `loans.agreements.generate` | Generate loan agreement/demand letter/invoice template. |
| `loans.agreements.upload_template` | Upload document template. |
| `loans.agreements.download` | Download generated agreement/document. |
| `loans.agreements.email` | Email generated agreement/document. |

## Loan Files Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.files.view` | View loan file workspace. |
| `loans.files.create_folder` | Create folder. |
| `loans.files.rename_folder` | Rename folder. |
| `loans.files.delete_folder` | Delete folder. |
| `loans.files.upload` | Upload loan files. |
| `loans.files.rename_file` | Rename file. |
| `loans.files.delete_file` | Delete file. |
| `loans.files.download` | Download loan file. |
| `loans.files.move` | Move file/folder if supported. |

## Loan Comments Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.comments.view` | View loan comments. |
| `loans.comments.create` | Add loan comment. |
| `loans.comments.update` | Edit loan comment. |
| `loans.comments.delete` | Delete loan comment. |
| `loans.comments.print` | Print comments. |

## Audit Logs Tab

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.audit_logs.view` | View loan audit logs. |
| `loans.audit_logs.export` | Export audit logs. |

## Guarantors

Frontend routes:

```text
/dashboard/guarantors
/dashboard/add-guarantor
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.guarantors.view` | View guarantors. |
| `loans.guarantors.create` | Add guarantor. |
| `loans.guarantors.update` | Edit guarantor. |
| `loans.guarantors.delete` | Delete guarantor. |
| `loans.guarantors.upload_documents` | Upload guarantor documents. |

## Loan Comments Page

Frontend route:

```text
/dashboard/loan-comments
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.comments_global.view` | View global loan comments page. |
| `loans.comments_global.create` | Add global loan comment. |
| `loans.comments_global.update` | Edit global loan comment. |
| `loans.comments_global.delete` | Delete global loan comment. |

## Loan Calculator

Frontend route:

```text
/dashboard/loan-calculator
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loans.calculator.view` | Open loan calculator. |
| `loans.calculator.calculate` | Run loan calculation. |

---

# 5. Loan Monitoring

## Loan Dues

Frontend route:

```text
/dashboard/loan-dues
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loan_monitoring.dues.view` | View loans due. |
| `loan_monitoring.dues.filter` | Use filters. |
| `loan_monitoring.dues.export` | Export dues list. |
| `loan_monitoring.dues.open_loan` | Open loan details from dues list. |

## Loans In Arrears

Frontend route:

```text
/dashboard/loans-in-arrears
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loan_monitoring.arrears.view` | View loans in arrears. |
| `loan_monitoring.arrears.filter` | Use filters. |
| `loan_monitoring.arrears.export` | Export arrears list. |
| `loan_monitoring.arrears.open_loan` | Open loan details from arrears list. |

## Past Maturity

Frontend route:

```text
/dashboard/past-maturity
```

Recommended permissions:

| Permission | Description |
|---|---|
| `loan_monitoring.past_maturity.view` | View loans past maturity. |
| `loan_monitoring.past_maturity.filter` | Use filters. |
| `loan_monitoring.past_maturity.export` | Export past maturity list. |
| `loan_monitoring.past_maturity.open_loan` | Open loan details from past maturity list. |

Legacy/redirected or hidden routes still existing:

```text
/dashboard/no-repayment
/dashboard/principal-outstanding
/dashboard/late-loans
```

Recommended: keep backend permissions only if these routes remain accessible.

| Permission | Description |
|---|---|
| `loan_monitoring.no_repayment.view` | View no-repayment report. |
| `loan_monitoring.principal_outstanding.view` | View principal outstanding report. |
| `loan_monitoring.late_loans.view` | View late loans report. |

---

# 6. Repayments

## View Repayments

Frontend route:

```text
/dashboard/view-repayments
```

Recommended permissions:

| Permission | Description |
|---|---|
| `repayments.records.view` | View all repayments. |
| `repayments.records.export` | Export repayments. |
| `repayments.records.print` | Print repayments report. |
| `repayments.records.open_loan` | Open loan from repayment record. |

## Bulk Repayments

Frontend route:

```text
/dashboard/bulk-repayments
```

Recommended permissions:

| Permission | Description |
|---|---|
| `repayments.bulk.view` | Open bulk repayments page. |
| `repayments.bulk.create` | Upload/create bulk repayments. |
| `repayments.bulk.validate` | Validate imported repayments. |
| `repayments.bulk.submit` | Submit bulk repayments. |
| `repayments.bulk.post_journal` | Allow backend accounting posting. |

---

# 7. Collateral

## Collateral List

Frontend routes:

```text
/dashboard/collaterals
/dashboard/add-collateral
```

Recommended permissions:

| Permission | Description |
|---|---|
| `collateral.records.view` | View collateral list. |
| `collateral.records.create` | Add collateral. |
| `collateral.records.update` | Edit collateral. |
| `collateral.records.delete` | Delete collateral. |
| `collateral.records.transfer` | Transfer collateral to another loan. |
| `collateral.records.upload_images` | Upload collateral images. |
| `collateral.records.upload_documents` | Upload collateral documents. |
| `collateral.records.view_original_image` | View original collateral image. |
| `collateral.records.print` | Print collateral report. |

## Collateral Calendar

Frontend route:

```text
/dashboard/calendar
```

Recommended permissions:

| Permission | Description |
|---|---|
| `collateral.calendar.view` | View collateral/calendar events. |
| `collateral.calendar.create` | Create calendar event if supported. |
| `collateral.calendar.update` | Edit calendar event if supported. |
| `collateral.calendar.delete` | Delete calendar event if supported. |

---

# 8. Collection Sheets

Frontend routes:

```text
/dashboard/collection-sheets/daily
/dashboard/collection-sheets/missed
/dashboard/collection-sheets/maturity
```

Recommended permissions:

| Permission | Description |
|---|---|
| `collection_sheets.daily.view` | View daily collection sheet. |
| `collection_sheets.daily.export` | Export daily collection sheet. |
| `collection_sheets.daily.print` | Print daily collection sheet. |
| `collection_sheets.missed.view` | View missed repayments collection sheet. |
| `collection_sheets.missed.export` | Export missed repayments sheet. |
| `collection_sheets.maturity.view` | View past maturity collection sheet. |
| `collection_sheets.maturity.export` | Export past maturity sheet. |

---

# 9. Expenses

## Expense Records

Frontend routes:

```text
/dashboard/expenses
/dashboard/expenses/add
```

Recommended permissions:

| Permission | Description |
|---|---|
| `expenses.records.view` | View expenses. |
| `expenses.records.create` | Add expense. |
| `expenses.records.update` | Edit expense. |
| `expenses.records.delete` | Delete expense. |
| `expenses.records.submit` | Submit expense for approval. |
| `expenses.records.mark_paid` | Mark approved expense as paid. |
| `expenses.records.complete` | Complete paid expense. |
| `expenses.records.upload_receipt` | Upload receipt/invoice file. |
| `expenses.records.export` | Export expense list. |
| `expenses.records.link_to_loan` | Link expense to a loan. |
| `expenses.records.post_journal` | Allow backend journal posting when paid. |

## Expense Approvals

Frontend route:

```text
/dashboard/expenses/approvals
```

Recommended permissions:

| Permission | Description |
|---|---|
| `expenses.approvals.view` | View expenses waiting for approval. |
| `expenses.approvals.approve` | Approve expense. |
| `expenses.approvals.reject` | Reject expense. |

## Expense Categories

Frontend route:

```text
/dashboard/expense-categories
```

Recommended permissions:

| Permission | Description |
|---|---|
| `expenses.categories.view` | View expense categories. |
| `expenses.categories.create` | Create expense category. |
| `expenses.categories.update` | Edit expense category. |
| `expenses.categories.delete` | Delete expense category. |
| `expenses.categories.map_account` | Map category to expense account. |

## Vendors

Frontend routes:

```text
/dashboard/vendors
/dashboard/vendors/add
```

Recommended permissions:

| Permission | Description |
|---|---|
| `expenses.vendors.view` | View vendors. |
| `expenses.vendors.create` | Create vendor. |
| `expenses.vendors.update` | Edit vendor. |
| `expenses.vendors.delete` | Delete vendor. |

---

# 10. Asset Management

## Assets

Frontend routes:

```text
/dashboard/assets
/dashboard/assets/add
```

Recommended permissions:

| Permission | Description |
|---|---|
| `assets.records.view` | View assets. |
| `assets.records.create` | Register asset. |
| `assets.records.update` | Edit asset. |
| `assets.records.delete` | Delete asset. |
| `assets.records.upload_documents` | Upload asset documents. |
| `assets.records.upload_images` | Upload asset images. |
| `assets.records.dispose` | Dispose asset. |
| `assets.records.post_journal` | Allow backend asset journal posting for acquisition, depreciation, and disposal. |

## Asset Categories

Frontend routes:

```text
/dashboard/asset-categories
/dashboard/asset-types
/dashboard/asset-types/:assetTypeId/subtypes
```

Recommended permissions:

| Permission | Description |
|---|---|
| `assets.categories.view` | View asset categories. |
| `assets.categories.create` | Create asset category. |
| `assets.categories.update` | Edit asset category. |
| `assets.categories.delete` | Delete asset category. |
| `assets.categories.configure_accounts` | Configure asset/depreciation accounts. |
| `assets.subtypes.view` | View asset subtypes. |
| `assets.subtypes.create` | Create asset subtype. |
| `assets.subtypes.update` | Edit asset subtype. |
| `assets.subtypes.delete` | Delete asset subtype. |

## Asset Reports

Frontend route:

```text
/dashboard/assets/reports/:reportType
```

Report types:

```text
register
capitalized
depreciation
disposed
```

Recommended permissions:

| Permission | Description |
|---|---|
| `assets.reports.register.view` | View fixed asset register. |
| `assets.reports.register.print` | Print fixed asset register. |
| `assets.reports.register.export` | Export fixed asset register. |
| `assets.reports.capitalized.view` | View capitalized asset report. |
| `assets.reports.capitalized.print` | Print capitalized asset report. |
| `assets.reports.capitalized.export` | Export capitalized asset report. |
| `assets.reports.depreciation.view` | View depreciation schedule report. |
| `assets.reports.depreciation.print` | Print depreciation schedule report. |
| `assets.reports.depreciation.export` | Export depreciation schedule report. |
| `assets.reports.disposed.view` | View disposed assets report. |
| `assets.reports.disposed.print` | Print disposed assets report. |
| `assets.reports.disposed.export` | Export disposed assets report. |

---

# 11. Accounting

## Chart of Accounts

Frontend route:

```text
/dashboard/accounting/chart-of-accounts
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.chart_of_accounts.view` | View chart of accounts. |
| `accounting.chart_of_accounts.create` | Create account. |
| `accounting.chart_of_accounts.update` | Edit account. |
| `accounting.chart_of_accounts.delete` | Delete account. |
| `accounting.chart_of_accounts.lock` | Lock account. |
| `accounting.chart_of_accounts.configure_parent` | Set parent account. |
| `accounting.chart_of_accounts.configure_cash_flow_type` | Set cash flow type. |

## Bank Accounts

Frontend route:

```text
/dashboard/accounting/bank-accounts
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.bank_accounts.view` | View bank accounts. |
| `accounting.bank_accounts.create` | Create bank account. |
| `accounting.bank_accounts.update` | Edit bank account. |
| `accounting.bank_accounts.delete` | Delete/deactivate bank account. |
| `accounting.bank_accounts.link_gl_account` | Link bank account to GL account. |

## Manual Journal Entry

Frontend routes:

```text
/dashboard/accounting/journal-entry
/dashboard/accounting/manual-journals/add
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.journal_entries.view` | Open journal entry form. |
| `accounting.journal_entries.create` | Create manual journal draft. |
| `accounting.journal_entries.post` | Post manual journal. |
| `accounting.journal_entries.attach_files` | Attach files to journal. |

## General Journal

Frontend routes:

```text
/dashboard/accounting/general-journal
/dashboard/accounting/manual-journals
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.general_journal.view` | View posted/general journal list. |
| `accounting.general_journal.export` | Export general journal. |
| `accounting.general_journal.print` | Print general journal. |
| `accounting.general_journal.view_entry` | View journal entry details. |
| `accounting.general_journal.reverse` | Reverse journal entry if supported. |

## General Ledger

Frontend routes:

```text
/dashboard/accounting/general-ledger
/dashboard/accounting/general-ledger/:accountId
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.general_ledger.view` | View general ledger summary. |
| `accounting.general_ledger.view_account` | Drill down into account ledger. |
| `accounting.general_ledger.export` | Export ledger. |
| `accounting.general_ledger.print` | Print ledger. |
| `accounting.general_ledger.view_journal_entry` | Drill down to journal entry. |

## Trial Balance

Frontend route:

```text
/dashboard/accounting/trial-balance
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.trial_balance.view` | View trial balance. |
| `accounting.trial_balance.filter` | Search/filter trial balance by date. |
| `accounting.trial_balance.expand_account` | Expand account transaction detail. |
| `accounting.trial_balance.export` | Export trial balance. |
| `accounting.trial_balance.print` | Print trial balance. |
| `accounting.trial_balance.open_ledger` | Drill down to general ledger account. |

## Balance Sheet

Frontend route:

```text
/dashboard/accounting/balance-sheet
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.balance_sheet.view` | View balance sheet. |
| `accounting.balance_sheet.filter` | Filter by date/period. |
| `accounting.balance_sheet.export` | Export balance sheet. |
| `accounting.balance_sheet.print` | Print balance sheet. |

## Profit / Loss

Frontend route:

```text
/dashboard/accounting/profit-loss
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.profit_loss.view` | View profit/loss report. |
| `accounting.profit_loss.filter` | Filter by period. |
| `accounting.profit_loss.export` | Export profit/loss report. |
| `accounting.profit_loss.print` | Print profit/loss report. |

## Cash Flow

Frontend routes:

```text
/dashboard/accounting/cash-flow
/dashboard/accounting/cash-flow-monthly
```

Recommended permissions:

| Permission | Description |
|---|---|
| `accounting.cash_flow.view` | View accumulated cash flow. |
| `accounting.cash_flow.filter` | Filter cash flow. |
| `accounting.cash_flow.export` | Export accumulated cash flow. |
| `accounting.cash_flow.print` | Print accumulated cash flow. |
| `accounting.cash_flow_monthly.view` | View monthly cash flow. |
| `accounting.cash_flow_monthly.filter` | Filter monthly cash flow. |
| `accounting.cash_flow_monthly.export` | Export monthly cash flow. |
| `accounting.cash_flow_monthly.print` | Print monthly cash flow. |

---

# 12. Suggested Role Starting Points

These are not final rules, but they show how permissions can be grouped.

## Administrator

Should usually have all permissions.

## Branch Manager

Likely permissions:

- Dashboard view
- Borrowers view/create/update
- Loans view/create/submit/approve depending on policy
- Loan monitoring view
- Repayments view
- Expenses view/create/approve depending on policy
- Reports view/export

## Loan Officer

Likely permissions:

- Borrowers view/create/update
- Loan application create/submit
- Loan details view
- Loan schedule/pending dues view
- Loan collateral create/view
- Loan comments create/view
- Loan monitoring view
- Collection sheets view

## Cashier

Likely permissions:

- Repayments view/create
- Loan details view
- Pending dues view
- Print repayment receipts
- View cash/bank accounts if needed

## Accountant

Likely permissions:

- Accounting reports view/export/print
- Chart of accounts view/create/update
- Bank accounts view/create/update
- Journal entry create/post
- General journal/ledger view
- Expenses mark paid
- Asset acquisition/disposal posting

## Supervisor / Auditor

Likely permissions:

- View most operational pages
- Export/print reports
- View audit logs
- No create/update/delete unless explicitly granted

---

# 13. Backend Database Design Hint

A practical backend design:

```text
permissions
- id
- code                  example: expenses.records.create
- feature_id
- action_id
- label                 example: Add Expense
- description
- is_active

permission_modules
- id
- code                  example: expenses
- name

permission_features
- id
- module_id
- code                  example: records
- route_path
- ui_location

permission_actions
- id
- code                  example: create
- name

roles
- id
- name
- description
- is_system_role
- is_active

role_permissions
- role_id
- permission_id

user_roles
- id
- user_id
- role_id
- branch_id
- data_scope            OWN / ASSIGNED / BRANCH / MULTIPLE_BRANCHES / ORGANIZATION
- expires_at
- is_active

user_role_branch_access
- user_role_id
- branch_id

user_permission_overrides
- user_id
- permission_id
- effect                ALLOW / DENY
- expires_at
```

Permissions should be predefined by migrations/developers. Administrators should configure which roles receive those permissions, not type arbitrary permission codes manually.

This lets the frontend render the role configuration screen as grouped checkboxes, while the backend can resolve effective permissions from roles, branch scope, and user-specific overrides.
