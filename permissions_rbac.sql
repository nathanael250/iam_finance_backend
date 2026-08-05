-- IAM Finance Role-Based Access Control (RBAC)
-- Purpose:
--   Store frontend/system permissions so each role can be configured with the
--   exact screens and actions it can perform.
--
-- Safe to run after the existing database.sql because it reuses:
--   roles(id)
--   users(id)
--
-- Recommended permission code format:
--   module.feature.action
--
-- Examples:
--   loans.applications.create
--   expenses.records.approve
--   accounting.journal_entries.post

-- ---------------------------------------------------------------------------
-- 0. Existing Roles Migration
-- ---------------------------------------------------------------------------
-- The original database already has roles(id). These fields make roles safer
-- for a financial system. Prefer deactivation instead of physical deletion.

ALTER TABLE roles
    ADD COLUMN IF NOT EXISTS is_system_role BOOLEAN NOT NULL DEFAULT FALSE AFTER description,
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE AFTER is_system_role,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER created_at;

-- ---------------------------------------------------------------------------
-- 1. Permission Modules
-- ---------------------------------------------------------------------------
-- Examples: loans, expenses, accounting, settings.

CREATE TABLE IF NOT EXISTS permission_modules (
                                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                  code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );

-- ---------------------------------------------------------------------------
-- 2. Permission Features
-- ---------------------------------------------------------------------------
-- A feature is a page, tab, report, or workflow area inside a module.
-- It may be visible in the sidebar, settings hub, tab area, or button workflow.

CREATE TABLE IF NOT EXISTS permission_features (
                                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                   module_id BIGINT NOT NULL,
                                                   code VARCHAR(100) NOT NULL,
    name VARCHAR(160) NOT NULL,
    description TEXT NULL,
    route_path VARCHAR(255) NULL,
    ui_location ENUM(
                        'SIDEBAR',
                        'SETTINGS',
                        'TOPBAR',
                        'TAB',
                        'BUTTON',
                        'REPORT',
                        'HIDDEN_ROUTE',
                        'SYSTEM'
                    ) NOT NULL DEFAULT 'SYSTEM',
    sort_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_permission_features_module
    FOREIGN KEY (module_id) REFERENCES permission_modules(id)
                                                   ON DELETE RESTRICT,
    UNIQUE KEY uq_permission_feature_module_code (module_id, code),
    INDEX idx_permission_features_route (route_path),
    INDEX idx_permission_features_location (ui_location)
    );

-- ---------------------------------------------------------------------------
-- 3. Permission Actions
-- ---------------------------------------------------------------------------
-- Standard verbs used across the system.

CREATE TABLE IF NOT EXISTS permission_actions (
                                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                  code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description TEXT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );

-- ---------------------------------------------------------------------------
-- 4. Permissions
-- ---------------------------------------------------------------------------
-- One permission represents one action on one feature.
-- Example:
--   module: expenses
--   feature: categories
--   action: update
--   code: expenses.categories.update

CREATE TABLE IF NOT EXISTS permissions (
                                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                           feature_id BIGINT NOT NULL,
                                           action_id BIGINT NOT NULL,
                                           code VARCHAR(180) NOT NULL UNIQUE,
    label VARCHAR(180) NOT NULL,
    description TEXT NULL,
    route_path VARCHAR(255) NULL,
    is_menu_permission BOOLEAN NOT NULL DEFAULT FALSE,
    is_workflow_permission BOOLEAN NOT NULL DEFAULT FALSE,
    is_accounting_sensitive BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_permissions_feature
    FOREIGN KEY (feature_id) REFERENCES permission_features(id)
                                                   ON DELETE RESTRICT,
    CONSTRAINT fk_permissions_action
    FOREIGN KEY (action_id) REFERENCES permission_actions(id)
                                                   ON DELETE RESTRICT,
    INDEX idx_permissions_feature (feature_id),
    INDEX idx_permissions_action (action_id),
    INDEX idx_permissions_route (route_path),
    UNIQUE KEY uq_permission_feature_action (feature_id, action_id)
    );

-- ---------------------------------------------------------------------------
-- 5. Role Permissions
-- ---------------------------------------------------------------------------
-- This table answers:
--   "What can this role do?"

CREATE TABLE IF NOT EXISTS role_permissions (
                                                role_id BIGINT NOT NULL,
                                                permission_id BIGINT NOT NULL,
                                                is_allowed BOOLEAN NOT NULL DEFAULT TRUE,
                                                granted_by BIGINT NULL,
                                                granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role
    FOREIGN KEY (role_id) REFERENCES roles(id)
    ON DELETE RESTRICT,
    CONSTRAINT fk_role_permissions_permission
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
    ON DELETE RESTRICT,
    CONSTRAINT fk_role_permissions_granted_by
    FOREIGN KEY (granted_by) REFERENCES users(id)
    ON DELETE SET NULL,
    INDEX idx_role_permissions_allowed (is_allowed)
    );

