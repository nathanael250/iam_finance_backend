# Borrower Groups

Source status: Implemented in the Spring Boot backend.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/borrower_groups/entity/BorrowerGroup.java`
- `src/main/java/org/example/iam_charity_backend/borrower_groups/entity/BorrowerGroupMember.java`
- `src/main/java/org/example/iam_charity_backend/borrower_groups/controller/BorrowerGroupController.java`
- `src/main/java/org/example/iam_charity_backend/borrower_groups/service/BorrowerGroupServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/borrower_groups/mapper/BorrowerGroupMapper.java`
- `src/main/java/org/example/iam_charity_backend/borrower_groups/repository/BorrowerGroupRepository.java`
- `src/main/java/org/example/iam_charity_backend/borrower_groups/repository/BorrowerGroupMemberRepository.java`
- `api-doc.md`
- `permissions-matrix.md`
- `permissions_rbac.sql`

## 1. Overview

The Borrower Groups module manages groups of borrowers, such as community groups, solidarity groups, trade groups, or field collection groups. A borrower group belongs to a branch and can contain many borrowers through borrower group membership records.

Business objective:

The module helps IAM Finance organize borrowers into groups for operational tracking, field coordination, group-based lending workflows, and reporting.

Why it exists:

Some lending operations manage borrowers collectively. A group can have its own code, name, meeting day, contact phone, address, formation date, status, and member list. Membership records define which borrowers belong to the group and their role in the group.

How it fits into the finance system:

Borrower groups sit between borrower registration and loan operations. They do not create loans or accounting entries directly, but they provide borrower organization for future workflows, reporting, and branch-level monitoring.

## 2. Business Concepts

Borrower group:

A named collection of borrowers. In the backend, this is the `BorrowerGroup` entity mapped to the `borrower_groups` table.

Group code:

A unique business identifier stored in `group_code`. It is required and must be unique.

Group name:

The human-readable group name stored in `group_name`. It is required.

Meeting day:

Optional text describing when the group meets. The backend stores it as a string and does not validate it against a fixed day-of-week enum.

Formation date:

Optional date showing when the group was formed.

Group member:

A membership row linking one borrower to one borrower group. In the backend, this is the `BorrowerGroupMember` entity mapped to the `borrower_group_members` table.

Member role:

The borrower's role in the group. Implemented values are `CHAIRPERSON`, `SECRETARY`, `TREASURER`, and `MEMBER`.

Member status:

The borrower's membership status. Implemented values are `ACTIVE` and `LEFT`.

Group status:

The group state. Implemented values are `ACTIVE` and `INACTIVE`.

## 3. Database Mapping

Primary tables:

- `borrower_groups`
- `borrower_group_members`

Primary keys:

- `borrower_groups.id`
- `borrower_group_members.id`

Important relationships:

| Relationship | Column | Target Table | Required | Backend Mapping |
|---|---|---|---|---|
| Group belongs to branch | `borrower_groups.branch_id` | `branches.id` | Yes | `@ManyToOne(optional = false)` |
| Group created by user | `borrower_groups.created_by` | `users.id` | No | `@ManyToOne` |
| Member belongs to group | `borrower_group_members.borrower_group_id` | `borrower_groups.id` | Yes | `@ManyToOne(optional = false)` |
| Member references borrower | `borrower_group_members.borrower_id` | `borrowers.id` | Yes | `@ManyToOne(optional = false)` |

Unique constraints:

| Constraint | Columns |
|---|---|
| `uk_borrower_groups_group_code` | `borrower_groups.group_code` |
| `uk_borrower_group_members_group_borrower` | `borrower_group_members.borrower_group_id`, `borrower_group_members.borrower_id` |

Repository methods:

- `BorrowerGroupRepository.findByGroupCode(String groupCode)`
- `BorrowerGroupRepository.existsByGroupCode(String groupCode)`
- `BorrowerGroupRepository.existsByGroupCodeAndIdNot(String groupCode, Long id)`
- `BorrowerGroupMemberRepository.existsByBorrowerGroupIdAndBorrowerId(Long borrowerGroupId, Long borrowerId)`

SQL relationship understanding:

These examples are for AI reasoning and developer understanding. They describe where group-related data comes from; they are not a recommendation that the assistant should execute SQL directly.

Group with branch:

```sql
SELECT bg.id,
       bg.group_code,
       bg.group_name,
       bg.status,
       b.name AS branch_name
