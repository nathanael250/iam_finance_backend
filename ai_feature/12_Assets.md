# Assets

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Assets |
| Version | 1.1 |
| Status | Approved with AI-readiness improvements |
| Source Status | Implemented in the Spring Boot backend |
| AI Ready | Yes |
| Dataset Ready | Yes |
| RAG Ready | Yes |
| Business Owner | Finance Team |
| Technical Owner | Backend Engineering Team |
| Last Updated | 2026-08-04 |

AI Confidence:

High.

Reason:

The Asset Management module is implemented through Spring Boot asset controllers, `AssetManagementServiceImpl`, asset/category/lookup entities, depreciation schedule entities, disposal entities, reports, attachment handling, verification, transfer, maintenance, and accounting posting through `AccountingPostingService`. The implementation supports capitalized and non-capitalized assets, acquisition accounting, depreciation schedule generation, disposal preview, disposal posting, reports, attachments, lookups, and category setup. Automatic depreciation posting, revaluation, impairment, barcode tracking, payment reversal, and enforced multi-step disposal approval are not implemented in the active controller/service surface.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/assets/controller/AssetController.java`
- `src/main/java/org/example/iam_charity_backend/assets/controller/AssetCategoryController.java`
- `src/main/java/org/example/iam_charity_backend/assets/controller/AssetLookupController.java`
- `src/main/java/org/example/iam_charity_backend/assets/controller/AssetTypeController.java`
- `src/main/java/org/example/iam_charity_backend/assets/controller/AssetSubtypeController.java`
- `src/main/java/org/example/iam_charity_backend/assets/service/AssetManagementServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/assets/service/AssetLookupSeeder.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/Asset.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/AssetCategory.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/AssetDepreciationSchedule.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/AssetDepreciationHistory.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/AssetDisposal.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/AssetVerification.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/AssetTransfer.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/AssetMaintenance.java`
- `src/main/java/org/example/iam_charity_backend/assets/entity/AssetAttachment.java`
- `src/main/java/org/example/iam_charity_backend/accounting/service/AccountingPostingService.java`
- `permissions-matrix.md`
- `api-doc.md`

## 1. Overview

The Assets module registers, classifies, tracks, depreciates, transfers, verifies, maintains, disposes, and reports on organizational fixed assets.

Business objective:

- Maintain a fixed asset register.
- Separate capitalized assets from tracking-only assets.
- Configure asset categories and accounting accounts.
- Generate acquisition accounting for capitalized assets.
- Generate pending depreciation schedules for depreciable assets.
- Track posted depreciation through depreciation history.
- Preview disposal gain or loss before committing.
- Post disposal accounting when an asset is disposed.
- Track asset verification, movement, maintenance, and attachments.

Why it exists:

Assets are a major part of financial position. The finance system must track asset cost, location, custodian, status, depreciation, net book value, and disposal history so Balance Sheet, Profit & Loss, asset register, and audit reports remain consistent.

How it fits into the finance system:

```mermaid
flowchart TD
    A[Asset Category] --> B[Asset]
    C[Branch] --> B
    D[Vendor] --> B
    E[Acquisition] --> F[Acquisition Journal]
    B --> G[Depreciation Schedule]
    G --> H[Depreciation History]
    B --> I[Verification]
    B --> J[Transfer]
    B --> K[Maintenance]
    B --> L[Attachments]
    B --> M[Disposal]
    M --> N[Disposal Journal]
    B --> O[Asset Reports]