-- ---------------------------------------------------------------------------
-- 6. User Roles
-- ---------------------------------------------------------------------------
-- A user can have multiple roles. The branch and data scope define which
-- records the user can act on after a permission grants the action itself.

CREATE TABLE IF NOT EXISTS user_roles (
                                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                          user_id BIGINT NOT NULL,
                                          role_id BIGINT NOT NULL,
                                          branch_id BIGINT NULL,
                                          data_scope ENUM(
                                          'OWN',
                                          'ASSIGNED',
                                          'BRANCH',
                                          'MULTIPLE_BRANCHES',
                                          'ORGANIZATION'
) NOT NULL DEFAULT 'OWN',
    assigned_by BIGINT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at DATETIME NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_user_roles_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role
    FOREIGN KEY (role_id) REFERENCES roles(id)
    ON DELETE RESTRICT,
    CONSTRAINT fk_user_roles_branch
    FOREIGN KEY (branch_id) REFERENCES branches(id)
    ON DELETE SET NULL,
    CONSTRAINT fk_user_roles_assigned_by
    FOREIGN KEY (assigned_by) REFERENCES users(id)
    ON DELETE SET NULL,
    UNIQUE KEY uq_user_role_branch (user_id, role_id, branch_id),
    INDEX idx_user_roles_user_active (user_id, is_active),
    INDEX idx_user_roles_role_active (role_id, is_active),
    INDEX idx_user_roles_scope (data_scope),
    INDEX idx_user_roles_expires_at (expires_at)
    );

-- Optional branch list when data_scope = MULTIPLE_BRANCHES.
-- For normal branch-level access, use user_roles.branch_id directly.

CREATE TABLE IF NOT EXISTS user_role_branch_access (
                                                       user_role_id BIGINT NOT NULL,
                                                       branch_id BIGINT NOT NULL,
                                                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                       PRIMARY KEY (user_role_id, branch_id),
    CONSTRAINT fk_user_role_branch_access_user_role
    FOREIGN KEY (user_role_id) REFERENCES user_roles(id)
    ON DELETE CASCADE,
    CONSTRAINT fk_user_role_branch_access_branch
    FOREIGN KEY (branch_id) REFERENCES branches(id)
    ON DELETE RESTRICT,
    INDEX idx_user_role_branch_access_branch (branch_id)
    );

-- Carry existing one-role users into the flexible assignment table.
-- After the backend is updated, authorization should use user_roles instead of
-- users.role_id. The old column can remain temporarily for migration safety.

INSERT IGNORE INTO user_roles (user_id, role_id, branch_id, data_scope)
SELECT
    u.id,
    u.role_id,
    u.branch_id,
    CASE
        WHEN LOWER(r.name) IN ('administrator', 'admin', 'system administrator') THEN 'ORGANIZATION'
        WHEN u.branch_id IS NOT NULL THEN 'BRANCH'
        ELSE 'OWN'
        END AS data_scope
FROM users u
         JOIN roles r ON r.id = u.role_id
WHERE u.role_id IS NOT NULL;

-- ---------------------------------------------------------------------------
-- 7. User Permission Overrides
-- ---------------------------------------------------------------------------
-- Optional table for exceptions.
-- Example:
--   A Loan Officer normally cannot approve loans, but one user can temporarily
--   receive loans.approvals.approve.
--
-- effect:
--   ALLOW = grant permission beyond the user's role
--   DENY  = remove permission even if the role has it

CREATE TABLE IF NOT EXISTS user_permission_overrides (
                                                         user_id BIGINT NOT NULL,
                                                         permission_id BIGINT NOT NULL,
                                                         effect ENUM('ALLOW', 'DENY') NOT NULL,
    reason VARCHAR(500) NULL,
    expires_at DATETIME NULL,
    created_by BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, permission_id),
    CONSTRAINT fk_user_permission_overrides_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE,
    CONSTRAINT fk_user_permission_overrides_permission
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
    ON DELETE RESTRICT,
    CONSTRAINT fk_user_permission_overrides_created_by
    FOREIGN KEY (created_by) REFERENCES users(id)
    ON DELETE SET NULL,
    INDEX idx_user_permission_overrides_effect (effect),
    INDEX idx_user_permission_overrides_expires_at (expires_at)
    );

-- ---------------------------------------------------------------------------
-- 8. Permission Audit Log
-- ---------------------------------------------------------------------------
-- Records changes to role/user permissions.