FROM borrower_groups bg
JOIN branches b ON b.id = bg.branch_id
WHERE bg.id = :groupId;
```

Group members:

```sql
SELECT bg.id AS group_id,
       bg.group_name,
       bgm.id AS member_id,
       bgm.role,
       bgm.status,
       br.id AS borrower_id,
       br.client_number,
       br.first_name,
       br.last_name
FROM borrower_group_members bgm
JOIN borrower_groups bg ON bg.id = bgm.borrower_group_id
JOIN borrowers br ON br.id = bgm.borrower_id
WHERE bg.id = :groupId;
```

Borrower's group memberships:

```sql
SELECT br.id AS borrower_id,
       br.client_number,
       bg.id AS group_id,
       bg.group_code,
       bg.group_name,
       bgm.role,
       bgm.status
FROM borrowers br
JOIN borrower_group_members bgm ON bgm.borrower_id = br.id
JOIN borrower_groups bg ON bg.id = bgm.borrower_group_id
WHERE br.id = :borrowerId;
```

## 4. Entity Fields

Borrower group fields:

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | `Long` | System | No | Auto increment | Group primary key | Generated by database | `1` |
| `branch` | `branch_id` | `Branch` | Yes | No | None | Branch that owns group | Missing branch throws `Branch is required`; unknown branch throws `Branch not found` | `2` |
| `groupCode` | `group_code` | `String(50)` | Yes | No | None | Unique group code | Required on create; cannot be blank on update; must be unique | `GRP-0001` |
| `groupName` | `group_name` | `String(200)` | Yes | No | None | Group name | Required on create; cannot be blank on update | `Kimironko Traders` |
| `meetingDay` | `meeting_day` | `String(20)` | No | Yes | `null` | Regular meeting day text | No enum validation implemented | `Monday` |
| `phone` | `phone` | `String(30)` | No | Yes | `null` | Group contact phone | No explicit backend validation | `+250788555555` |
| `address` | `address` | `TEXT` | No | Yes | `null` | Group address | No explicit backend validation | `Kimironko` |
| `formationDate` | `formation_date` | `LocalDate` | No | Yes | `null` | Date group formed | Expected format `yyyy-MM-dd` | `2026-06-22` |
| `status` | `status` | Enum/string(20) | Yes | No | `ACTIVE` | Group status | Supported values: `ACTIVE`, `INACTIVE` | `ACTIVE` |
| `createdBy` | `created_by` | `User` | No | Yes | `null` | User who created group | If provided, user must exist | `1` |
| `createdAt` | `created_at` | `LocalDateTime` | System | No | Current timestamp | Creation timestamp | Set by `@PrePersist` | `2026-06-22T21:01:54` |

Borrower group member fields:

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
|---|---|---:|---|---|---|---|---|---|
| `id` | `id` | `Long` | System | No | Auto increment | Membership primary key | Generated by database | `1` |
| `borrowerGroup` | `borrower_group_id` | `BorrowerGroup` | Yes | No | None | Group receiving the member | Group path ID must exist | `1` |
| `borrower` | `borrower_id` | `Borrower` | Yes | No | None | Borrower being added | `borrowerId` is required and must exist | `7` |
| `role` | `role` | Enum/string(20) | Yes | No | `MEMBER` | Role within group | Supported values: `CHAIRPERSON`, `SECRETARY`, `TREASURER`, `MEMBER` | `MEMBER` |
| `joinedAt` | `joined_at` | `LocalDate` | No | Yes | `null` | Membership start date | Expected format `yyyy-MM-dd` | `2026-06-22` |
| `status` | `status` | Enum/string(20) | Yes | No | `ACTIVE` | Membership status | Supported values: `ACTIVE`, `LEFT` | `ACTIVE` |
| `createdAt` | `created_at` | `LocalDateTime` | System | No | Current timestamp | Creation timestamp | Set by `@PrePersist` | `2026-06-22T21:10:00` |

Sample group record:

```json
{
  "id": 1,
  "branchId": 2,
  "branchName": "Kigali Main Branch",
  "groupCode": "GRP-0001",
  "groupName": "Kimironko Traders",
  "meetingDay": "Monday",
  "phone": "+250788555555",
  "address": "Kimironko",
  "formationDate": "2026-06-22",
  "status": "ACTIVE",
  "createdById": 1,
  "createdByName": "Jane Admin",
  "createdAt": "2026-06-22T21:01:54"
}
```

Sample member record:

```json
{
  "id": 1,
  "borrowerGroupId": 1,
  "borrowerGroupName": "Kimironko Traders",
  "borrowerId": 7,
  "borrowerName": "MUGENGA Solange",
  "role": "MEMBER",
  "joinedAt": "2026-06-22",
  "status": "ACTIVE",
  "createdAt": "2026-06-22T21:10:00"
}
```

Synthetic dataset seed example:

| Field | Value |
|---|---|
| Group code | `GRP-0001` |
| Group name | `Kimironko Traders` |
| Branch | `Kigali Main Branch` |
| Meeting day | `Monday` |
| Group phone | `+250788555555` |
| Group status | `ACTIVE` |
| Member borrower | `BRW-100005 - MUGENGA Solange` |
| Member role | `MEMBER` |
| Member status | `ACTIVE` |

## 5. Business Workflow

Create group workflow:

```mermaid
flowchart TD
    A[Start group creation] --> B[Submit POST /api/borrower-groups]
    B --> C{Request valid?}
    C -- No --> D[Return BadRequestException]
    C -- Yes --> E{Group code unique?}
    E -- No --> F[Return group code already exists]
    E -- Yes --> G[Resolve branch and optional creator]
    G --> H[Save borrower group]
    H --> I[Return group response]