```

## 2. Business Concepts

Asset:

A physical or financial resource owned or managed by the organization. In this system, an asset has a generated asset number, name, category, branch, acquisition type, acquisition date, acquisition value, status, optional condition, optional vendor, and tracking fields such as department, location, custodian, serial number, and asset tag.

Capitalized asset:

An asset that affects accounting. When created, the backend posts an acquisition journal. It can also generate depreciation schedules and disposal journals.

Non-capitalized asset:

A tracking-only asset. It is recorded operationally but does not post acquisition accounting. The current backend treats current book value as acquisition value for non-capitalized assets.

Asset category:

The accounting and depreciation configuration for assets. Category stores asset account, accumulated depreciation account, depreciation expense account, disposal gain/loss account, depreciation method, useful life, default salvage percentage, and active flag.

Asset type and subtype:

Classification metadata still exposed by `/api/asset-types` and `/api/asset-subtypes`. The API documentation states categories replace the old type/subtype structure for core asset accounting.

Depreciation method:

Lookup defining how the asset depreciates. Seeded methods are `Straight Line` and `No Depreciation`. The active schedule generation uses straight-line monthly depreciation.

Depreciation schedule:

Planned monthly depreciation rows generated for depreciable capitalized assets. Schedule rows are created with `PENDING` status and month-end depreciation dates.

Depreciation history:

Posted depreciation record. Reports and net book value use posted depreciation history, not pending schedules.

Net book value:

Calculated carrying value. For capitalized assets, it uses acquisition value less posted accumulated depreciation, with salvage value as a floor. Pending schedules do not reduce net book value.

Asset disposal:

Process that removes an asset from active register status and posts accounting to remove cost, remove accumulated depreciation, record proceeds, and recognize gain or loss.

Disposal preview:

A calculation-only endpoint that returns disposal amounts and journal line preview without saving anything.

Verification:

Physical or operational confirmation of an asset on a date. Verification can update the asset condition if a condition is provided.

Transfer:

Movement of an asset between branch, department, location, or custodian. Transfer updates current asset assignment while preserving transfer history.

Maintenance:

Repair or service record for an asset. The active maintenance endpoint records cost but does not post expense accounting.

Attachment:

Uploaded file attached to an asset, such as invoice, receipt, purchase agreement, photo, warranty document, insurance document, or other.

## 3. Database Mapping

AI usage rule:

The AI assistant should not generate direct database queries for end users. It should use trusted backend services and endpoints. Database mapping is included so the AI understands relationships and source ownership.

Primary tables:

| Table | Purpose |
| ----- | ------- |
| `assets` | Main fixed asset records. |
| `asset_categories` | Asset accounting and depreciation configuration. |
| `asset_types` | Asset type lookup/classification. |
| `asset_subtypes` | Subtype lookup under asset type. |
| `depreciation_methods` | Depreciation method lookup. |
| `asset_statuses` | Asset operational status lookup. |
| `asset_conditions` | Asset condition lookup. |
| `acquisition_types` | Acquisition type lookup. |
| `asset_depreciation_schedules` | Pending/posted/skipped depreciation schedule rows. |
| `asset_depreciation_history` | Posted depreciation history. |
| `asset_disposals` | Disposal records with gain/loss and journal ID. |
| `asset_verifications` | Verification history. |
| `asset_transfers` | Transfer history. |
| `asset_maintenance` | Maintenance records. |
| `asset_attachments` | Asset file attachments. |
| `journal_entries` | Asset acquisition/disposal journals. |
| `journal_entry_lines` | Journal debit/credit lines. |

Backend Business Service:

`AssetManagementService`

Core operations:

| Operation | Implemented Method | Purpose |
| --------- | ------------------ | ------- |
| List assets | `getAssets()` | Filter by branch, category, status, capitalized flag. |
| Get asset | `getAssetById()` | Return one asset with calculated values. |
| Create asset | `createAsset()` | Validate, generate number, save, post acquisition if capitalized, generate schedule. |
| Update asset | `updateAsset()` | Validate and overwrite asset fields. |
| Delete asset | `deleteAsset()` | Delete asset record. |
| Preview disposal | `previewAssetDisposal()` | Calculate gain/loss and journal lines without saving. |
| Dispose asset | `disposeAsset()` | Save disposal, post journal, update status, skip future schedules. |
| Verify asset | `verifyAsset()` | Save verification and optionally update condition. |
| Transfer asset | `transferAsset()` | Save transfer and update current assignment. |
| Add maintenance | `addMaintenance()` | Save maintenance record. |
| Upload attachment | `uploadAttachment()` | Store file and save attachment metadata. |
| Reports | `getAssetRegisterReport()`, `getCapitalizedAssetsReport()`, `getDepreciationScheduleReport()`, `getDisposedAssetsReport()` | Asset reporting. |

Trusted Data Providers:

| Data Need | Backend Provider | Endpoint |
| --------- | ---------------- | -------- |
| Asset list | `AssetManagementService.getAssets()` | `GET /api/assets` |
| Asset detail | `AssetManagementService.getAssetById()` | `GET /api/assets/{id}` |
| Create asset | `AssetManagementService.createAsset()` | `POST /api/assets` |
| Update asset | `AssetManagementService.updateAsset()` | `PUT /api/assets/{id}` |
| Delete asset | `AssetManagementService.deleteAsset()` | `DELETE /api/assets/{id}` |
| Disposal preview | `AssetManagementService.previewAssetDisposal()` | `POST /api/assets/{id}/dispose/preview` |
| Disposal posting | `AssetManagementService.disposeAsset()` | `POST /api/assets/{id}/dispose` |
| Verification | `AssetManagementService.verifyAsset()` | `POST /api/assets/{id}/verify` |
| Transfer | `AssetManagementService.transferAsset()` | `POST /api/assets/{id}/transfer` |
| Maintenance | `AssetManagementService.addMaintenance()` | `POST /api/assets/{id}/maintenance` |
| Attachments | `AssetManagementService.uploadAttachment()` | `POST /api/assets/{id}/attachments` |
| Lookups | `AssetLookupController` | `GET /api/assets/lookups/*` |
| Categories | `AssetCategoryController` | `/api/asset-categories` |
| Reports | `AssetController` report endpoints | `/api/assets/reports/*` |

AI Knowledge Relationship Map:

```mermaid
flowchart LR
    C[Asset Category] --> A[Asset]
    A --> ACQ[Acquisition Journal]
    A --> SCH[Depreciation Schedule]
    SCH --> HIST[Depreciation History]
    A --> DISP[Disposal]
    DISP --> DJ[Disposal Journal]
    A --> VER[Verifications]
    A --> TR[Transfers]
    A --> MT[Maintenance]
    A --> ATT[Attachments]
```

## 4. Entity Fields

Entity:

`Asset`

Table:

`assets`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | System | No | Auto-generated | Primary key. | Database identity. | `12` |
| `assetNumber` | `asset_number` | `String(30)` | System | No | Generated | Unique asset reference. | Generated as `AST-000001` style with collision check. | `AST-000014` |
| `assetName` | `asset_name` | `String(150)` | Yes | No | None | Asset name. | Required and not blank. | `Dell Latitude 5440` |
| `assetCategory` | `asset_category_id` | `AssetCategory` | Yes | No | None | Category/accounting setup. | Must exist. | `Computers` |
| `branch` | `branch_id` | `Branch` | Yes | No | None | Current branch. | Must exist. | `Head Office` |
| `vendor` | `vendor_id` | `Vendor` | No | Yes | None | Supplier. | Must exist when provided. | `MTN Rwanda` |
| `brand` | `brand` | `String(100)` | No | Yes | None | Brand. | No strict validation. | `Dell` |
| `model` | `model` | `String(100)` | No | Yes | None | Model. | No strict validation. | `Latitude 5440` |
| `capitalized` | `capitalized` | `Boolean` | Yes | No | `true` | Whether asset posts accounting. | Defaults true if omitted. | `true` |
| `acquisitionType` | `acquisition_type_id` | `AcquisitionType` | Yes | No | None | Purchased or opening balance. | Must exist. | `Purchased` |
| `acquisitionDate` | `acquisition_date` | `LocalDate` | Yes | No | None | Acquisition date. | Required. | `2026-07-05` |
| `acquisitionValue` | `acquisition_value` | `BigDecimal(18,2)` | Yes | No | None | Original asset cost/value. | Required and greater than zero. | `1200000.00` |
| `openingAccumulatedDepreciation` | `opening_accumulated_depreciation` | `BigDecimal(18,2)` | Yes | No | `0` | Depreciation already accumulated before system start. | Must be between zero and acquisition value. | `0.00` |
| `offsetAccount` | `offset_account_id` | `ChartOfAccount` | Conditional | Yes | None | Credit account for purchased asset acquisition. | Required for purchased assets. | `Cash` |
| `acquisitionJournalEntryId` | `acquisition_journal_entry_id` | `Long` | System | Yes | None | Journal ID for capitalized acquisition. | Set only when acquisition journal posts. | `105` |
| `depreciationMethod` | `depreciation_method_id` | `DepreciationMethod` | Yes | No | Category default | Depreciation method. | Must exist; category default used if omitted. | `Straight Line` |
| `inServiceDate` | `in_service_date` | `LocalDate` | Conditional | Yes | None | Date depreciation starts. | Required for depreciable methods. | `2026-07-05` |
| `usefulLifeMonths` | `useful_life_months` | `Integer` | Conditional | Yes | Category default | Depreciation life in months. | Required and positive for depreciable methods. | `36` |
| `salvageValue` | `salvage_value` | `BigDecimal(18,2)` | No | Yes | Category default percentage amount or zero | Residual value. | Must be between zero and acquisition value. | `100000.00` |
| `assetStatus` | `asset_status_id` | `AssetStatus` | Yes | No | `In Service` | Current asset status. | Defaults to `In Service` if omitted. | `In Service` |
| `department` | `department` | `String(100)` | No | Yes | None | Current department. | Updated by transfers. | `Operations` |
| `location` | `location` | `String(150)` | No | Yes | None | Current physical location. | Updated by transfers. | `Head Office` |
| `custodian` | `custodian` | `String(150)` | No | Yes | None | Responsible custodian. | Updated by transfers. | `Jane Doe` |
| `serialNumber` | `serial_number` | `String(150)` | No | Yes | None | Manufacturer serial number. | No uniqueness enforced in service. | `SN12345` |
| `assetTag` | `asset_tag` | `String(100)` | No | Yes | None | Internal tag or registration number. | Used as asset code when present. | `IT-0001` |
| `description` | `description` | `TEXT` | No | Yes | None | Notes. | No strict validation. | `Operations laptop` |
| `assignedTo` | `assigned_to` | `String(150)` | No | Yes | None | Assigned employee/name. | Used in register filters. | `Jane Doe` |
| `condition` | `asset_condition_id` | `AssetCondition` | No | Yes | None | Current condition. | Must exist when provided. | `Good` |
| `createdBy` | `created_by` | `User` | No | Yes | None | Creator user. | Must exist when provided. | `Admin` |
| `createdAt` | `created_at` | `LocalDateTime` | System | No | Current timestamp | Creation timestamp. | Set by lifecycle callback. | `2026-08-04T10:00:00` |
| `updatedAt` | `updated_at` | `LocalDateTime` | System | No | Current timestamp | Update timestamp. | Set by lifecycle callback. | `2026-08-04T11:00:00` |

Entity:

`AssetCategory`

Important fields:

| Field | Required | Default | Description |
| ----- | -------- | ------- | ----------- |
| `name` | Yes | None | Unique category name. |
| `assetAccount` | Yes | None | Fixed asset account debited on acquisition and credited on disposal. |
| `accumulatedDepreciationAccount` | Conditional | None | Required for depreciable categories. |
| `depreciationExpenseAccount` | System/defaultable | `5130` | Expense account used for depreciation configuration. |
| `disposalGainLossAccount` | System/defaultable | `5150` | Legacy/default disposal gain/loss account field. Actual disposal uses separate gain/loss codes in posting. |
| `depreciationMethod` | Yes | None | `Straight Line` or `No Depreciation`. |
| `usefulLifeMonths` | Conditional | None | Required for depreciable categories. |
| `defaultSalvagePercentage` | Yes | `0` | Default salvage percentage. |
| `active` | Yes | `true` | Active category flag. |

Entity:

`AssetDepreciationSchedule`

Stores planned period number, depreciation date, opening book value, depreciation amount, accumulated depreciation, closing book value, status (`PENDING`, `POSTED`, `SKIPPED`), optional journal entry ID, and posted timestamp.

Entity:

`AssetDisposal`

Stores one disposal per asset, disposal type ID, disposal date, gross cost, accumulated depreciation, book value, sale amount, gain amount, loss amount, proceeds account, journal entry ID, buyer/reference/reason/notes, creator, and created timestamp.

## 5. Business Workflow

Asset creation workflow:

```mermaid
flowchart TD
    A[Create asset request] --> B[Validate required fields]
    B --> C[Resolve category, branch, acquisition type, lookups, accounts]
    C --> D[Generate asset number]
    D --> E[Save asset]
    E --> F{Capitalized?}
    F -->|Yes| G[Post acquisition journal]
    F -->|No| H[Tracking only]
    G --> I[Store acquisitionJournalEntryId]
    H --> J[Generate depreciation schedule if eligible]
    I --> J
    J --> K[Return AssetResponse]
```

Disposal workflow:

```mermaid
flowchart TD
    A[Preview disposal] --> B[Calculate posted accumulated depreciation]
    B --> C[Calculate book value]
    C --> D[Calculate gain or loss]
    D --> E[Return journal preview only]
    F[Dispose asset] --> G[Validate disposal type/date]
    G --> H[Save disposal record]
    H --> I[Post disposal journal]
    I --> J[Store journalEntryId]
    J --> K[Set asset status Disposed or Written Off]
    K --> L[Skip future pending schedules]
```

Business Scenarios:

Scenario 1: Register a purchased capitalized asset.

Steps:

1. User selects category, branch, acquisition type `Purchased`, acquisition date, value, and offset account.
2. Backend validates fields.
3. Backend saves the asset.
4. Backend posts acquisition journal.
5. Backend generates pending depreciation schedule if depreciable.

Expected Result:

Asset appears in the register and acquisition journal ID is returned.

Scenario 2: Register an opening balance asset.

Steps:

1. User selects acquisition type `Opening Balance`.
2. User enters acquisition date and acquisition value.
3. User may include opening accumulated depreciation.
4. Backend posts acquisition journal crediting Branch Equity if capitalized.

Expected Result:

Asset is recorded as an existing asset at system start.

Scenario 3: Preview disposal before committing.

Steps:

1. User enters disposal date and sale amount.
2. Backend calculates posted depreciation, net book value, gain/loss, and journal lines.
3. Backend does not save a disposal row and does not post a journal.

Expected Result:

User sees accounting impact before confirming disposal.

Scenario 4: Dispose asset.

Steps:

1. User confirms disposal with disposal type and date.
2. Backend verifies asset is not already disposed.
3. Backend posts disposal journal.
4. Backend changes asset status to `Disposed` or `Written Off`.
5. Backend skips future pending depreciation schedules after disposal date.

Expected Result:

Asset is removed from active register and appears in disposed assets report.

Scenario 5: Transfer asset.

Steps:

1. User enters transfer date and new branch/department/location/custodian.
2. Backend saves transfer history.
3. Backend updates current branch, department, location, and custodian on the asset.

Expected Result:

Asset current assignment changes and history remains available.

## 6. Business Rules

Implemented Rules:

- Asset name is required.
- Asset category is required.
- Branch is required.
- Acquisition type is required.
- Acquisition date is required.
- Acquisition value must be greater than zero.
- Opening accumulated depreciation must be between zero and acquisition value.
- Salvage value must be between zero and acquisition value.
- Purchased assets require offset account.
- Opening balance assets do not require offset account.
- Capitalized asset acquisition posts accounting.
- Non-capitalized asset acquisition does not post accounting.
- Depreciation method defaults from category if omitted.
- Asset status defaults to `In Service` if omitted.
- Depreciable assets require in-service date and positive useful life.
- Depreciation schedules are generated only for capitalized depreciable assets.
- Pending depreciation schedules do not affect net book value.
- Net book value uses posted depreciation history.
- Disposal preview does not save or post anything.
- Disposal requires disposal type and disposal date.
- Disposal sale amount cannot be negative.
- Disposal with positive sale amount requires bank account or proceeds account.
- Each asset can be disposed only once.
- Disposal posts a journal entry and stores `journalEntryId`.
- Disposal changes asset status to `Disposed`, or `Written Off` when disposal type name is `Written Off`.
- Future pending depreciation schedules after disposal date are marked `SKIPPED`.
- Verification requires verification date.
- Transfer requires transfer date.
- Maintenance requires maintenance date.
- Asset category name is unique case-insensitively.
- Category with `No Depreciation` clears accumulated depreciation account, useful life, and salvage percentage.
- Depreciable category requires accumulated depreciation account and useful life.
- Category delete soft-deactivates when assets use it; otherwise it deletes.

Decision Rules:

```text
IF user asks "what happens if I dispose this asset?"
THEN use disposal preview, not disposal.
```

```text
IF user confirms real disposal
THEN use disposal endpoint and explain journal impact.
```

```text
IF asset is non-capitalized
THEN do not expect an acquisition journal.
```

```text
IF acquisition type is Purchased
THEN offsetAccountId is required.
```

```text
IF acquisition type is Opening Balance
THEN acquisition journal credits Branch Equity.
```

```text
IF depreciation method is No Depreciation
THEN do not require in-service date or useful life.
```

Not Implemented Rules:

- Automatic depreciation posting endpoint is not exposed in the active asset controller.
- Asset revaluation is not implemented; report value is zero.
- Asset impairment is not implemented; report value is zero.
- Disposal approval workflow is not implemented.
- Disposal reversal is not implemented.
- Attachment deletion endpoint is not shown.
- Barcode or QR scanning is not implemented.
- Maintenance cost does not post expense accounting in this module.

## 7. Validation Rules

Asset validations:

| Validation | Error Message |
| ---------- | ------------- |
| Null asset request | `Asset request is required` |
| Missing asset name | `Asset name is required` |
| Missing category | `Asset category is required` |
| Missing branch | `Branch is required` |
| Missing acquisition type | `Acquisition type is required` |
| Missing acquisition date | `Acquisition date is required` |
| Invalid acquisition value | `Acquisition value must be greater than zero` |
| Invalid opening depreciation | `Opening accumulated depreciation must be between zero and acquisition value` |
| Invalid salvage value | `Salvage value must be between zero and acquisition value` |
| Purchased without offset account | `Offset account is required for purchased assets` |
| Depreciable asset without in-service date | `In service date is required` |
| Depreciable asset without useful life | `Useful life must be greater than zero` |
| Unknown asset | `Asset not found` |
| Unknown category | `Asset category not found` |
| Unknown branch | `Branch not found` |
| Unknown vendor | `Vendor not found` |
| Unknown account | `Account not found` |
| Unknown user | `User not found` |

Category validations:

| Validation | Error Message |
| ---------- | ------------- |
| Null category request | `Asset category request is required` |
| Missing category name | `Asset category name is required` |
| Empty category name on update | `Asset category name cannot be empty` |
| Duplicate category | `Asset category already exists` |
| Missing asset account | `Asset account is required` |
| Missing depreciation method | `Depreciation method is required` |
| Depreciable category missing accumulated depreciation account | `Accumulated depreciation account is required for depreciable assets` |
| Depreciable category missing useful life | `Useful life must be greater than zero for depreciable assets` |

Disposal validations:

| Validation | Error Message |
| ---------- | ------------- |
| Null disposal request | `Disposal request is required` |
| Missing disposal type on actual disposal | `Disposal type is required` |
| Missing disposal date | `Disposal date is required` |
| Already disposed | `Asset is already disposed` |
| Negative sale amount | `Sale amount cannot be negative` |
| Positive sale amount without proceeds account | `Bank account or proceeds account is required when sale amount is greater than zero` |
| Unknown bank account | `Bank account not found` |
| Unknown disposal type | `Asset disposal type not found` |

Other validations:

| Area | Validation |
| ---- | ---------- |
| Verification | Request and verification date are required. |
| Transfer | Request and transfer date are required. |
| Maintenance | Request and maintenance date are required. |
| Depreciation schedule report | To date cannot be before from date. |

## 8. Permissions

Asset record permissions:

| Permission | Description | AI Interpretation |
| ---------- | ----------- | ----------------- |
| `assets.records.view` | View assets. | User can list/open asset records. |
| `assets.records.create` | Register asset. | User can create assets. |
| `assets.records.update` | Edit asset. | User can update assets. |
| `assets.records.delete` | Delete asset. | User can delete asset records. |
| `assets.records.upload_documents` | Upload asset documents. | User can upload attachments. |
| `assets.records.upload_images` | Upload asset images. | User can upload photo attachments. |
| `assets.records.dispose` | Dispose asset. | User can execute disposal workflow. |
| `assets.records.post_journal` | Allow backend asset journal posting. | Accounting-sensitive permission. |

Category and subtype permissions:

| Permission | Description |
| ---------- | ----------- |
| `assets.categories.view` | View asset categories. |
| `assets.categories.create` | Create asset category. |
| `assets.categories.update` | Edit asset category. |
| `assets.categories.delete` | Delete asset category. |
| `assets.categories.configure_accounts` | Configure asset/depreciation accounts. |
| `assets.subtypes.view` | View asset subtypes. |
| `assets.subtypes.create` | Create asset subtype. |
| `assets.subtypes.update` | Edit asset subtype. |
| `assets.subtypes.delete` | Delete asset subtype. |

Report permissions:

| Permission | Description |
| ---------- | ----------- |
| `assets.reports.register.view` | View fixed asset register. |
| `assets.reports.capitalized.view` | View capitalized asset report. |
| `assets.reports.depreciation.view` | View depreciation schedule report. |
| `assets.reports.disposed.view` | View disposed assets report. |

Implementation note:

The active controllers do not show method-level permission annotations. Access may be enforced through security configuration, frontend route guards, or RBAC data. The AI should not promise role access unless role-permission assignment is confirmed.

## 9. Accounting Impact

Asset acquisition:

| Case | Journal |
| ---- | ------- |
| Capitalized purchased asset | Debit asset category asset account; credit offset account. |
| Capitalized opening balance asset | Debit asset category asset account; credit Branch Equity. |
| Non-capitalized asset | No acquisition journal. |

Acquisition reference:

`ASSET-ACQUISITION-{assetId}`

Asset disposal:

| Line | Debit | Credit |
| ---- | ----: | -----: |
| Disposal proceeds account | Sale amount |  |
| Accumulated depreciation account | Posted accumulated depreciation |  |
| Loss on Asset Disposal `5150` | Loss amount |  |
| Asset category fixed asset account |  | Original asset cost |
| Gain on Asset Disposal `4520` |  | Gain amount |

Disposal reference:

`ASSET-DISPOSAL-{disposalId}`

Depreciation:

The current asset creation flow generates pending schedules. Reports and net book value use posted depreciation history. No active controller endpoint for posting depreciation schedules was found in this module.

AI explanation:

If a user asks why the Balance Sheet changed after creating an asset, check whether the asset is capitalized. Capitalized acquisition debits the fixed asset account and credits cash/bank or branch equity. Non-capitalized asset creation is tracking-only.

If a user asks why Profit & Loss changed after disposal, check the disposal gain/loss. A loss debits `5150 - Loss on Asset Disposal`; a gain credits `4520 - Gain on Asset Disposal`.

## 10. API Documentation

Security:

All asset endpoints are expected to use authenticated API access with `Authorization: Bearer <token>`.

Lookups:

```http
GET /api/assets/lookups/depreciation-methods?active=true
GET /api/assets/lookups/statuses?active=true
GET /api/assets/lookups/conditions?active=true
GET /api/assets/lookups/acquisition-types?active=true
```

Asset categories:

```http
GET /api/asset-categories?active=true
POST /api/asset-categories
PUT /api/asset-categories/{id}
DELETE /api/asset-categories/{id}
```

Asset types and subtypes:

```http
GET /api/asset-types?active=true
POST /api/asset-types
PUT /api/asset-types/{id}
DELETE /api/asset-types/{id}
GET /api/asset-types/{id}/subtypes?active=true
POST /api/asset-types/{id}/subtypes
POST /api/asset-subtypes
PUT /api/asset-subtypes/{id}
DELETE /api/asset-subtypes/{id}
```

Assets:

```http
GET /api/assets?branchId=1&assetCategoryId=1&assetStatusId=1&capitalized=true
GET /api/assets/{id}
POST /api/assets
PUT /api/assets/{id}
DELETE /api/assets/{id}
```

Create asset request:

```json
{
  "assetName": "Dell Latitude 5440",
  "assetCategoryId": 1,
  "branchId": 1,
  "vendorId": 1,
  "brand": "Dell",
  "model": "Latitude 5440",
  "capitalized": true,
  "acquisitionTypeId": 1,
  "acquisitionDate": "2026-07-05",
  "acquisitionValue": 1200000,
  "openingAccumulatedDepreciation": 0,
  "offsetAccountId": 10,
  "depreciationMethodId": 1,
  "inServiceDate": "2026-07-05",
  "usefulLifeMonths": 36,
  "salvageValue": 100000,
  "assetStatusId": 1,
  "assetConditionId": 1,
  "department": "Operations",
  "location": "Head Office",
  "custodian": "Jane Doe",
  "serialNumber": "SN12345",
  "assetTag": "IT-0001",
  "description": "Operations team laptop",
  "assignedTo": "Jane Doe",
  "createdById": 1
}
```

Disposal:

```http
POST /api/assets/{id}/dispose/preview
POST /api/assets/{id}/dispose
```

Disposal request:

```json
{
  "disposalTypeId": 1,
  "disposalDate": "2026-12-31",
  "saleAmount": 600000,
  "bankAccountId": 1,
  "buyerName": "Buyer Name",
  "referenceNumber": "SALE-001",
  "reason": "Sold after replacement",
  "notes": "Sold after replacement"
}
```

Verification, transfer, maintenance, attachments:

```http
POST /api/assets/{id}/verify
GET /api/assets/{id}/verifications
POST /api/assets/{id}/transfer
GET /api/assets/{id}/transfers
POST /api/assets/{id}/maintenance
GET /api/assets/{id}/maintenance
POST /api/assets/{id}/attachments
GET /api/assets/{id}/attachments
```

Attachment form fields:

- `file`: required.
- `fileType`: optional. `INVOICE`, `RECEIPT`, `PURCHASE_AGREEMENT`, `PHOTO`, `WARRANTY_DOCUMENT`, `INSURANCE_DOCUMENT`, `OTHER`.
- `uploadedById`: optional.

Reports:

```http
GET /api/assets/reports/register?asOfDate=2026-06-30&categoryId=1&departmentName=FINANCE&status=ACTIVE&condition=Good&assignedTo=Jane%20Doe
GET /api/assets/reports/capitalized
GET /api/assets/reports/depreciation-schedule?fromDate=2026-01-01&toDate=2026-12-31
GET /api/assets/reports/disposed
```

## 11. AI Tool Mapping

AI tools should represent business capabilities, not database operations.

| Tool | Purpose | Inputs | Outputs | Use When |
| ---- | ------- | ------ | ------- | -------- |
| `listAssets()` | Search/filter assets. | Branch, category, status, capitalized flag. | List of `AssetResponse`. | User asks for assets. |
| `getAsset()` | Retrieve asset details. | `assetId` or asset number. | `AssetResponse`. | User asks about one asset. |
| `createAsset()` | Register asset. | Asset fields. | `AssetResponse`. | User adds an asset. |
| `updateAsset()` | Edit asset. | Asset ID and changed fields. | Updated `AssetResponse`. | User corrects asset data. |
| `previewAssetDisposal()` | Calculate disposal impact. | Asset ID and disposal data. | `AssetDisposalPreviewResponse`. | User asks what disposal would do. |
| `disposeAsset()` | Dispose asset and post journal. | Asset ID and disposal data. | `AssetDisposalResponse`. | User confirms real disposal. |
| `verifyAsset()` | Record verification. | Asset ID, date, condition, verifier. | `AssetVerificationResponse`. | User verifies asset. |
| `transferAsset()` | Move asset assignment. | Asset ID, transfer date, destination details. | `AssetTransferResponse`. | User transfers asset. |
| `recordAssetMaintenance()` | Add maintenance record. | Asset ID, maintenance date/details. | `AssetMaintenanceResponse`. | User records service/repair. |
| `uploadAssetAttachment()` | Attach asset file. | Asset ID, file, type. | `AssetAttachmentResponse`. | User uploads invoice/photo/warranty. |
| `getAssetRegister()` | Fixed asset register. | As-of date and filters. | `AssetRegisterReportResponse`. | User asks for register. |
| `getDisposedAssets()` | Disposal history. | None. | List of disposed asset rows. | User asks disposed assets. |

Tool Call Rules:

- Use preview before disposal when the user asks for effect, gain, loss, or journal estimate.
- Use dispose only when user confirms a real action.
- Warn that capitalized asset creation posts accounting.
- Explain that pending depreciation schedules do not reduce net book value.
- Use report tools for register, capitalized, depreciation schedule, and disposed asset questions.

## 12. Navigation

Known frontend routes:

| Screen | Route | Purpose |
| ------ | ----- | ------- |
| Assets | `/dashboard/assets` | Asset list/register area. |
| Add Asset | `/dashboard/assets/add` | Register asset. |
| Asset Categories | `/dashboard/asset-categories` | Configure asset categories. |
| Asset Types | `/dashboard/asset-types` | Manage types. |
| Asset Subtypes | `/dashboard/asset-types/:assetTypeId/subtypes` | Manage subtypes. |
| Asset Reports | `/dashboard/assets/reports/:reportType` | View register/capitalized/depreciation/disposed reports. |

Report route types:

`register`, `capitalized`, `depreciation`, `disposed`.

## 13. Example User Questions

1. How do I create an asset?
2. What fields are required to register an asset?
3. What is a capitalized asset?
4. What is a non-capitalized asset?
5. Does asset creation post accounting?
6. Why is offset account required?
7. What is an opening balance asset?
8. Why did acquisition credit Branch Equity?
9. Show all assets.
10. Show capitalized assets.
11. Show assets in this branch.
12. Show asset register as of June 30.
13. What is net book value?
14. Why is net book value not reduced yet?
15. What is accumulated depreciation?
16. What is pending depreciation?
17. Show depreciation schedule.
18. Does pending depreciation post accounting?
19. Preview disposal for this asset.
20. Dispose this asset.
21. What gain or loss will disposal create?
22. Why do I need a bank account for disposal sale amount?
23. Why is this asset already disposed?
24. Show disposed assets.
25. Verify this asset.
26. Transfer this asset to another branch.
27. Record asset maintenance.
28. Upload asset warranty.
29. Upload asset photo.
30. What asset statuses exist?
31. What asset conditions exist?
32. What depreciation methods exist?
33. What acquisition types exist?
34. Create asset category.
35. Why does depreciable category need accumulated depreciation account?
36. What happens with No Depreciation category?
37. Can I delete an asset category?
38. Can I reverse an asset disposal?
39. Can I post monthly depreciation?
40. Can I revalue an asset?
41. Can I impair an asset?
42. What permissions are needed to dispose?
43. What permissions are needed to post asset journal?
44. What is asset tag?
45. What is custodian?
46. Why is useful life required?
47. Why is in-service date required?
48. Explain disposal journal.
49. Explain acquisition journal.
50. What does Written Off mean?

## 14. AI Reasoning Guide

AI Explanation Rules:

If user asks:

`Register this asset.`

AI should:

1. Determine whether asset is capitalized.
2. Collect required fields: name, category, branch, acquisition type, acquisition date, acquisition value.
3. If acquisition type is `Purchased`, collect offset account.
4. If depreciable, collect in-service date and useful life.
5. Explain that capitalized creation posts acquisition accounting.
6. Create asset.

If user asks:

`What is the current book value?`

AI should:

1. Retrieve asset.
2. Use calculated net book value from response/report.
3. Explain that only posted depreciation history reduces book value.
4. Mention pending schedules separately if relevant.

If user asks:

`Dispose this asset.`

AI should:

1. Recommend preview first unless the user already confirms.
2. Check disposal date, disposal type, sale amount, and proceeds account when needed.
3. Explain journal lines.
4. Call disposal only on confirmation.

AI Response Templates:

Asset Summary:

```text
Asset Summary

Asset Number: {assetNumber}
Name: {assetName}
Category: {categoryName}
Branch: {branchName}
Status: {statusName}
Condition: {conditionName or "Not recorded"}
Acquisition Date: {acquisitionDate}
Acquisition Value: {acquisitionValue}
Capitalized: {capitalized}
Accumulated Depreciation: {accumulatedDepreciation}
Net Book Value: {netBookValue}
Acquisition Journal: {acquisitionJournalEntryId or "Not posted"}
```

Disposal Preview:

```text
Disposal Preview

Original Cost: {originalCost}
Posted Accumulated Depreciation: {accumulatedDepreciation}
Net Book Value: {netBookValue}
Sale Amount: {saleAmount}
Gain: {gainAmount}
Loss: {lossAmount}

No record has been saved yet.
```

Dataset Generation Pattern:

User:

`What happens if we sell AST-000014 for 600,000?`

AI Reasoning:

```text
Find asset
Ask for disposal date if missing
Ask for proceeds account if sale amount is positive
Preview disposal
Explain gain/loss and journal lines
```

## 15. Related Modules

| Module | Relationship |
| ------ | ------------ |
| Accounting | Asset acquisition and disposal post journal entries. |
| Journal Entries | Stores acquisition and disposal journals. |
| Balance Sheet | Capitalized assets affect asset accounts and net book value reporting. |
| Profit & Loss | Depreciation and disposal gains/losses affect profit/loss when posted. |
| Expenses | Vendors are shared with Expense Management; maintenance cost is recorded but not posted as expense here. |
| Branches | Assets belong to branches and can be transferred. |
| User Roles | Permissions govern asset creation, disposal, account posting, reports, and category setup. |

## 16. Keywords

Primary keywords:

asset, fixed asset, asset register, capitalized asset, non-capitalized asset, acquisition, opening balance asset, depreciation, depreciation schedule, accumulated depreciation, net book value, disposal, asset disposal, gain on disposal, loss on disposal, asset category, asset condition, asset status, maintenance, verification, transfer, attachment.

Synonyms:

| System Term | User Synonyms |
| ----------- | ------------- |
| Asset | Fixed asset, equipment, property, item, company asset |
| Asset number | Asset code, reference, asset ID |
| Capitalized | Posted to books, accounting asset, fixed asset |
| Non-capitalized | Tracking-only, expensed item, non-accounting asset |
| Acquisition | Purchase, registration, asset addition |
| Offset account | Cash account, bank account, credit account |
| Net book value | Carrying value, book value, NBV |
| Depreciation | Wear allocation, monthly depreciation |
| Disposal | Sale, write-off, derecognition, removal |
| Transfer | Move, reassign, relocate |
| Verification | Physical check, audit, inspection |

## 17. FAQs

Q: Does creating an asset post accounting?

A: Yes, if the asset is capitalized. Non-capitalized assets are tracking-only and do not post acquisition journals.

Q: Does disposal preview save anything?

A: No. Preview calculates only.

Q: Does disposal post accounting?

A: Yes. Actual disposal posts a disposal journal and stores the journal entry ID.

Q: Why does net book value not change when schedules are pending?

A: Net book value uses posted depreciation history, not pending schedules.

Q: Are revaluation and impairment implemented?

A: No. The asset register reports both as zero until those features are implemented.

Q: Can disposal be reversed?

A: Not in the active asset service.

Q: Can maintenance post accounting?

A: The active maintenance endpoint records maintenance data but does not post accounting.

## 18. Common Errors

Error:

`Offset account is required for purchased assets`

Cause:

Purchased capitalized asset needs a credit account.

Resolution:

Provide `offsetAccountId` or use acquisition type `Opening Balance` where appropriate.

Error:

`In service date is required`

Cause:

Asset is depreciable.

Resolution:

Provide the date depreciation starts.

Error:

`Useful life must be greater than zero`

Cause:

Depreciable asset/category lacks a valid useful life.

Resolution:

Set useful life months on the asset or category.

Error:

`Bank account or proceeds account is required when sale amount is greater than zero`

Cause:

Disposal has proceeds but no account to debit.

Resolution:

Provide bank account or proceeds account.

Error:

`Asset is already disposed`

Cause:

A disposal record already exists for the asset.

Resolution:

Use disposed asset report. Reversal is not implemented.

## 19. Developer Notes

Implementation Notes:

- `AssetController` exposes asset CRUD, disposal, verification, transfer, maintenance, attachment, and reports.
- `AssetCategoryController` manages accounting/depreciation categories.
- `AssetLookupSeeder` creates depreciation methods, statuses, conditions, and acquisition types on startup.
- `AssetManagementServiceImpl.createAsset()` posts acquisition accounting through `AccountingPostingService.postAssetAcquisition()`.
- `AccountingPostingService.postAssetAcquisition()` returns null for non-capitalized assets.
- `generateDepreciationSchedule()` creates pending schedule rows for eligible capitalized depreciable assets.
- `postedAccumulatedDepreciation()` reads depreciation history, not pending schedules.
- `disposeAsset()` posts disposal accounting, stores `journalEntryId`, updates asset status, and skips future pending schedules.
- `previewAssetDisposal()` shares the same calculations but does not save or post.
- `getAssetRegisterReport()` excludes disposed and written-off assets.
- `revaluationAmount` and `impairmentAmount` are hard-coded as zero in register report logic.

Business Events:

```text
Asset Category Created

↓

Asset Created

↓

Acquisition Journal Posted if Capitalized

↓

Depreciation Schedule Generated if Eligible

↓

Asset Verified / Transferred / Maintained

↓

Disposal Previewed

↓

Asset Disposed

↓

Disposal Journal Posted
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Asset Created | High | Implemented by `POST /api/assets`. |
| Acquisition Journal Posted | High | Implemented for capitalized assets. |
| Depreciation Schedule Generated | High | Implemented for eligible assets. |
| Depreciation Posted | Low | No active posting endpoint found in asset controller. |
| Disposal Previewed | High | Implemented by preview endpoint. |
| Asset Disposed | High | Implemented by dispose endpoint. |
| Disposal Journal Posted | High | Implemented through accounting service. |
| Asset Revalued | Low | Not implemented. |
| Asset Impaired | Low | Not implemented. |

AI service boundary:

The AI should use asset tools backed by `AssetManagementService` and API endpoints. It should not infer old type/subtype accounting behavior, direct database access, depreciation posting, revaluation, impairment, reversal, or barcode workflows unless those capabilities are implemented in the active Spring service.

Sample Record:

```json
{
  "assetNumber": "AST-000014",
  "assetName": "Dell Latitude 5440",
  "assetCategoryName": "Computers",
  "branchName": "Head Office",
  "capitalized": true,
  "acquisitionTypeName": "Purchased",
  "acquisitionDate": "2026-07-05",
  "acquisitionValue": 1200000,
  "depreciationMethodName": "Straight Line",
  "usefulLifeMonths": 36,
  "salvageValue": 100000,
  "assetStatusName": "In Service",
  "conditionName": "Good",
  "assetTag": "IT-0001",
  "accumulatedDepreciation": 0,
  "netBookValue": 1200000,
  "acquisitionJournalEntryId": 105
}
```

AI data quality guidance:

- Always distinguish pending depreciation schedules from posted depreciation history.
- Always distinguish disposal preview from actual disposal.
- Always mention whether an asset is capitalized before explaining accounting impact.
- For reports, use as-of dates carefully because posted depreciation is date-sensitive.
- For disposal, ask for proceeds account when sale amount is greater than zero.

## 20. Future Improvements

Future Feature:

Automatic month-end depreciation posting endpoint and scheduler.

Future Feature:

Asset revaluation workflow and report fields.

Future Feature:

Asset impairment workflow and report fields.

Future Feature:

Disposal approval and reversal workflows.

Future Feature:

Attachment deletion and preview endpoints.

Future Feature:

Barcode or QR asset tracking.

Future Feature:

Maintenance accounting integration.

Future Feature:

Insurance, warranty, and inspection expiry alerts.

Future Feature:

Asset import/export endpoints if not implemented elsewhere.