CREATE TABLE IF NOT EXISTS permission_audit_logs (
                                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                     actor_user_id BIGINT NULL,
                                                     target_role_id BIGINT NULL,
                                                     target_user_id BIGINT NULL,
                                                     target_user_role_id BIGINT NULL,
                                                     permission_id BIGINT NULL,
                                                     action ENUM(
                                                     'CREATE_ROLE',
                                                     'UPDATE_ROLE',
                                                     'ACTIVATE_ROLE',
                                                     'DEACTIVATE_ROLE',
                                                     'ASSIGN_USER_ROLE',
                                                     'REMOVE_USER_ROLE',
                                                     'GRANT_ROLE_PERMISSION',
                                                     'REVOKE_ROLE_PERMISSION',
                                                     'ALLOW_USER_PERMISSION',
                                                     'DENY_USER_PERMISSION',
                                                     'REMOVE_USER_OVERRIDE'
) NOT NULL,
    old_value VARCHAR(255) NULL,
    new_value VARCHAR(255) NULL,
    reason VARCHAR(500) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_permission_audit_actor
    FOREIGN KEY (actor_user_id) REFERENCES users(id)
    ON DELETE SET NULL,
    CONSTRAINT fk_permission_audit_role
    FOREIGN KEY (target_role_id) REFERENCES roles(id)
    ON DELETE SET NULL,
    CONSTRAINT fk_permission_audit_user
    FOREIGN KEY (target_user_id) REFERENCES users(id)
    ON DELETE SET NULL,
    CONSTRAINT fk_permission_audit_user_role
    FOREIGN KEY (target_user_role_id) REFERENCES user_roles(id)
    ON DELETE SET NULL,
    CONSTRAINT fk_permission_audit_permission
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
    ON DELETE SET NULL,
    INDEX idx_permission_audit_role (target_role_id),
    INDEX idx_permission_audit_user (target_user_id),
    INDEX idx_permission_audit_created_at (created_at)
    );

-- ---------------------------------------------------------------------------
-- 9. Seed Standard Actions
-- ---------------------------------------------------------------------------

INSERT INTO permission_actions (code, name, description, sort_order)
VALUES
    ('view', 'View', 'Open a page, tab, report, or list records.', 10),
    ('create', 'Create', 'Create or register a new record.', 20),
    ('update', 'Update', 'Edit an existing record.', 30),
    ('delete', 'Delete', 'Delete or remove a record.', 40),
    ('submit', 'Submit', 'Submit a record into a workflow.', 50),
    ('approve', 'Approve', 'Approve a workflow item.', 60),
    ('reject', 'Reject', 'Reject a workflow item.', 70),
    ('post', 'Post', 'Post an accounting journal or accounting-impacting transaction.', 80),
    ('reverse', 'Reverse', 'Reverse or cancel a posted transaction.', 90),
    ('upload', 'Upload', 'Upload a file, document, or image.', 100),
    ('download', 'Download', 'Download a file or generated document.', 110),
    ('print', 'Print', 'Print a page, report, receipt, or document.', 120),
    ('export', 'Export', 'Export data to CSV, Excel, PDF, or another file format.', 130),
    ('waive', 'Waive', 'Waive fees, penalties, or charges.', 140),
    ('configure', 'Configure', 'Manage system configuration or master data.', 150)
    ON DUPLICATE KEY UPDATE
                         name = VALUES(name),
                         description = VALUES(description),
                         sort_order = VALUES(sort_order),
                         is_active = TRUE;

-- ---------------------------------------------------------------------------
-- 10. Seed Frontend Modules
-- ---------------------------------------------------------------------------

INSERT INTO permission_modules (code, name, description, sort_order)
VALUES
    ('dashboard', 'Dashboard', 'Dashboard KPIs, alerts, and management summary.', 10),
    ('settings', 'Settings', 'System setup, users, roles, branches, and configuration.', 20),
    ('borrowers', 'Borrowers', 'Borrower registration, groups, and documents.', 30),
    ('loans', 'Loans', 'Loan applications, approvals, disbursement, terms, files, and tabs.', 40),
    ('loan_monitoring', 'Loan Monitoring', 'Loan dues, arrears, and past maturity monitoring.', 50),
    ('repayments', 'Repayments', 'Loan repayment recording and repayment reports.', 60),
    ('collateral', 'Collateral', 'Collateral records, documents, images, and collateral calendar.', 70),
    ('collection_sheets', 'Collection Sheets', 'Daily and missed repayment collection sheets.', 80),
    ('expenses', 'Expenses', 'Operational expenses, approvals, categories, and vendors.', 90),
    ('assets', 'Asset Management', 'Fixed assets, categories, depreciation, disposal, and reports.', 100),
    ('accounting', 'Accounting', 'Chart of accounts, journals, ledgers, and financial reports.', 110)
    ON DUPLICATE KEY UPDATE
                         name = VALUES(name),
                         description = VALUES(description),
                         sort_order = VALUES(sort_order),
                         is_active = TRUE;