```

Add member workflow:

```mermaid
flowchart TD
    A[Start add member] --> B[Submit POST /api/borrower-groups/{id}/members]
    B --> C{Borrower ID provided?}
    C -- No --> D[Return Borrower is required]
    C -- Yes --> E[Load group and borrower]
    E --> F{Already in this group?}
    F -- Yes --> G[Return Borrower already belongs to this group]
    F -- No --> H[Create membership]
    H --> I[Apply default role/status if omitted]
    I --> J[Return member response]
```

Update group workflow:

```mermaid
flowchart TD
    A[Load group by ID] --> B{Group exists?}
    B -- No --> C[Borrower group not found]
    B -- Yes --> D[Validate changed code/name]
    D --> E[Apply only non-null fields]
    E --> F[Save group]
    F --> G[Return group response]
```

Membership status state model:

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: Default when member is added
    ACTIVE --> LEFT: Status changed through update payload
    LEFT --> ACTIVE: Status changed through update payload
```

Group status state model:

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: Default when group is created
    ACTIVE --> INACTIVE: Status changed through create/update payload
    INACTIVE --> ACTIVE: Status changed through update payload
```

Implemented transition rule:

The service does not restrict status transitions. Supported status values can be supplied on create or update.

Not implemented:

- No dedicated group approval workflow.
- No maximum group size rule.
- No minimum group size rule.
- No rule requiring chairperson, secretary, or treasurer.
- No rule preventing inactive borrowers from being added.
- No branch consistency rule requiring member borrower branch to match group branch.

Business scenarios:

Scenario 1: Create a borrower group.

Steps:

1. User opens borrower group setup.
2. User enters branch, group code, and group name.
3. User optionally enters meeting day, phone, address, formation date, status, and creator.
4. Backend validates group code and group name.
5. Backend checks that the group code is unique.
6. Backend saves the group.

Expected result:

The group is created and can receive members.

Scenario 2: Add borrower to group.

Steps:

1. User opens a borrower group.
2. User selects a borrower.
3. User optionally selects role, joined date, and status.
4. Backend verifies borrower and group exist.
5. Backend verifies the borrower is not already in the same group.
6. Backend saves membership.

Expected result:

The borrower appears in the group member list.

Scenario 3: Mark borrower as left.

Steps:

1. User opens borrower group members.
2. User selects a membership.
3. User updates status to `LEFT`.
4. Backend saves member status.

Expected result:

The membership remains in history but is marked as left.

Scenario 4: Try to add the same borrower twice to one group.

Steps:

1. User submits add member request for a borrower already in the group.
2. Backend checks `existsByBorrowerGroupIdAndBorrowerId`.
3. Backend rejects the request.

Expected result:

The API returns `Borrower already belongs to this group`.

Scenario 5: Delete a group with members.

Steps:

1. User calls `DELETE /api/borrower-groups/{id}`.
2. Backend calls repository delete.
3. Database checks child member rows.

Expected result:

If member rows exist, the database may block deletion. The service does not perform custom member cleanup before deleting a group.

## 6. Business Rules

- A borrower group must have an existing branch.
- A borrower group must have a nonblank group code.
- A borrower group must have a nonblank group name.
- Group code must be unique.
- If group status is omitted, it defaults to `ACTIVE`.
- A borrower group may have zero or more members.
- A member must reference an existing borrower.
- A borrower cannot be added twice to the same group.
- If member role is omitted, it defaults to `MEMBER`.
- If member status is omitted, it defaults to `ACTIVE`.
- Member update can change role, joined date, and status.
- Group update applies only non-null fields.
- Member update applies only non-null fields.
- Direct delete is implemented for groups and members; custom dependency cleanup is not implemented.

Decision rules:

Implemented:

| IF | THEN |
|---|---|
| group request is null | Reject with `Borrower group request is required` |
| `groupCode` is blank on create | Reject with `Borrower group code is required` |
| `groupName` is blank on create | Reject with `Borrower group name is required` |
| supplied `groupCode` already exists on create | Reject with `Borrower group code already exists` |
| `branchId` is missing | Reject with `Branch is required` |
| `branchId` does not exist | Reject with `Branch not found` |
| `createdById` is supplied but user does not exist | Reject with `User not found` |
| update includes blank `groupCode` | Reject with `Borrower group code cannot be empty` |
| update changes `groupCode` to another group's code | Reject with `Borrower group code already exists` |
| update includes blank `groupName` | Reject with `Borrower group name cannot be empty` |
| add member request is null | Reject with `Borrower group member request is required` |
| `borrowerId` is missing when adding member | Reject with `Borrower is required` |
| `borrowerId` does not exist | Reject with `Borrower not found` |
| borrower already belongs to the selected group | Reject with `Borrower already belongs to this group` |
| member ID does not exist | Reject with `Borrower group member not found` |
| group ID does not exist | Reject with `Borrower group not found` |

Not implemented in this module:

| Proposed Rule | Current Status |
|---|---|
| IF group is inactive, prevent adding members | Not implemented |
| IF borrower is inactive or suspended, prevent membership | Not implemented |
| IF borrower belongs to another group, prevent membership in this group | Not implemented; uniqueness is per group only |
| IF group has no chairperson, block activation | Not implemented |
| IF group member leaves, prevent loan application | Not implemented in this module |
| IF group branch differs from borrower branch, reject membership | Not implemented |

## 7. Validation Rules

Backend validations implemented in `BorrowerGroupServiceImpl`:

| Operation | Rule | Error Message |
|---|---|---|
| Create group | Request body must not be null | `Borrower group request is required` |
| Create group | Group code must not be blank | `Borrower group code is required` |
| Create group | Group name must not be blank | `Borrower group name is required` |
| Create group | Group code must be unique | `Borrower group code already exists` |
| Create/update group | Branch ID must resolve when provided or required | `Branch is required`, `Branch not found` |
| Create/update group | Creator user must exist when provided | `User not found` |
| Update group | Request body must not be null | `Borrower group request is required` |
| Update group | Group code cannot be blank | `Borrower group code cannot be empty` |
| Update group | Group code must remain unique | `Borrower group code already exists` |
| Update group | Group name cannot be blank | `Borrower group name cannot be empty` |
| Add member | Request body must not be null | `Borrower group member request is required` |
| Add member | Borrower ID is required | `Borrower is required` |
| Add member | Borrower must exist | `Borrower not found` |
| Add member | Group must exist | `Borrower group not found` |
| Add member | Borrower cannot already belong to same group | `Borrower already belongs to this group` |
| Update member | Request body must not be null | `Borrower group member request is required` |
| Update/delete member | Member must exist | `Borrower group member not found` |

Database constraints:

- `borrower_groups.branch_id` is non-null.
- `borrower_groups.group_code` is non-null and unique.
- `borrower_groups.group_name` is non-null.
- `borrower_groups.status` is non-null.
- `borrower_group_members.borrower_group_id` is non-null.
- `borrower_group_members.borrower_id` is non-null.
- `borrower_group_members.role` is non-null.
- `borrower_group_members.status` is non-null.
- `(borrower_group_id, borrower_id)` is unique.

Frontend validations:

Status: Partially documented outside this backend. The frontend should mirror backend required fields and duplicate protection, but backend service validation is the source of truth.

## 8. Permissions

Backend endpoint annotations were not found in `BorrowerGroupController`, so enforcement may be global, interceptor-based, frontend-based, or pending depending on the current security implementation.

Borrower group permissions from `permissions-matrix.md`:

| Permission | Description |
|---|---|
| `borrowers.groups.view` | View borrower groups |
| `borrowers.groups.create` | Create borrower groups |
| `borrowers.groups.update` | Edit borrower groups |
| `borrowers.groups.delete` | Delete borrower groups |

Borrower group member permissions from `permissions-matrix.md`:

| Permission | Description |
|---|---|
| `borrowers.group_members.view` | View group members |
| `borrowers.group_members.create` | Add borrower to group |
| `borrowers.group_members.update` | Edit membership |
| `borrowers.group_members.delete` | Remove borrower from group |

Permissions seeded by `permissions_rbac.sql`:

The RBAC seed defines features `borrowers.groups` and `borrowers.group_members` and includes CRUD-style permissions for features listed in the seed.

Role mapping:

Status: Not fully documented in backend source for this module. Roles receive permissions through RBAC tables: `permission_modules`, `permission_features`, `permission_actions`, `permissions`, `role_permissions`, `user_roles`, and `user_permission_overrides`.

## 9. Accounting Impact

Status: No direct accounting journal entry is implemented for borrower group creation, update, membership changes, or deletion.

Borrower groups are operational master data. They do not debit or credit accounts by themselves. Accounting impact begins through loan, repayment, expense, asset, or journal modules.

AI guidance:

Do not tell users that creating a borrower group posts accounting entries. It does not.

## 10. API Documentation

Base URL:

`http://localhost:8080`

