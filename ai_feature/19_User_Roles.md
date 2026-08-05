# User Roles

Knowledge Object Metadata:

| Field | Value |
|---|---|
| Knowledge Object | User Roles and Permissions |
| Module Number | 19 |
| Version | 1.0 |
| Status | Implemented |
| AI Ready | Yes |
| Dataset Ready | Yes |
| RAG Ready | Yes |
| Business Owner | Administration Team |
| Technical Owner | Backend Engineering Team |
| Primary Backend Packages | `users`, `roles`, `rbac`, `security` |
| Primary Business Services | `RoleService`, `RbacService` |
| Last Updated | 2026-08-04 |

AI Confidence:

High.

Reason:

Role CRUD, permission listing, role permission replacement, user role assignment, user role deactivation, effective permission retrieval, JWT permission claims, and RBAC entities are implemented in the backend source.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/roles/controller/RoleController.java`
- `src/main/java/org/example/iam_charity_backend/roles/service/RoleServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/roles/entity/Role.java`
- `src/main/java/org/example/iam_charity_backend/rbac/controller/RbacController.java`
- `src/main/java/org/example/iam_charity_backend/rbac/service/RbacServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/rbac/entity/Permission.java`
- `src/main/java/org/example/iam_charity_backend/rbac/entity/RolePermission.java`
- `src/main/java/org/example/iam_charity_backend/rbac/entity/UserRole.java`
- `src/main/java/org/example/iam_charity_backend/rbac/entity/UserPermissionOverride.java`
- `src/main/java/org/example/iam_charity_backend/users/entity/User.java`
- `src/main/java/org/example/iam_charity_backend/security/JwtService.java`
- `src/main/java/org/example/iam_charity_backend/security/JwtAuthenticationFilter.java`
- `api-doc.md`
- `permissions-matrix.md`
- `permissions_rbac.sql`

---

## 1. Overview

The User Roles module controls application access.

It manages:

- Roles.
- Role permissions.
- User role assignments.
- Effective user permissions.
- Permission metadata.
- Active/inactive role behavior.
- Optional branch and data scope on user role assignments.
- JWT permission claims.

Business objective:

Ensure each user can access only the modules, screens, workflows, and sensitive actions they are authorized to use.

Why it exists:

A finance system contains sensitive workflows such as loan approval, disbursement, repayment posting, accounting journals, expense approval, and asset posting. User Roles provide controlled access to those actions.

How it fits into the finance system:

```mermaid
flowchart TD
    A[Permission Catalog] --> B[Role Permissions]
    C[Roles] --> B
    C --> D[User Role Assignment]
    E[Users] --> D
    D --> F[Effective Permissions]
    G[Permission Overrides] --> F
    F --> H[JWT Claims and Authorization]