-- ---------------------------------------------------------------------------
-- 11. Seed Core Features
-- ---------------------------------------------------------------------------
-- The full permission catalog should follow iam_finance_frontend/docs/permissions-matrix.md.
-- These core feature rows are enough to start building the role configuration UI.

INSERT INTO permission_features (module_id, code, name, description, route_path, ui_location, sort_order)
SELECT pm.id, seed.code, seed.name, seed.description, seed.route_path, seed.ui_location, seed.sort_order
FROM permission_modules pm
         JOIN (
    SELECT 'dashboard' module_code, 'home' code, 'Dashboard Home' name, 'Dashboard KPIs and summary.' description, '/dashboard' route_path, 'SIDEBAR' ui_location, 10 sort_order
    UNION ALL SELECT 'settings', 'home', 'Settings Hub', 'Central settings page.', '/dashboard/settings', 'TOPBAR', 10
    UNION ALL SELECT 'settings', 'branches', 'Branches', 'Branch setup.', '/dashboard/branches', 'SETTINGS', 20
    UNION ALL SELECT 'settings', 'roles', 'Roles', 'Role setup and permission assignment.', '/dashboard/roles', 'SETTINGS', 30
    UNION ALL SELECT 'settings', 'users', 'Users', 'User account setup.', '/dashboard/users', 'SETTINGS', 40
    UNION ALL SELECT 'borrowers', 'records', 'Borrowers', 'Borrower records and registration.', '/dashboard/borrowers', 'SIDEBAR', 10
    UNION ALL SELECT 'borrowers', 'groups', 'Borrower Groups', 'Borrower group setup.', '/dashboard/borrower-groups', 'SETTINGS', 20
    UNION ALL SELECT 'borrowers', 'group_members', 'Borrower Group Members', 'Group member setup.', '/dashboard/borrower-group-members', 'SETTINGS', 30
    UNION ALL SELECT 'borrowers', 'document_types', 'Document Types', 'Borrower document type setup.', '/dashboard/document-types', 'SETTINGS', 40
    UNION ALL SELECT 'borrowers', 'documents', 'Borrower Documents', 'Borrower document records.', '/dashboard/borrower-documents', 'SIDEBAR', 50
    UNION ALL SELECT 'loans', 'products', 'Loan Products', 'Loan product setup.', '/dashboard/loan-products', 'SETTINGS', 10
    UNION ALL SELECT 'loans', 'product_penalties', 'Product Penalty Settings', 'Loan product penalty rules.', '/dashboard/loan-products/:productId/penalty-settings', 'BUTTON', 20
    UNION ALL SELECT 'loans', 'records', 'Loans', 'Loan list and details access.', '/dashboard/loans', 'SIDEBAR', 30
    UNION ALL SELECT 'loans', 'applications', 'Loan Applications', 'Loan application form.', '/dashboard/loans/application', 'SIDEBAR', 40
    UNION ALL SELECT 'loans', 'approvals', 'Loan Approvals', 'Approve or reject loans.', '/dashboard/approve-loans', 'SIDEBAR', 50
    UNION ALL SELECT 'loans', 'disbursements', 'Loan Disbursements', 'Disburse approved loans.', '/dashboard/disburse-loan', 'SIDEBAR', 60
    UNION ALL SELECT 'loans', 'details', 'Loan Details', 'Loan details page.', '/dashboard/loans/:loanId', 'HIDDEN_ROUTE', 70
    UNION ALL SELECT 'loans', 'terms', 'Loan Terms Tab', 'Loan terms tab.', NULL, 'TAB', 80
    UNION ALL SELECT 'loans', 'schedule', 'Loan Schedule Tab', 'Loan schedule tab.', NULL, 'TAB', 90
    UNION ALL SELECT 'loans', 'pending_dues', 'Pending Dues Tab', 'Pending dues tab.', NULL, 'TAB', 100
    UNION ALL SELECT 'loans', 'penalties', 'Penalty Settings Tab', 'Loan penalty settings tab.', '/dashboard/loans/:loanId/penalty-settings', 'TAB', 110
    UNION ALL SELECT 'loans', 'repayments', 'Repayments Tab', 'Loan repayments tab.', NULL, 'TAB', 120
    UNION ALL SELECT 'loans', 'collateral', 'Loan Collateral Tab', 'Loan collateral tab.', NULL, 'TAB', 130
    UNION ALL SELECT 'loans', 'expenses', 'Loan Expenses Tab', 'Loan-linked expenses tab.', NULL, 'TAB', 140
    UNION ALL SELECT 'loans', 'other_income', 'Other Income Tab', 'Loan-linked other income tab.', NULL, 'TAB', 150
    UNION ALL SELECT 'loans', 'agreements', 'Agreements Tab', 'Loan agreements and documents tab.', NULL, 'TAB', 160
    UNION ALL SELECT 'loans', 'files', 'Loan Files Tab', 'Loan file workspace.', NULL, 'TAB', 170
    UNION ALL SELECT 'loans', 'comments', 'Loan Comments Tab', 'Loan comments tab.', NULL, 'TAB', 180
    UNION ALL SELECT 'loans', 'audit_logs', 'Audit Logs Tab', 'Loan audit logs tab.', NULL, 'TAB', 190
    UNION ALL SELECT 'loans', 'guarantors', 'Guarantors', 'Loan guarantors.', '/dashboard/guarantors', 'SIDEBAR', 200
    UNION ALL SELECT 'loans', 'calculator', 'Loan Calculator', 'Loan calculator.', '/dashboard/loan-calculator', 'SIDEBAR', 210
    UNION ALL SELECT 'loan_monitoring', 'dues', 'Loan Dues', 'Loans due report.', '/dashboard/loan-dues', 'SIDEBAR', 10
    UNION ALL SELECT 'loan_monitoring', 'arrears', 'Loans In Arrears', 'Loans in arrears report.', '/dashboard/loans-in-arrears', 'SIDEBAR', 20
    UNION ALL SELECT 'loan_monitoring', 'past_maturity', 'Past Maturity', 'Past maturity report.', '/dashboard/past-maturity', 'SIDEBAR', 30
    UNION ALL SELECT 'repayments', 'records', 'Repayments', 'All repayments.', '/dashboard/view-repayments', 'SIDEBAR', 10
    UNION ALL SELECT 'repayments', 'bulk', 'Bulk Repayments', 'Bulk repayment upload and processing.', '/dashboard/bulk-repayments', 'SIDEBAR', 20
    UNION ALL SELECT 'collateral', 'records', 'Collateral', 'Collateral records.', '/dashboard/collaterals', 'SIDEBAR', 10
    UNION ALL SELECT 'collateral', 'calendar', 'Collateral Calendar', 'Collateral calendar.', '/dashboard/calendar', 'SIDEBAR', 20
    UNION ALL SELECT 'collection_sheets', 'daily', 'Daily Collection', 'Daily collection sheet.', '/dashboard/collection-sheets/daily', 'SIDEBAR', 10
    UNION ALL SELECT 'collection_sheets', 'missed', 'Missed Repayments', 'Missed repayments sheet.', '/dashboard/collection-sheets/missed', 'SIDEBAR', 20
    UNION ALL SELECT 'collection_sheets', 'maturity', 'Past Maturity Loans', 'Past maturity collection sheet.', '/dashboard/collection-sheets/maturity', 'SIDEBAR', 30
    UNION ALL SELECT 'expenses', 'records', 'Expenses', 'Expense records.', '/dashboard/expenses', 'SIDEBAR', 10
    UNION ALL SELECT 'expenses', 'approvals', 'Expense Approvals', 'Expense approval workflow.', '/dashboard/expenses/approvals', 'SIDEBAR', 20
    UNION ALL SELECT 'expenses', 'categories', 'Expense Categories', 'Expense category setup.', '/dashboard/expense-categories', 'SETTINGS', 30
    UNION ALL SELECT 'expenses', 'vendors', 'Vendors', 'Vendor setup.', '/dashboard/vendors', 'SETTINGS', 40
    UNION ALL SELECT 'assets', 'records', 'Assets', 'Fixed asset records.', '/dashboard/assets', 'SIDEBAR', 10
    UNION ALL SELECT 'assets', 'categories', 'Asset Categories', 'Asset category setup.', '/dashboard/asset-categories', 'SETTINGS', 20
    UNION ALL SELECT 'assets', 'reports', 'Asset Reports', 'Asset reports.', '/dashboard/assets/reports/:reportType', 'REPORT', 30
    UNION ALL SELECT 'accounting', 'chart_of_accounts', 'Chart of Accounts', 'Chart of accounts setup.', '/dashboard/accounting/chart-of-accounts', 'SIDEBAR', 10
    UNION ALL SELECT 'accounting', 'bank_accounts', 'Bank Accounts', 'Bank account setup.', '/dashboard/accounting/bank-accounts', 'SIDEBAR', 20
    UNION ALL SELECT 'accounting', 'journal_entries', 'Journal Entry', 'Manual journal entry.', '/dashboard/accounting/journal-entry', 'SIDEBAR', 30
    UNION ALL SELECT 'accounting', 'general_journal', 'General Journal', 'General journal report.', '/dashboard/accounting/general-journal', 'SIDEBAR', 40
    UNION ALL SELECT 'accounting', 'general_ledger', 'General Ledger', 'General ledger report.', '/dashboard/accounting/general-ledger', 'SIDEBAR', 50
    UNION ALL SELECT 'accounting', 'trial_balance', 'Trial Balance', 'Trial balance report.', '/dashboard/accounting/trial-balance', 'SIDEBAR', 60
    UNION ALL SELECT 'accounting', 'balance_sheet', 'Balance Sheet', 'Balance sheet report.', '/dashboard/accounting/balance-sheet', 'SIDEBAR', 70
    UNION ALL SELECT 'accounting', 'profit_loss', 'Profit / Loss', 'Profit and loss report.', '/dashboard/accounting/profit-loss', 'SIDEBAR', 80
    UNION ALL SELECT 'accounting', 'cash_flow', 'Cash Flow Accumulated', 'Accumulated cash flow report.', '/dashboard/accounting/cash-flow', 'SIDEBAR', 90
    UNION ALL SELECT 'accounting', 'cash_flow_monthly', 'Cash Flow Monthly', 'Monthly cash flow report.', '/dashboard/accounting/cash-flow-monthly', 'SIDEBAR', 100
) seed ON seed.module_code = pm.code
    ON DUPLICATE KEY UPDATE
                         name = VALUES(name),
                         description = VALUES(description),
                         route_path = VALUES(route_path),
                         ui_location = VALUES(ui_location),
                         sort_order = VALUES(sort_order),
                         is_active = TRUE;