Security:

All borrower group endpoints require `Authorization: Bearer <token>` according to `api-doc.md`.

Response wrapper:

```json
{
  "success": true,
  "message": "Message here",
  "data": {}
}
```

### Create Borrower Group

```http
POST /api/borrower-groups
Authorization: Bearer <token>
Content-Type: application/json
```

Request body:

```json
{
  "branchId": 1,
  "groupCode": "GRP-0001",
  "groupName": "Kimironko Traders",
  "meetingDay": "Monday",
  "phone": "+250788555555",
  "address": "Kimironko",
  "formationDate": "2026-06-22",
  "status": "ACTIVE",
  "createdById": 1
}
```

Response message:

`Borrower group created successfully`

### Get Borrower Groups

```http
GET /api/borrower-groups?page=0&size=10
Authorization: Bearer <token>
```

Returns a paginated `PageResponse<BorrowerGroupResponse>`.

### Get Borrower Group By ID

```http
GET /api/borrower-groups/{id}
Authorization: Bearer <token>
```

Errors:

- `Borrower group not found`

### Update Borrower Group

```http
PUT /api/borrower-groups/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Only non-null fields are applied.

### Delete Borrower Group

```http
DELETE /api/borrower-groups/{id}
Authorization: Bearer <token>
```

Response message:

`Borrower group deleted successfully`

Important delete note:

The service does not delete member rows before deleting a group. If database foreign keys exist and members reference the group, deletion may fail with a constraint error.

### Add Borrower To Group

```http
POST /api/borrower-groups/{id}/members
Authorization: Bearer <token>
Content-Type: application/json
```

Request body:

```json
{
  "borrowerId": 1,
  "role": "MEMBER",
  "joinedAt": "2026-06-22",
  "status": "ACTIVE"
}
```

Response message:

`Borrower added to group successfully`

### Get Borrower Group Members

```http
GET /api/borrower-groups/members?page=0&size=10
Authorization: Bearer <token>
```

Returns all membership records with pagination. This endpoint is not filtered by group ID in the current controller.

### Get Borrower Group Member By ID

```http
GET /api/borrower-groups/members/{id}
Authorization: Bearer <token>
```

### Update Borrower Group Member

```http
PUT /api/borrower-groups/members/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request body:

```json
{
  "role": "TREASURER",
  "joinedAt": "2026-06-22",
  "status": "ACTIVE"
}
```

Only non-null fields are applied.

### Delete Borrower Group Member

```http
DELETE /api/borrower-groups/members/{id}
Authorization: Bearer <token>
```

Response message:

`Borrower group member deleted successfully`

## 11. AI Tool Mapping

Suggested AI tools for a future assistant:

| Tool | Purpose | Inputs | Outputs |
|---|---|---|---|
| `searchBorrowerGroups()` | List groups with pagination | `page`, `size` | Paginated group list |
| `getBorrowerGroup()` | Retrieve one group | `groupId` | Group details |
| `createBorrowerGroup()` | Create group | Group fields | Created group |
| `updateBorrowerGroup()` | Update group | `groupId`, changed fields | Updated group |
| `deleteBorrowerGroup()` | Delete group | `groupId` | Success or constraint error |
| `addBorrowerToGroup()` | Add borrower membership | `groupId`, `borrowerId`, optional role/status/join date | Created member |
| `searchBorrowerGroupMembers()` | List group membership records | `page`, `size` | Paginated members |
| `getBorrowerGroupMember()` | Retrieve one membership | `memberId` | Member details |
| `updateBorrowerGroupMember()` | Change role, join date, or status | `memberId`, changed fields | Updated member |
| `deleteBorrowerGroupMember()` | Remove membership row | `memberId` | Success or constraint error |