```

Important implementation note:

The backend has both a primary role reference on `User.role` and RBAC role assignments in `user_roles`. Effective permission calculation uses active RBAC user role assignments and allowed overrides.

---

## 2. Business Concepts

User:

A login account with name, email, password, phone, role, optional branch, status, and login timestamps.

Role:

A named access profile such as Administrator, Manager, Loan Officer, Accountant, or Cashier.

System Role:

A role marked as system-managed by the `systemRole` flag.

Permission:

A fine-grained authorization code representing one screen, menu, workflow, or action.

Permission Module:

The broad module category for a permission.

Permission Feature:

The feature or screen area inside a permission module.

Permission Action:

The action such as view, create, update, delete, approve, export, print, or post journal.

Role Permission:

A permission granted to a role.

User Role:

An assignment of a role to a user. It may include branch, data scope, assigned-by user, assignment time, expiry, and active flag.

Data Scope:

A string stored on user role assignment that defaults to `OWN` when not supplied.

Permission Override:

A user-specific permission rule with effect such as `ALLOW` or `DENY`.

Effective Permissions:

The final permission codes available to a user after combining active role permissions and active allowed overrides, with denied permissions excluded by repository logic.

Accounting-Sensitive Permission:

A permission marked as sensitive because it affects accounting or finance-critical workflows.

JWT Permission Claims:

Permissions included in the user token by the JWT service.

---

## 3. Database Mapping

AI usage rule:

The AI assistant must not generate database queries for users. It should use RBAC backend services, REST endpoints, and trusted response models.

Backend Business Services:

| Service | Responsibility |
|---|---|
| `RoleService` | Create, list, retrieve, update, and delete roles. |
| `RbacService` | List permissions, manage role permissions, assign/deactivate user roles, and calculate effective permissions. |
| `JwtService` | Adds effective permission codes to JWT claims. |
| `AuthenticatedUserDetailsService` | Loads user authorities from effective permission codes. |

Trusted Data Providers:

| Data Need | Use This Provider | Trusted Response |
|---|---|---|
| Create role | `POST /api/roles` | `RoleResponse` |
| List roles | `GET /api/roles` | `PageResponse<RoleResponse>` |
| Get role | `GET /api/roles/{id}` | `RoleResponse` |
| Update role | `PUT /api/roles/{id}` | `RoleResponse` |
| Delete role | `DELETE /api/roles/{id}` | Success response |
| List permissions | `GET /api/permissions` | `List<PermissionResponse>` |
| Get role permissions | `GET /api/roles/{roleId}/permissions` | `RolePermissionResponse` |
| Replace role permissions | `PUT /api/roles/{roleId}/permissions` | `RolePermissionResponse` |
| Get user roles | `GET /api/users/{userId}/roles` | `List<UserRoleResponse>` |
| Assign user role | `POST /api/users/{userId}/roles` | `UserRoleResponse` |
| Deactivate user role | `DELETE /api/users/{userId}/roles/{userRoleId}` | Success response |
| Get effective permissions | `GET /api/users/{userId}/permissions` | `UserEffectivePermissionsResponse` |

Primary tables:

| Table | Purpose |
|---|---|
| `users` | Stores login users and primary role reference. |
| `roles` | Stores role definitions. |
| `permission_modules` | Stores module metadata. |
| `permission_features` | Stores feature metadata. |
| `permission_actions` | Stores action metadata. |
| `permissions` | Stores permission codes and metadata. |
| `role_permissions` | Stores permissions granted to roles. |
| `user_roles` | Stores role assignments for users. |
| `user_permission_overrides` | Stores user-specific allow/deny overrides. |

AI Knowledge Relationship Map:

```mermaid
flowchart TD
    A[Permission Module] --> B[Permission Feature]
    B --> C[Permission]
    D[Permission Action] --> C
    E[Role] --> F[Role Permission]
    C --> F
    G[User] --> H[User Role]
    E --> H
    C --> I[User Permission Override]
    G --> I
    F --> J[Effective Permissions]
    I --> J