-- ---------------------------------------------------------------------------
-- 12. Example Permission Inserts
-- ---------------------------------------------------------------------------
-- This section gives the pattern to insert permissions.
-- The backend can generate the full list from:
--   iam_finance_frontend/docs/permissions-matrix.md

INSERT INTO permissions (
    feature_id,
    action_id,
    code,
    label,
    description,
    route_path,
    is_menu_permission,
    is_workflow_permission,
    is_accounting_sensitive,
    sort_order
)
SELECT
    pf.id,
    pa.id,
    CONCAT(pm.code, '.', pf.code, '.', pa.code) AS code,
    CONCAT(pa.name, ' ', pf.name) AS label,
    CONCAT(pa.description, ' Feature: ', pf.name) AS description,
    pf.route_path,
    CASE WHEN pa.code = 'view' AND pf.ui_location IN ('SIDEBAR', 'SETTINGS', 'TOPBAR') THEN TRUE ELSE FALSE END,
    CASE WHEN pa.code IN ('submit', 'approve', 'reject', 'post', 'reverse', 'waive') THEN TRUE ELSE FALSE END,
    CASE WHEN pm.code = 'accounting' OR pa.code IN ('post', 'reverse') THEN TRUE ELSE FALSE END,
    pf.sort_order + pa.sort_order