AI tool call policy:

| User Intent | Tool To Use | Use When | Example User Request | Expected AI Action |
|---|---|---|---|---|
| List groups | `searchBorrowerGroups()` | User asks for groups without a specific group ID | `Show borrower groups` | Call paginated group list |
| Open group | `getBorrowerGroup()` | User gives group ID or selected group | `Open group 1` | Call `GET /api/borrower-groups/1` |
| Create group | `createBorrowerGroup()` | User provides required group fields | `Create Kimironko Traders group` | Validate branch, group code, group name, then create |
| Add member | `addBorrowerToGroup()` | User identifies group and borrower | `Add Jean to Kimironko Traders` | Resolve group and borrower, then add membership |
| Change member role | `updateBorrowerGroupMember()` | User references existing membership | `Make Jean the treasurer` | Find member, update role |
| Mark member left | `updateBorrowerGroupMember()` | User says borrower left group | `Mark Jean as left` | Update membership status to `LEFT` |
| Remove member row | `deleteBorrowerGroupMember()` | User explicitly wants membership deleted | `Remove this group member` | Confirm member, then delete |
| Delete group | `deleteBorrowerGroup()` | User explicitly wants group deleted | `Delete group 1` | Warn if members may block deletion, then delete if confirmed |
| Explain group error | No write tool first | User provides API error | `Why borrower already belongs to this group?` | Explain duplicate membership rule |

Tool safety rules:

- Do not add a member unless both group and borrower are identified.
- Do not assume group membership creates a loan.
- Do not assume inactive groups block membership; that rule is not implemented.
- Do not delete a group without warning that member rows may block deletion.
- If several groups share similar names, ask the user to choose by group code or branch.

## 12. Navigation

Frontend routes from `permissions-matrix.md`:

| Route | Purpose |
|---|---|
| `/dashboard/borrower-groups` | Borrower group setup/list |
| `/dashboard/borrower-group-members` | Borrower group member setup/list |

Related frontend routes:

| Route | Purpose |
|---|---|
| `/dashboard/borrowers` | Borrower list |
| `/dashboard/borrowers/register` | Borrower registration |
| `/dashboard/loans/application` | Create loan application for borrower |
| `/dashboard/loans` | Loan list |

Navigation context:

| If User Says | Navigate To | Required Context |
|---|---|---|
| `Open borrower groups` | `/dashboard/borrower-groups` | None |
| `Show groups` | `/dashboard/borrower-groups` | None |
| `Open group members` | `/dashboard/borrower-group-members` | None |
| `Add borrower to group` | `/dashboard/borrower-group-members` | Borrower and group should be selected or resolved |
| `Open borrower` | `/dashboard/borrowers` or borrower details route if available | Borrower ID |
| `Create loan for group member` | `/dashboard/loans/application` | Borrower ID |

Navigator AI behavior:

If the user asks to add a borrower to a group but provides only names, the AI should resolve both the borrower and group first. If multiple matches exist, ask for clarification before writing.

## 13. Example User Questions

1. How do I create a borrower group?
2. What fields are required for a borrower group?
3. Why is group code required?
4. Why is group name required?
5. Why does group code already exist?
6. Can a borrower group belong to a branch?
7. Can a group have no members?
8. How do I add a borrower to a group?
9. What fields are required when adding a borrower to a group?
10. Can the same borrower be added twice to one group?
11. Can the same borrower belong to multiple groups?
12. What roles can a group member have?
13. What does `CHAIRPERSON` mean?
14. What does `SECRETARY` mean?
15. What does `TREASURER` mean?
16. What does `MEMBER` mean?
17. What statuses can a borrower group have?
18. What statuses can a group member have?
19. How do I mark a member as left?
20. How do I change a member role?
21. How do I delete a group member?
22. Can I delete a borrower group?
23. Why does deleting a group fail?
24. Does creating a group create accounting entries?
25. Does adding a member create a loan?
26. Does inactive group status prevent adding members?
27. Can inactive borrowers be added to groups?
28. Can members from another branch be added to a group?
29. How do I list borrower groups?
30. How do I list group members?
31. Is there an endpoint to list members of one group only?
32. How do I retrieve group 1?
33. How do I retrieve member 1?
34. How do I update group phone?
35. How do I update meeting day?
36. What is the default group status?
37. What is the default member role?
38. What is the default member status?
39. What is the group formation date?
40. What is the member joined date?
41. Which permission controls group creation?
42. Which permission controls adding group members?
43. Which frontend page shows borrower groups?
44. Which frontend page shows group members?
45. Why does the API say borrower group not found?
46. Why does the API say borrower not found?
47. Why does the API say user not found?
48. How should an AI summarize a borrower group?
49. How should an AI explain duplicate group membership?
50. What related modules depend on borrower groups?