```

---

## 4. Entity Fields

### Role

Table:

`roles`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | Generated by database. | `3` |
| `name` | `name` | String | Yes | No | None | Role name. | Required; unique. | `Accountant` |
| `description` | `description` | String | No | Yes | None | Role description. | Optional. | `Can manage accounting reports` |
| `systemRole` | `is_system_role` | Boolean | Yes | No | `false` | Whether role is system-managed. | Entity default false. | `false` |
| `active` | `is_active` | Boolean | Yes | No | `true` | Whether role is active. | Entity default true. | `true` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | Set on create. | `2026-07-01T10:00:00` |
| `updatedAt` | `updated_at` | LocalDateTime | Yes | No | Current timestamp | Update timestamp. | Set on create/update. | `2026-07-01T10:00:00` |

### User

Table:

`users`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Example |
|---|---|---:|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | `7` |
| `role` | `role_id` | Role | Yes | No | None | Primary role reference. | `Accountant` |
| `branch` | `branch_id` | Branch | No | Yes | None | Optional branch. | `Kigali` |
| `name` | `name` | String | Yes | No | None | User name. | `Jane Doe` |
| `email` | `email` | String | Yes | No | None | Login email. | `jane@example.com` |
| `phone` | `phone` | String | No | Yes | None | User phone. | `0788000000` |
| `password` | `password` | String | Yes | No | None | Encoded password. | Encoded value |
| `status` | `status` | Enum | Yes | No | `ACTIVE` | User status. | `ACTIVE` |
| `lastLoginAt` | `last_login_at` | LocalDateTime | No | Yes | None | Last successful login time. | `2026-08-04T09:00:00` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | `2026-07-01T10:00:00` |
| `updatedAt` | `updated_at` | LocalDateTime | Yes | No | Current timestamp | Update timestamp. | `2026-07-01T10:00:00` |

### Permission

Table:

`permissions`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Example |
|---|---|---:|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Primary identifier. | `101` |
| `feature` | `feature_id` | PermissionFeature | Yes | No | None | Permission feature. | `loan_approval` |
| `action` | `action_id` | PermissionAction | Yes | No | None | Permission action. | `approve` |
| `code` | `code` | String | Yes | No | None | Unique permission code. | `loans.approvals.approve` |
| `label` | `label` | String | Yes | No | None | User-facing label. | `Approve Loan` |
| `description` | `description` | String | No | Yes | None | Permission explanation. | `Allows loan approval` |
| `routePath` | `route_path` | String | No | Yes | None | Related frontend route. | `/dashboard/accounting/profit-loss` |
| `menuPermission` | `is_menu_permission` | Boolean | Yes | No | `false` | Whether permission controls menu visibility. | `true` |
| `workflowPermission` | `is_workflow_permission` | Boolean | Yes | No | `false` | Whether permission controls workflow action. | `true` |
| `accountingSensitive` | `is_accounting_sensitive` | Boolean | Yes | No | `false` | Whether permission affects accounting-sensitive behavior. | `true` |
| `active` | `is_active` | Boolean | Yes | No | `true` | Whether permission is active. | `true` |
| `sortOrder` | `sort_order` | Integer | Yes | No | `0` | Display order. | `10` |

### RolePermission

Table:

`role_permissions`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Example |
|---|---|---:|---|---|---|---|---|
| `role` | `role_id` | Role | Yes | No | None | Role receiving permission. | `Accountant` |
| `permission` | `permission_id` | Permission | Yes | No | None | Granted permission. | `accounting.profit_loss.view` |
| `allowed` | `is_allowed` | Boolean | Yes | No | `true` | Whether permission is allowed. | `true` |
| `grantedBy` | `granted_by` | User | No | Yes | None | User who granted permission. | `Admin` |
| `grantedAt` | `granted_at` | LocalDateTime | Yes | No | Current timestamp | Grant timestamp. | `2026-08-04T10:00:00` |

### UserRole

Table:

`user_roles`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Example |
|---|---|---:|---|---|---|---|---|
| `id` | `id` | Long | Yes | No | Generated | Assignment identifier. | `21` |
| `user` | `user_id` | User | Yes | No | None | Assigned user. | `Jane Doe` |
| `role` | `role_id` | Role | Yes | No | None | Assigned role. | `Accountant` |
| `branch` | `branch_id` | Branch | No | Yes | None | Optional branch scope. | `Kigali` |
| `dataScope` | `data_scope` | String | Yes | No | `OWN` | Data access scope. | `OWN` |
| `assignedBy` | `assigned_by` | User | No | Yes | None | Assigning user. | `Admin` |
| `assignedAt` | `assigned_at` | LocalDateTime | Yes | No | Current timestamp | Assignment timestamp. | `2026-08-04T10:00:00` |
| `expiresAt` | `expires_at` | LocalDateTime | No | Yes | None | Optional expiry. | `2026-12-31T23:59:59` |
| `active` | `is_active` | Boolean | Yes | No | `true` | Whether assignment is active. | `true` |

### UserPermissionOverride

Table:

`user_permission_overrides`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Example |
|---|---|---:|---|---|---|---|---|
| `user` | `user_id` | User | Yes | No | None | User receiving override. | `Jane Doe` |
| `permission` | `permission_id` | Permission | Yes | No | None | Overridden permission. | `loans.approvals.approve` |
| `effect` | `effect` | String | Yes | No | None | Override effect. | `DENY` |
| `reason` | `reason` | String | No | Yes | None | Override reason. | `Temporary restriction` |
| `expiresAt` | `expires_at` | LocalDateTime | No | Yes | None | Optional expiry. | `2026-09-01T00:00:00` |
| `createdBy` | `created_by` | User | No | Yes | None | User creating override. | `Admin` |
| `createdAt` | `created_at` | LocalDateTime | Yes | No | Current timestamp | Creation timestamp. | `2026-08-04T10:00:00` |

---

## 5. Business Workflow

### Workflow 1: Create role and assign permissions

```mermaid
flowchart TD
    A[Admin creates role] --> B[Validate role name]
    B --> C[Save role]
    C --> D[Admin selects permissions]
    D --> E[Replace role permissions]
    E --> F[Delete old role permissions]
    F --> G[Save selected permissions]
    G --> H[Role permissions active]