FROM permission_modules pm
         JOIN permission_features pf ON pf.module_id = pm.id
         JOIN permission_actions pa ON pa.code IN ('view', 'create', 'update', 'delete')
WHERE pf.code IN (
                  'branches',
                  'roles',
                  'users',
                  'records',
                  'groups',
                  'group_members',
                  'document_types',
                  'documents',
                  'products',
                  'categories',
                  'vendors',
                  'chart_of_accounts',
                  'bank_accounts'
    )
    ON DUPLICATE KEY UPDATE
                         label = VALUES(label),
                         description = VALUES(description),
                         route_path = VALUES(route_path),
                         is_menu_permission = VALUES(is_menu_permission),
                         is_workflow_permission = VALUES(is_workflow_permission),
                         is_accounting_sensitive = VALUES(is_accounting_sensitive),
                         sort_order = VALUES(sort_order),
                         is_active = TRUE;

-- Workflow/report permissions that are not simple CRUD.

INSERT INTO permissions (
    feature_id,
    action_id,
    code,
    label,
    description,
    route_path,
    is_menu_permission,
    is_workflow_permission,
    is_accounting_sensitive,
    sort_order
)
SELECT pf.id, pa.id, seed.permission_code, seed.label, seed.description,
       pf.route_path, seed.is_menu_permission, seed.is_workflow_permission,
       seed.is_accounting_sensitive, seed.sort_order