## 14. AI Reasoning Guide

When a user asks to show borrower group details:

1. Identify the group by ID or group code/name if search exists.
2. Call `GET /api/borrower-groups/{id}` when ID is known.
3. If the user wants members, call the member list endpoint and filter/match by group context if no group-specific endpoint exists.
4. Return group identity, branch, status, meeting day, phone, address, and formation date.

When a user asks to add a borrower to a group:

1. Resolve borrower.
2. Resolve group.
3. Check whether user provided role/status/join date.
4. Call `POST /api/borrower-groups/{id}/members`.
5. If duplicate error occurs, explain that a borrower can appear only once in the same group.

When a user asks why group creation failed:

1. Read backend error message.
2. Map it to validation rules.
3. Check required fields: `branchId`, `groupCode`, `groupName`.
4. Check duplicate group code.
5. Check creator user when `createdById` is supplied.

When a user asks whether groups affect accounting:

1. State that borrower groups are master/operational data.
2. Explain no journal entry is implemented for group or membership CRUD.
3. Point to loan and repayment modules for accounting effects.

AI response examples:

User:

```text
Show Kimironko Traders.
```

AI reasoning:

1. Search or list borrower groups.
2. Match `Kimironko Traders`.
3. Retrieve group details.
4. Optionally retrieve members if user asks for the member list.

AI response style:

```text
Kimironko Traders is an ACTIVE borrower group in Kigali Main Branch.
Group code: GRP-0001
Meeting day: Monday
Phone: +250788555555
Formation date: 2026-06-22
```

User:

```text
Add Jean to Kimironko Traders as treasurer.
```

AI reasoning:

1. Resolve borrower named Jean.
2. Resolve group named Kimironko Traders.
3. If multiple matches exist, ask for clarification.
4. Call `addBorrowerToGroup()` with role `TREASURER`.

AI response style:

```text
Jean Ndayisaba has been added to Kimironko Traders as TREASURER.
```

User:

```text
Why can't I add this borrower to the group?
```

AI response style:

```text
The backend rejected the request because this borrower already belongs to the selected group. A borrower can only have one membership row per borrower group.
```

## 15. Related Modules

| Module | Relationship |
|---|---|
| Borrowers | Group members reference borrower records |
| Branches | Every borrower group belongs to a branch |
| Users | Group can reference creating user |
| Loan Applications | Borrower groups may help select borrowers for loans, but group lending workflow is not implemented here |
| Loan Monitoring | Groups may be useful for future operational reports |
| Collection Sheets | Groups may be useful for future field collection workflows |
| Reports | Group and membership data can support borrower segmentation |
| Permissions/RBAC | Group and member actions have permission codes |

## 16. Keywords

borrower group, borrower groups, group, groups, client group, customer group, member group, lending group, solidarity group, community group, trade group, group code, group name, meeting day, group meeting, group phone, group address, formation date, group status, active group, inactive group, group member, borrower group member, membership, add member, remove member, member role, chairperson, secretary, treasurer, member, joined date, active member, left member, borrower belongs to group.

Synonyms and user vocabulary:

| System Term | Common User Terms |
|---|---|
| Borrower group | client group, customer group, member group, lending group, solidarity group, community group |
| Group code | group number, group ID, group reference, group code |
| Group name | group title, group label, group |
| Group member | member, borrower in group, group borrower, participant |
| Role | position, responsibility, title in group |
| Chairperson | leader, group leader, chair, chairman, chairwoman |
| Secretary | records person, group secretary |
| Treasurer | cash keeper, finance person, group treasurer |
| Joined at | joined date, membership date, date joined |
| Left | exited, removed, no longer member, inactive membership |

## 17. FAQs

Q: Is `branchId` required when creating a group?

A: Yes. The service must resolve an existing branch.

Q: Is `groupCode` required?

A: Yes. It is required and unique.

Q: Can two groups have the same group code?

A: No. The backend checks duplicate group code and the table has a unique constraint.

Q: Is group name required?