```

### Workflow 2: Assign role to user

```mermaid
flowchart TD
    A[Admin selects user] --> B[Select role]
    B --> C[Optional branch]
    C --> D[Optional data scope]
    D --> E[Optional expiry]
    E --> F[Save user role]
    F --> G[Role contributes to effective permissions]
```

### Workflow 3: Calculate effective permissions

```mermaid
flowchart TD
    A[User ID] --> B[Load active role permission codes]
    B --> C[Exclude denied overrides in repository logic]
    C --> D[Add active allowed overrides]
    D --> E[Remove duplicates]
    E --> F[Return permission code list]
```

### Workflow 4: User authenticates

```mermaid
flowchart TD
    A[User logs in] --> B[Backend validates credentials]
    B --> C[Load effective permissions]
    C --> D[Create JWT with permissions claim]
    D --> E[Frontend and backend use permissions for access]
```

---

## 6. Business Rules

### Implemented Rules

1. Role request is required.
2. Role name is required on create.
3. Role name cannot be empty on update.
4. Role name must be unique.
5. Role not found returns not found.
6. Permission assignment request is required when replacing role permissions.
7. Replacing role permissions deletes existing permissions for the role first.
8. Only supplied permission IDs remain assigned after replacement.
9. Role permission assignment requires existing role.
10. Role permission assignment requires existing permissions.
11. `grantedBy` is optional, but if supplied user must exist.
12. User role assignment request is required.
13. User role assignment requires `roleId`.
14. User role assignment requires existing user.
15. User role assignment requires existing role.
16. Optional branch ID must reference an existing branch.
17. Optional assigned-by user must exist.
18. User role data scope defaults to `OWN` when blank or missing.
19. User role assignment stores optional expiry.
20. Deactivating user role validates user exists.
21. Deactivating user role validates assignment exists and belongs to user.
22. Effective permissions require existing user.
23. Effective permissions include role-derived permission codes.
24. Effective permissions include allowed user override permission codes.
25. Duplicate permission codes are removed by ordered set behavior.
26. JWT service adds effective permissions to token claims.

### Decision Rules

IF user cannot access a feature

THEN check effective permissions first.

IF permission is missing from effective permissions

THEN check role assignment, role permissions, and overrides.

IF user role is inactive

THEN it should not contribute to access.

IF user role is expired

THEN it should not contribute to access based on repository behavior.

IF permission is denied by override

THEN role-derived access should be excluded.

IF permission is allowed by override

THEN it should be included if active and unexpired.

IF admin replaces role permissions

THEN previous role permission set is replaced, not merged.

IF user asks who can post journals

THEN search roles with accounting journal posting permissions.

IF user asks why action is blocked

THEN compare required permission with effective permissions.

### Not Implemented or Not Confirmed

| Feature | Status | Notes |
|---|---|---|
| User permission override management endpoints | Not Confirmed | Override entity and repository exist; controller endpoints were not confirmed in inspected RBAC controller. |
| Role soft delete | Not Implemented in role service | Delete role calls repository delete. |
| Prevent deleting system role | Not Confirmed | `systemRole` field exists, but service does not block deletion in inspected code. |
| Role permission patch/add/remove endpoint | Not Implemented | Current endpoint replaces all permissions for a role. |
| Permission creation via API | Not Confirmed | Permissions appear designed as seeded/developer-defined records. |

---

## 7. Validation Rules

Role validation:

| Validation | Backend Message |
|---|---|
| Missing role request | `Role request is required` |
| Missing role name | `Role name is required` |
| Empty role name on update | `Role name cannot be empty` |
| Duplicate role name | `Role name already exists` |
| Missing role | `Role not found` |

RBAC validation:

| Validation | Backend Message |
|---|---|
| Missing permission assignment request | `Permission assignment request is required` |
| Missing user role assignment request | `User role assignment request is required` |
| Missing role ID for user role | `Role is required` |
| Missing user | `User not found` |
| Missing role | `Role not found` |
| Missing branch | `Branch not found` |
| Missing permission | `Permission not found` |
| Missing user role | `User role not found` |
| User role belongs to different user | `User role not found for user` |

Frontend validation:

The frontend should require role name, prevent duplicate-looking role names where possible, require role selection for user role assignment, and show warning that replacing role permissions overwrites previous permissions.

---

## 8. Permissions

Administrative permissions from permission documentation include:

| Permission Pattern | Meaning |
|---|---|
| `settings.users.*` | User management access. |
| `settings.roles.*` | Role management access. |
| `settings.roles.assign_permissions` | Assign permissions to roles. |
| `settings.users.assign_access` | Assign access or roles to users. |

Permission categories:

| Category | Meaning |
|---|---|
| Menu Permission | Controls menu or route visibility. |
| Workflow Permission | Controls business actions such as approve, disburse, or post journal. |
| Accounting-Sensitive Permission | Controls finance-critical actions that may affect accounting. |

Examples of accounting-sensitive permissions:

- `accounting.journal_entries.post`
- `loans.disbursements.post_journal`
- `loans.repayments.post_journal`
- `expenses.records.post_journal`
- `assets.records.post_journal`

---

## 9. Accounting Impact

User Roles have no direct accounting journal impact.

They do not:

- Create journal entries.
- Debit accounts.
- Credit accounts.
- Modify balances.

They do:

- Control who can perform accounting-sensitive actions.
- Control who can view accounting reports.
- Control who can post manual journals if permissions are enforced at the application layer.
- Control access to loan, expense, and asset workflows that may generate accounting entries.

---

## 10. API Documentation

Role endpoints:

```http
POST /api/roles
GET /api/roles?page=0&size=10
GET /api/roles/{id}
PUT /api/roles/{id}
DELETE /api/roles/{id}
Authorization: Bearer <token>
```

Create role request:

```json
{
  "name": "Accountant",
  "description": "Can view accounting reports"
}
```

Permission endpoints:

```http
GET /api/permissions
GET /api/roles/{roleId}/permissions
PUT /api/roles/{roleId}/permissions
Authorization: Bearer <token>
```

Replace role permissions request:

```json
{
  "permissionIds": [1, 2, 3],
  "grantedBy": 1
}
```

User role endpoints:

```http
GET /api/users/{userId}/roles
POST /api/users/{userId}/roles
DELETE /api/users/{userId}/roles/{userRoleId}
GET /api/users/{userId}/permissions
Authorization: Bearer <token>
```

Assign user role request:

```json
{
  "roleId": 3,
  "branchId": 1,
  "dataScope": "OWN",
  "assignedBy": 1,
  "expiresAt": "2026-12-31T23:59:59"
}
```

---

## 11. AI Tool Mapping

| AI Tool | Use When | Inputs | Output |
|---|---|---|---|
| `createRole()` | Admin wants a new role. | name, description | Role |
| `listRoles()` | User asks what roles exist. | page, size | Role page |
| `getRole()` | User asks for one role. | roleId | Role detail |
| `updateRole()` | Admin edits role name/description. | roleId, fields | Updated role |
| `deleteRole()` | Admin removes role. | roleId | Deletion result |
| `listPermissions()` | Admin wants permission catalog. | none | Permission list |
| `getRolePermissions()` | User asks what a role can do. | roleId | Role permissions |
| `replaceRolePermissions()` | Admin changes role access. | roleId, permissionIds, grantedBy | Role permission response |
| `getUserRoles()` | User asks assigned roles. | userId | User role list |
| `assignUserRole()` | Admin grants role to user. | userId, roleId, branchId, dataScope, expiresAt | User role |
| `deactivateUserRole()` | Admin removes a role assignment. | userId, userRoleId | Success |
| `getEffectivePermissions()` | User asks why access is allowed or denied. | userId | Permission codes |
| `explainAccessDecision()` | User asks why button/page is hidden. | userId, required permission | Explanation |

Tool usage rules:

- Use effective permissions for final access diagnosis.
- Use role permissions to explain what a role grants.
- Use user roles to explain why a user should inherit role permissions.
- Warn that replacing role permissions overwrites previous grants.
- Do not claim override management endpoints exist unless confirmed.

---

## 12. Navigation

Frontend routes:

| Screen | Route |
|---|---|
| Users | `/dashboard/users` |
| Roles | `/dashboard/roles` |
| Settings | `/dashboard/settings` |

Navigation context:

If user says:

Open users.

Navigate:

`/dashboard/users`

If user says:

Open roles.

Navigate:

`/dashboard/roles`

If user says:

Manage permissions.

Navigate:

`/dashboard/roles`

---

## 13. Example User Questions

1. Create a new role.
2. Show all roles.
3. What permissions does this role have?
4. Assign accounting permissions to Accountant.
5. Replace permissions for this role.
6. Why did this role lose access?
7. Assign this user to Accountant role.
8. Show this user's roles.
9. Remove this user's role.
10. What permissions does this user have?
11. Why can't this user approve loans?
12. Why can't this user post journals?
13. Which permission is needed for Profit & Loss?
14. Which permission is needed for Trial Balance?
15. Which permissions are accounting-sensitive?
16. Can this user view Balance Sheet?
17. Can this user disburse loans?
18. Can this user record repayments?
19. What does data scope mean?
20. What happens when a user role expires?
21. What happens when a user role is inactive?
22. What does DENY override do?
23. What does ALLOW override do?
24. Does role change post accounting?
25. Why is my token unauthorized?
26. Are permissions included in JWT?
27. What is a menu permission?
28. What is a workflow permission?
29. Can administrators create arbitrary permissions?
30. Can I delete a system role?

---

## 14. AI Reasoning Guide

### AI Explanation Rules

If user asks:

Why can't this user perform an action?

AI should:

1. Identify the required permission code.
2. Retrieve effective permissions for the user.
3. Check if the code exists.
4. If missing, retrieve user roles.
5. Retrieve role permissions.
6. Check inactive/expired role conditions where visible.
7. Explain likely missing grant or override.

If user asks:

Give this role new permissions.

AI should:

1. Retrieve permission catalog.
2. Resolve permission IDs.
3. Warn that replacement overwrites existing role permissions.
4. Submit complete permission ID list.

If user asks:

Who can post journals?

AI should:

1. Find the journal posting permission.
2. Search role permissions if tool support exists.
3. Explain roles containing `accounting.journal_entries.post`.
4. Mention effective user permissions are the final authority.

### AI Response Templates

Access Diagnosis:

```text
User:
Requested Action:
Required Permission:
Permission Present:
Roles Checked:
Overrides:
Conclusion:
Recommended Fix:
```

Role Summary:

```text
Role:
Active:
System Role:
Permissions:
Accounting-Sensitive Permissions:
Available Actions:
```

User Access Summary:

```text
User:
Status:
Assigned Roles:
Effective Permissions:
Data Scope:
Branch:
Access Notes:
```

### Dataset Pattern

User:

Why can't Jane approve loans?

AI reasoning:

```text
Identify required permission loans.approvals.approve
Get Jane's effective permissions
Check if permission exists
If missing, inspect Jane's roles and role permissions
Explain missing permission or inactive/expired role
```

Expected answer:

```text
Jane cannot approve loans because her effective permissions do not include the loan approval permission.
```

---

## 15. Related Modules

| Module | Relationship |
|---|---|
| Users | User accounts receive roles and effective permissions. |
| Settings | User and role administration is usually part of settings. |
| Accounting | Permissions control report access and journal posting. |
| Loan Approval | Approval requires workflow permissions. |
| Loan Disbursement | Disbursement and journal posting are sensitive actions. |
| Repayments | Repayment posting may require accounting-sensitive permission. |
| Expenses | Expense approval/payment may require permissions. |
| Assets | Asset posting and disposal can require permissions. |

---

## 16. Keywords

user roles, roles, permissions, RBAC, access control, authorization, effective permissions, role permissions, user role assignment, permission override, allow, deny, data scope, branch scope, JWT permissions.

Synonyms:

| Internal Term | User Synonyms |
|---|---|
| Role | access profile, job role, security role |
| Permission | access right, privilege, ability, authorization |
| Effective Permissions | final permissions, actual access, current access |
| User Role | assigned role, access assignment, role grant |
| Permission Override | special access, exception, allow/deny rule |

---

## 17. FAQs

Q: Do role changes create accounting journals?

A: No.

Q: What determines final user access?

A: Effective permissions.

Q: What happens when role permissions are replaced?

A: Existing role permissions are deleted and replaced with the submitted permission IDs.

Q: Is `dataScope` required?

A: If missing or blank, the backend defaults it to `OWN`.

Q: Are permissions included in JWT?

A: Yes. The JWT service adds effective permission codes to the token claims.

Q: Can a role be inactive?

A: Yes. Role has an `active` field.

Q: Can a user role expire?

A: Yes. User role has optional `expiresAt`.

Q: Can a user have permission overrides?

A: The entity and repository support overrides. Management endpoints were not confirmed in the inspected controller.

---

## 18. Common Errors

### Error: Role request is required

Cause:

Role request body is missing.

Resolution:

Provide role name and optional description.

### Error: Role name is required

Cause:

Create request has no role name.

Resolution:

Enter a role name.

### Error: Role name already exists

Cause:

A role with that name already exists.

Resolution:

Use a unique role name or update the existing role.

### Error: Permission assignment request is required

Cause:

Role permission replacement request is missing.

Resolution:

Provide permission IDs.

### Error: Role is required

Cause:

User role assignment has no role ID.

Resolution:

Select a role.

### Error: Permission not found

Cause:

One submitted permission ID does not exist.

Resolution:

Retrieve permission catalog and use valid IDs.

### Error: User role not found for user

Cause:

The assignment ID does not belong to the selected user.

Resolution:

Retrieve the user's roles and use the correct assignment ID.

### Error: User lacks access

Cause:

Required permission is missing from effective permissions.

Resolution:

Assign the correct role permission or resolve override/expiry issues.

---

## 19. Developer Notes

### Implementation Notes

- `RoleController` exposes `/api/roles`.
- `RbacController` exposes RBAC endpoints under `/api`.
- `RoleServiceImpl.deleteRole()` deletes the role entity directly.
- `RbacServiceImpl.replaceRolePermissions()` deletes all existing permissions for a role before saving the submitted list.
- `RbacServiceImpl.assignUserRole()` defaults blank `dataScope` to `OWN`.
- `RbacServiceImpl.deactivateUserRole()` sets `active=false`; it does not delete the assignment.
- `RbacServiceImpl.getEffectivePermissionCodes()` combines role-derived permissions and allowed overrides into a `LinkedHashSet`.
- `JwtService` includes effective permissions in token claims.

### Business Events

| Event | Source | Result |
|---|---|---|
| Role Created | Role endpoint | New role saved. |
| Role Updated | Role endpoint | Role metadata updated. |
| Role Deleted | Role endpoint | Role removed. |
| Role Permissions Replaced | RBAC endpoint | Role permission set overwritten. |
| User Role Assigned | RBAC endpoint | User receives role assignment. |
| User Role Deactivated | RBAC endpoint | Assignment becomes inactive. |
| Effective Permissions Retrieved | RBAC endpoint | User permission code list returned. |
| JWT Generated | Security service | Effective permissions included in claims. |

Business Event Confidence:

High for role CRUD, role permission replacement, user role assignment/deactivation, and effective permission retrieval.

Medium for override administration because entities exist but controller endpoints were not confirmed.

### AI Service Boundary

The AI should:

- Use RBAC services/endpoints for access diagnosis.
- Treat effective permissions as final access evidence.
- Avoid telling users to type arbitrary permission codes manually.
- Avoid claiming override management is available unless endpoint support is confirmed.
- Warn before replacing role permissions because it overwrites previous grants.

### Sample Record

Role Example:

| Field | Value |
|---|---|
| Name | `Accountant` |
| Active | `true` |
| System Role | `false` |

User Role Example:

| Field | Value |
|---|---|
| User | `Jane Doe` |
| Role | `Accountant` |
| Data Scope | `OWN` |
| Active | `true` |

Permission Example:

| Field | Value |
|---|---|
| Code | `accounting.profit_loss.view` |
| Label | `View Profit/Loss` |
| Accounting Sensitive | `false` |

---

## 20. Future Improvements

Future Feature:

Permission override management endpoints and UI.

Future Feature:

Role templates by job function.

Future Feature:

System role delete/update protection.

Future Feature:

Access audit trail for permission and role changes.

Future Feature:

Permission impact preview before replacing role permissions.

Future Feature:

AI access diagnosis assistant that explains missing permissions and recommended role changes.