FROM (
         SELECT 'dashboard' module_code, 'home' feature_code, 'view' action_code, 'dashboard.home.view' permission_code, 'View Dashboard' label, 'View dashboard KPIs and summary.' description, TRUE is_menu_permission, FALSE is_workflow_permission, FALSE is_accounting_sensitive, 10 sort_order
         UNION ALL SELECT 'settings', 'home', 'view', 'settings.home.view', 'View Settings Hub', 'Open settings hub.', TRUE, FALSE, FALSE, 20
         UNION ALL SELECT 'settings', 'roles', 'configure', 'settings.roles.assign_permissions', 'Assign Role Permissions', 'Assign permissions to roles.', FALSE, TRUE, FALSE, 30
         UNION ALL SELECT 'settings', 'users', 'configure', 'settings.users.assign_access', 'Assign User Access', 'Assign roles, branches, and data scope to user.', FALSE, TRUE, FALSE, 40
         UNION ALL SELECT 'loans', 'applications', 'submit', 'loans.applications.submit', 'Submit Loan Application', 'Submit loan application for review.', FALSE, TRUE, FALSE, 100
         UNION ALL SELECT 'loans', 'applications', 'create', 'loans.applications.copy', 'Copy Loan Application', 'Copy existing loan into a new application.', FALSE, FALSE, FALSE, 110
         UNION ALL SELECT 'loans', 'approvals', 'approve', 'loans.approvals.approve', 'Approve Loan', 'Approve loan application.', FALSE, TRUE, FALSE, 120
         UNION ALL SELECT 'loans', 'approvals', 'reject', 'loans.approvals.reject', 'Reject Loan', 'Reject loan application.', FALSE, TRUE, FALSE, 130
         UNION ALL SELECT 'loans', 'disbursements', 'create', 'loans.disbursements.create', 'Disburse Loan', 'Disburse an approved loan.', FALSE, TRUE, TRUE, 140
         UNION ALL SELECT 'loans', 'disbursements', 'post', 'loans.disbursements.post_journal', 'Post Loan Disbursement Journal', 'Allow backend journal posting for loan disbursement.', FALSE, TRUE, TRUE, 150
         UNION ALL SELECT 'loans', 'repayments', 'create', 'loans.repayments.create', 'Add Loan Repayment', 'Add repayment to loan.', FALSE, TRUE, TRUE, 160
         UNION ALL SELECT 'loans', 'repayments', 'post', 'loans.repayments.post_journal', 'Post Loan Repayment Journal', 'Allow backend journal posting for loan repayment.', FALSE, TRUE, TRUE, 170
         UNION ALL SELECT 'loans', 'penalties', 'waive', 'loans.penalties.waive', 'Waive Loan Penalty', 'Waive generated loan penalty.', FALSE, TRUE, TRUE, 180
         UNION ALL SELECT 'repayments', 'bulk', 'submit', 'repayments.bulk.submit', 'Submit Bulk Repayments', 'Submit bulk repayments.', FALSE, TRUE, TRUE, 190
         UNION ALL SELECT 'expenses', 'records', 'submit', 'expenses.records.submit', 'Submit Expense', 'Submit expense for approval.', FALSE, TRUE, FALSE, 200
         UNION ALL SELECT 'expenses', 'approvals', 'approve', 'expenses.approvals.approve', 'Approve Expense', 'Approve submitted expense.', FALSE, TRUE, FALSE, 210
         UNION ALL SELECT 'expenses', 'approvals', 'reject', 'expenses.approvals.reject', 'Reject Expense', 'Reject submitted expense.', FALSE, TRUE, FALSE, 220
         UNION ALL SELECT 'expenses', 'records', 'post', 'expenses.records.post_journal', 'Post Expense Payment Journal', 'Allow backend journal posting when expense is paid.', FALSE, TRUE, TRUE, 230
         UNION ALL SELECT 'assets', 'records', 'post', 'assets.records.post_journal', 'Post Asset Journal', 'Allow backend journal posting for asset acquisition, depreciation, and disposal.', FALSE, TRUE, TRUE, 240
         UNION ALL SELECT 'accounting', 'journal_entries', 'post', 'accounting.journal_entries.post', 'Post Manual Journal', 'Post manual accounting journal.', FALSE, TRUE, TRUE, 260
         UNION ALL SELECT 'accounting', 'general_journal', 'reverse', 'accounting.general_journal.reverse', 'Reverse Journal Entry', 'Reverse posted journal entry if supported.', FALSE, TRUE, TRUE, 270
         UNION ALL SELECT 'accounting', 'trial_balance', 'export', 'accounting.trial_balance.export', 'Export Trial Balance', 'Export trial balance report.', FALSE, FALSE, FALSE, 280
         UNION ALL SELECT 'accounting', 'trial_balance', 'print', 'accounting.trial_balance.print', 'Print Trial Balance', 'Print trial balance report.', FALSE, FALSE, FALSE, 290
         UNION ALL SELECT 'accounting', 'general_ledger', 'export', 'accounting.general_ledger.export', 'Export General Ledger', 'Export general ledger.', FALSE, FALSE, FALSE, 300
         UNION ALL SELECT 'accounting', 'general_ledger', 'print', 'accounting.general_ledger.print', 'Print General Ledger', 'Print general ledger.', FALSE, FALSE, FALSE, 310
     ) seed
         JOIN permission_modules pm ON pm.code = seed.module_code
         JOIN permission_features pf ON pf.module_id = pm.id AND pf.code = seed.feature_code
         JOIN permission_actions pa ON pa.code = seed.action_code
    ON DUPLICATE KEY UPDATE
                         label = VALUES(label),
                         description = VALUES(description),
                         route_path = VALUES(route_path),
                         is_menu_permission = VALUES(is_menu_permission),
                         is_workflow_permission = VALUES(is_workflow_permission),
                         is_accounting_sensitive = VALUES(is_accounting_sensitive),
                         sort_order = VALUES(sort_order),
                         is_active = TRUE;