A: Yes. `groupName` is required on create and cannot be blank on update.

Q: What is the default group status?

A: `ACTIVE`.

Q: What is the default member role?

A: `MEMBER`.

Q: What is the default member status?

A: `ACTIVE`.

Q: Can one borrower be added twice to the same group?

A: No. The service and database prevent duplicate membership for the same borrower in the same group.

Q: Can one borrower be added to multiple different groups?

A: The current backend only prevents duplicate membership inside the same group. It does not block membership in multiple groups.

Q: Does adding a borrower to a group create a loan?

A: No. Membership does not create a loan.

Q: Does group creation affect accounting?

A: No. Group CRUD has no direct journal posting.

Q: Is there a group-specific member list endpoint?

A: Not in the current controller. `GET /api/borrower-groups/members` returns all members with pagination.

## 18. Common Errors

Error scenarios for AI training:

| Scenario | Error | Cause | Resolution |
|---|---|---|---|
| User creates group without code | `Borrower group code is required` | `groupCode` is missing or blank | Provide a nonblank group code |
| User creates group without name | `Borrower group name is required` | `groupName` is missing or blank | Provide a nonblank group name |
| User creates duplicate group code | `Borrower group code already exists` | Another group uses the code | Use a different group code |
| User updates group code to blank | `Borrower group code cannot be empty` | Update payload includes blank `groupCode` | Omit field or send a valid code |
| User updates group name to blank | `Borrower group name cannot be empty` | Update payload includes blank `groupName` | Omit field or send a valid name |
| User adds member without borrower | `Borrower is required` | Missing `borrowerId` | Provide borrower ID |
| User adds nonexistent borrower | `Borrower not found` | Submitted borrower does not exist | Select an existing borrower |
| User adds duplicate member | `Borrower already belongs to this group` | Membership already exists for group and borrower | Do not create another row; update existing membership if needed |
| User opens nonexistent group | `Borrower group not found` | Group ID does not exist | Use existing group ID |
| User opens nonexistent member | `Borrower group member not found` | Member ID does not exist | Use existing member ID |

`Borrower group request is required`

Cause: The JSON body is missing or null.

Fix: Send a valid JSON body.

`Borrower group code is required`

Cause: `groupCode` is missing or blank on create.

Fix: Provide a nonblank group code.

`Borrower group name is required`

Cause: `groupName` is missing or blank on create.

Fix: Provide a nonblank group name.

`Borrower group code already exists`

Cause: Another group already uses the submitted group code.

Fix: Use a different group code.

`Borrower already belongs to this group`

Cause: A membership already exists for the selected borrower and group.

Fix: Update the existing membership instead of adding a duplicate.

`Borrower group member request is required`

Cause: Add/update member request body is missing or null.

Fix: Send a valid member request body.

`Borrower is required`

Cause: Add member request does not include `borrowerId`.

Fix: Provide an existing borrower ID.

## 19. Developer Notes

- `BorrowerGroupController` uses base path `/api/borrower-groups`.
- Group member endpoints are nested under the same controller.
- `GET /api/borrower-groups/members` must appear before `GET /api/borrower-groups/{id}` in the controller to avoid path ambiguity; the current controller has this order because Spring mapping differentiates static and variable paths.
- `BorrowerGroup` has `createdAt` but no `updatedAt` field.
- `BorrowerGroupMember` has `createdAt` but no `updatedAt` field.
- Group and member DTOs do not use Bean Validation annotations.
- Validation is manual in `BorrowerGroupServiceImpl`.
- Group delete does not delete members first.
- Member delete removes the membership row rather than changing status to `LEFT`.
- Member status update can preserve membership history by setting `LEFT`.
- Mapper builds `borrowerName` as `firstName + " " + lastName`.
- There is no endpoint to list members for a specific group ID.
- There is no endpoint to list groups for a specific borrower ID.

## 20. Future Improvements

Future Feature: Add endpoint to list members by group ID.

Future Feature: Add endpoint to list groups by borrower ID.

Future Feature: Add service-level delete rules for groups with members.

Future Feature: Add branch consistency validation between group branch and borrower branch if business policy requires it.

Future Feature: Add group leadership rules, such as one chairperson, one secretary, and one treasurer per group.

Future Feature: Add maximum and minimum group size rules.

Future Feature: Add group approval or activation workflow.

Future Feature: Add audit history for membership role/status changes.

Future Feature: Add Bean Validation annotations to group and member DTOs.

Future Feature: Add search filters by group code, group name, branch, status, meeting day, borrower, and role.