-- ---------------------------------------------------------------------------
-- 13. Useful Views
-- ---------------------------------------------------------------------------

CREATE OR REPLACE VIEW v_role_permissions AS
SELECT
    r.id AS role_id,
    r.name AS role_name,
    p.id AS permission_id,
    p.code AS permission_code,
    pm.code AS module_code,
    pf.code AS feature_code,
    pa.code AS action_code,
    p.label,
    p.description,
    p.route_path,
    p.is_menu_permission,
    p.is_workflow_permission,
    p.is_accounting_sensitive,
    rp.is_allowed
FROM roles r
         JOIN role_permissions rp ON rp.role_id = r.id
         JOIN permissions p ON p.id = rp.permission_id
         JOIN permission_features pf ON pf.id = p.feature_id
         JOIN permission_modules pm ON pm.id = pf.module_id
         JOIN permission_actions pa ON pa.id = p.action_id
WHERE p.is_active = TRUE
  AND r.is_active = TRUE
  AND pm.is_active = TRUE
  AND pf.is_active = TRUE
  AND pa.is_active = TRUE;

CREATE OR REPLACE VIEW v_user_effective_permissions AS
SELECT DISTINCT
    u.id AS user_id,
    u.email AS user_email,
    u.name AS user_name,
    r.id AS role_id,
    r.name AS role_name,
    ur.branch_id,
    ur.data_scope,
    p.id AS permission_id,
    p.code AS permission_code,
    pm.code AS module_code,
    pf.code AS feature_code,
    pa.code AS action_code,
    p.label,
    p.route_path,
    'ROLE' AS source
FROM users u
         JOIN user_roles ur
              ON ur.user_id = u.id
                  AND ur.is_active = TRUE
                  AND (ur.expires_at IS NULL OR ur.expires_at > NOW())
         JOIN roles r
              ON r.id = ur.role_id
                  AND r.is_active = TRUE
         JOIN role_permissions rp ON rp.role_id = r.id AND rp.is_allowed = TRUE
         JOIN permissions p ON p.id = rp.permission_id
         JOIN permission_features pf ON pf.id = p.feature_id
         JOIN permission_modules pm ON pm.id = pf.module_id
         JOIN permission_actions pa ON pa.id = p.action_id
         LEFT JOIN user_permission_overrides deny_override
                   ON deny_override.user_id = u.id
                       AND deny_override.permission_id = p.id
                       AND deny_override.effect = 'DENY'
                       AND (deny_override.expires_at IS NULL OR deny_override.expires_at > NOW())
WHERE p.is_active = TRUE
  AND pm.is_active = TRUE
  AND pf.is_active = TRUE
  AND pa.is_active = TRUE
  AND deny_override.permission_id IS NULL

UNION

SELECT DISTINCT
    u.id AS user_id,
    u.email AS user_email,
    u.name AS user_name,
    NULL AS role_id,
    NULL AS role_name,
    NULL AS branch_id,
    'ORGANIZATION' AS data_scope,
    p.id AS permission_id,
    p.code AS permission_code,
    pm.code AS module_code,
    pf.code AS feature_code,
    pa.code AS action_code,
    p.label,
    p.route_path,
    'USER_OVERRIDE' AS source
FROM users u
         JOIN user_permission_overrides allow_override
              ON allow_override.user_id = u.id
                  AND allow_override.effect = 'ALLOW'
                  AND (allow_override.expires_at IS NULL OR allow_override.expires_at > NOW())
         JOIN permissions p ON p.id = allow_override.permission_id
         JOIN permission_features pf ON pf.id = p.feature_id
         JOIN permission_modules pm ON pm.id = pf.module_id
         JOIN permission_actions pa ON pa.id = p.action_id
         LEFT JOIN user_permission_overrides deny_override
                   ON deny_override.user_id = u.id
                       AND deny_override.permission_id = p.id
                       AND deny_override.effect = 'DENY'
                       AND (deny_override.expires_at IS NULL OR deny_override.expires_at > NOW())
WHERE p.is_active = TRUE
  AND pm.is_active = TRUE
  AND pf.is_active = TRUE
  AND pa.is_active = TRUE
  AND deny_override.permission_id IS NULL;

-- ---------------------------------------------------------------------------
-- 14. Example Role Grant
-- ---------------------------------------------------------------------------
-- Give every permission to Administrator role if it exists.
-- Uncomment when you are ready.
--
-- INSERT INTO role_permissions (role_id, permission_id, is_allowed)
-- SELECT r.id, p.id, TRUE
-- FROM roles r
-- JOIN permissions p
-- WHERE LOWER(r.name) IN ('administrator', 'admin', 'system administrator')
-- ON DUPLICATE KEY UPDATE is_allowed = TRUE;
