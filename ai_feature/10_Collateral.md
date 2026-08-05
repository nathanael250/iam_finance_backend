# Collateral

Knowledge Object Metadata:

| Field | Value |
| ----- | ----- |
| Module | Collateral |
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

The collateral module is implemented through `CollateralController`, `CollateralServiceImpl`, collateral entities, collateral repositories, DTOs, mapper logic, and lookup seeders. The active implementation supports collateral CRUD, loan-based listing, collateral type/status lookup, JSON and multipart create/update, image upload with a five-image limit, document upload, file cleanup on deletion, and default status assignment. Product-level collateral enforcement, valuation approval, collateral transfer, calendar event automation, and accounting postings from collateral CRUD are not implemented in this module.

Primary source files:

- `src/main/java/org/example/iam_charity_backend/loans/controller/CollateralController.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/CollateralService.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/CollateralServiceImpl.java`
- `src/main/java/org/example/iam_charity_backend/loans/service/CollateralTypeStatusSeeder.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/Collateral.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/CollateralImage.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/CollateralDocument.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/CollateralType.java`
- `src/main/java/org/example/iam_charity_backend/loans/entity/CollateralStatus.java`
- `src/main/java/org/example/iam_charity_backend/loans/mapper/CollateralMapper.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/CreateCollateralRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/request/UpdateCollateralRequest.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/CollateralResponse.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/CollateralImageResponse.java`
- `src/main/java/org/example/iam_charity_backend/loans/dto/response/CollateralDocumentResponse.java`
- `permissions-matrix.md`
- `api-doc.md`

## 1. Overview

The Collateral module records assets pledged as security for loans. Collateral gives the institution operational information about the assets supporting a loan, including type, name, estimated value, valuation date, condition, description, optional asset-specific JSON details, images, and documents.

Business objective:

- Record assets pledged against loans.
- Store collateral valuation and condition information.
- Attach collateral photos and supporting documents.
- Provide collateral information to credit review, approval, monitoring, and collection workflows.
- Track collateral status using seeded status values such as `PLEDGED`, `WITH_BORROWER`, `RETURNED`, or `REPOSSESSED`.

Why it exists:

Collateral reduces credit risk by documenting assets that can support recovery if a borrower defaults. In the current backend, collateral is operational and documentary. It does not itself create journal entries, enforce loan approval policy, or calculate recoverable value.

How it fits into the finance system:

```mermaid
flowchart TD
    A[Borrower] --> B[Loan Application]
    B --> C[Loan Record]
    C --> D[Collateral]
    D --> E[Collateral Images]
    D --> F[Collateral Documents]
    D --> G[Credit Review]
    C --> H[Loan Approval]
    C --> I[Collections]
```

## 2. Business Concepts

Collateral:

An asset pledged as security for a loan. Examples include vehicle, land, building, machinery, equipment, gold, livestock, cash deposit, or other assets.

Collateral type:

A lookup category used to classify collateral. Seeded values are `Vehicle`, `Land`, `Building`, `Machinery`, `Equipment`, `Gold`, `Livestock`, `Cash Deposit`, and `Other`.

Collateral status:

A lookup state describing the operational condition of the collateral in the loan lifecycle. Seeded values are `PLEDGED`, `WITH_BORROWER`, `DEPOSITED_IN_BRANCH`, `RETURNED`, `REPOSSESSION_INITIATED`, `REPOSSESSED`, `UNDER_AUCTION`, `SOLD`, and `LOST`.

Estimated value:

The monetary estimate assigned to the collateral. It is required and must be greater than zero.

Valuation date:

The date on which the collateral value was assessed. It is required.

Condition status:

Free-text asset condition information, such as `Good`, `Excellent`, `Fair`, or `Damaged`. The backend does not enforce a fixed list.

Asset details:

A flexible JSON object for asset-specific attributes. For a vehicle this may include registration number, engine number, chassis number, model, year, color, and mileage. For land it may include plot number, location, size, and title reference.

Collateral image:

An uploaded image file attached to a collateral record. The backend enforces image MIME type and limits each collateral to a maximum of five images.

Collateral document:

An uploaded supporting file attached to collateral. The backend stores document name, original file name, file path, MIME type, size, and upload timestamp. No document type is required or stored.

Collateral number:

System-generated collateral reference produced by `NumberSequenceService.COLLATERAL_SEQUENCE`. The service attempts to generate a unique collateral number and fails after repeated collisions.

## 3. Database Mapping

AI usage rule:

The AI assistant should not generate direct database queries for end users. It should use trusted backend services and endpoints. Database mapping is documented so the AI understands data ownership and relationships.

Primary tables:

| Table | Purpose |
| ----- | ------- |
| `collaterals` | Main collateral records linked to loans. |
| `collateral_images` | Image files attached to collateral. |
| `collateral_documents` | Supporting document files attached to collateral. |
| `collateral_types` | Lookup table for collateral types. |
| `collateral_statuses` | Lookup table for collateral statuses. |
| `loans` | Parent loan table. Each collateral belongs to one loan. |

Relationship map:

| Relationship | Implemented As | Required | Notes |
| ------------ | -------------- | -------- | ----- |
| Loan to collateral | `Collateral.loan` many-to-one to `Loan` | Yes | Create validates loan exists. |
| Collateral to type | `Collateral.collateralType` many-to-one to `CollateralType` | Yes | Create validates type exists. |
| Collateral to status | `Collateral.status` many-to-one to `CollateralStatus` | Yes | Create defaults to `PLEDGED`; update can change `statusId`. |
| Collateral to images | `CollateralImage.collateral` many-to-one to `Collateral` | No | Images are listed newest first. |
| Collateral to documents | `CollateralDocument.collateral` many-to-one to `Collateral` | No | Documents are listed newest first. |

Backend Business Service:

`CollateralService`

Operations:

| Operation | Implemented Method | Purpose |
| --------- | ------------------ | ------- |
| Create collateral | `createCollateral(CreateCollateralRequest)` | Create collateral from JSON request. |
| Create collateral with files | `createCollateral(CreateCollateralRequest, List<MultipartFile>, List<MultipartFile>, List<String>)` | Create collateral and attach images/documents. |
| List by loan | `getCollateralsByLoanId(Long loanId)` | Verify loan exists and return loan collaterals newest first. |
| List all | `getAllCollaterals()` | Return all collateral records. |
| Get one | `getCollateralById(Long id)` | Return collateral with images and documents. |
| Update collateral | `updateCollateral(Long id, UpdateCollateralRequest)` | Patch collateral fields from JSON request. |
| Update collateral with files | `updateCollateral(Long id, UpdateCollateralRequest, List<MultipartFile>, List<MultipartFile>, List<String>)` | Patch fields and attach images/documents. |
| Delete collateral | `deleteCollateral(Long id)` | Delete image files, document files, child rows, then collateral. |
| List types | `getAllCollateralTypes()` | Return collateral type lookup rows. |
| List statuses | `getAllCollateralStatuses()` | Return collateral status lookup rows. |
| Upload document | `uploadDocument(Long collateralId, String documentName, MultipartFile file)` | Attach one document. |
| List documents | `getDocumentsByCollateralId(Long collateralId)` | Return documents newest first. |
| Delete document | `deleteDocument(Long documentId)` | Delete stored file and document row. |
| Upload image | `uploadImage(Long collateralId, MultipartFile file)` | Attach one image and set primary image path if missing. |
| List images | `getImagesByCollateralId(Long collateralId)` | Return images newest first. |
| Delete image | `deleteImage(Long imageId)` | Delete stored file and image row. |

Trusted Data Providers:

| Data Need | Backend Provider | Endpoint |
| --------- | ---------------- | -------- |
| Create collateral | `CollateralService.createCollateral()` | `POST /api/collaterals` |
| Loan collateral list | `CollateralService.getCollateralsByLoanId()` | `GET /api/collaterals?loanId={loanId}` |
| All collateral records | `CollateralService.getAllCollaterals()` | `GET /api/collaterals` |
| Collateral details | `CollateralService.getCollateralById()` | `GET /api/collaterals/{id}` |
| Update collateral | `CollateralService.updateCollateral()` | `PUT /api/collaterals/{id}` |
| Delete collateral | `CollateralService.deleteCollateral()` | `DELETE /api/collaterals/{id}` |
| Collateral types | `CollateralService.getAllCollateralTypes()` | `GET /api/collaterals/types` |
| Collateral statuses | `CollateralService.getAllCollateralStatuses()` | `GET /api/collaterals/statuses` |
| Upload document | `CollateralService.uploadDocument()` | `POST /api/collaterals/{id}/documents` |
| List documents | `CollateralService.getDocumentsByCollateralId()` | `GET /api/collaterals/{id}/documents` |
| Delete document | `CollateralService.deleteDocument()` | `DELETE /api/collaterals/documents/{documentId}` |
| Upload image | `CollateralService.uploadImage()` | `POST /api/collaterals/{id}/images` |
| List images | `CollateralService.getImagesByCollateralId()` | `GET /api/collaterals/{id}/images` |
| Delete image | `CollateralService.deleteImage()` | `DELETE /api/collaterals/images/{imageId}` |

Trusted Responses:

- `CollateralResponse`
- `CollateralTypeResponse`
- `CollateralStatusResponse`
- `CollateralImageResponse`
- `CollateralDocumentResponse`

AI Knowledge Relationship Map:

```mermaid
flowchart LR
    L[Loan] --> C[Collateral]
    CT[Collateral Type] --> C
    CS[Collateral Status] --> C
    C --> I[Collateral Images]
    C --> D[Collateral Documents]
    C --> R[CollateralResponse]
```

## 4. Entity Fields

Entity:

`Collateral`

Table:

`collaterals`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | System | No | Auto-generated | Primary key. | Generated by identity strategy. | `21` |
| `collateralNumber` | `collateral_number` | `String(30)` | System | No | Generated | Unique collateral reference. | Generated through number sequence service; collision retry up to 5 attempts. | `COL-000001` |
| `loan` | `loan_id` | `Loan` reference | Yes | No | None | Parent loan secured by the collateral. | Create requires existing `loanId`. | `loanId=3` |
| `collateralType` | `collateral_type_id` | `CollateralType` reference | Yes | No | None | Collateral category. | Create requires existing `collateralTypeId`. | `Vehicle` |
| `status` | `status_id` | `CollateralStatus` reference | Yes | No | `PLEDGED` on create | Operational collateral state. | Default `PLEDGED` must exist; update `statusId` must exist. | `PLEDGED` |
| `collateralName` | `collateral_name` | `String(255)` | Yes | No | None | Human-readable collateral name. | Required and not blank on create. | `2020 Toyota Corolla` |
| `estimatedValue` | `estimated_value` | `BigDecimal(18,2)` | Yes | No | None | Estimated monetary value. | Required and greater than zero on create. | `15000000.00` |
| `valuationDate` | `valuation_date` | `LocalDate` | Yes | No | None | Date of valuation. | Required on create. | `2026-07-01` |
| `conditionStatus` | `condition_status` | `String(50)` | No | Yes | None | Free-text asset condition. | No fixed list enforced. | `Good` |
| `description` | `description` | `TEXT` | No | Yes | None | Collateral notes. | No strict validation. | `Vehicle in good condition.` |
| `collateralImagePath` | `collateral_image_path` | `String(500)` | No | Yes | None | Primary image path. | Set from request or first saved image. | `/uploads/collaterals/1/images/car.jpg` |
| `assetDetails` | `asset_details` | `JSON` | No | Yes | None | Flexible asset-specific details. | Multipart field must be valid JSON when provided. | `{"model":"Toyota Corolla"}` |
| `createdBy` | `created_by` | `Long` | No | Yes | None | User ID of creator if set. | Current service does not populate it. | `7` |
| `createdAt` | `created_at` | `LocalDateTime` | System | No | Current timestamp | Creation timestamp. | Set by `@PrePersist`. | `2026-08-04T10:00:00` |
| `updatedAt` | `updated_at` | `LocalDateTime` | System | No | Current timestamp | Update timestamp. | Set by `@PrePersist` and `@PreUpdate`. | `2026-08-04T11:00:00` |

Entity:

`CollateralImage`

Table:

`collateral_images`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | System | No | Auto-generated | Image row ID. | Generated by database. | `9` |
| `collateral` | `collateral_id` | `Collateral` reference | Yes | No | None | Parent collateral. | Upload verifies collateral exists. | `21` |
| `originalFileName` | `original_file_name` | `String(255)` | Yes | No | Uploaded name | Original uploaded file name. | File must be provided and non-empty. | `front-view.jpg` |
| `storedFileName` | `stored_file_name` | `String(255)` | Yes | No | Stored path | Stored file identifier/path. | Generated by storage service. | `/uploads/.../front-view.jpg` |
| `filePath` | `file_path` | `String(500)` | Yes | No | Stored path | Path returned to clients. | Generated by storage service. | `/uploads/collaterals/21/images/front-view.jpg` |
| `mimeType` | `mime_type` | `String(100)` | No | Yes | File MIME | MIME type. | Must start with `image/` for image uploads. | `image/jpeg` |
| `fileSize` | `file_size` | `Long` | No | Yes | File size | File size in bytes. | From uploaded file. | `204800` |
| `uploadedBy` | `uploaded_by` | `Long` | No | Yes | None | Uploader user ID if set. | Current service does not populate it. | `7` |
| `uploadedAt` | `uploaded_at` | `LocalDateTime` | System | No | Current timestamp | Upload timestamp. | Set by `@PrePersist`. | `2026-08-04T10:30:00` |

Entity:

`CollateralDocument`

Table:

`collateral_documents`

| Field Name | Database Column | Data Type | Required | Nullable | Default Value | Description | Validation Rules | Example Value |
| ---------- | --------------- | --------- | -------- | -------- | ------------- | ----------- | ---------------- | ------------- |
| `id` | `id` | `Long` | System | No | Auto-generated | Document row ID. | Generated by database. | `13` |
| `collateral` | `collateral_id` | `Collateral` reference | Yes | No | None | Parent collateral. | Upload verifies collateral exists. | `21` |
| `documentName` | `document_name` | `String(255)` | Yes | No | Provided name or file name | Display name. | Defaults to original filename, then `Collateral Document`. | `Vehicle Registration` |
| `originalFileName` | `original_file_name` | `String(255)` | Yes | No | Uploaded name | Original uploaded file name. | File must be provided and non-empty. | `registration.pdf` |
| `storedFileName` | `stored_file_name` | `String(255)` | Yes | No | Stored path | Stored file identifier/path. | Generated by storage service. | `/uploads/.../registration.pdf` |
| `filePath` | `file_path` | `String(500)` | Yes | No | Stored path | Path returned to clients. | Generated by storage service. | `/uploads/collaterals/21/registration.pdf` |
| `mimeType` | `mime_type` | `String(100)` | No | Yes | File MIME | MIME type. | No document type validation in service. | `application/pdf` |
| `fileSize` | `file_size` | `Long` | No | Yes | File size | File size in bytes. | From uploaded file. | `512000` |
| `uploadedBy` | `uploaded_by` | `Long` | No | Yes | None | Uploader user ID if set. | Current service does not populate it. | `7` |
| `uploadedAt` | `uploaded_at` | `LocalDateTime` | System | No | Current timestamp | Upload timestamp. | Set by `@PrePersist`. | `2026-08-04T10:35:00` |

## 5. Business Workflow

Create collateral workflow:

```mermaid
flowchart TD
    A[User opens collateral form] --> B[Enter loan, type, name, value, valuation date]
    B --> C[Optionally add condition, description, asset details]
    C --> D[Optionally upload images and documents]
    D --> E[Backend validates required fields]
    E --> F[Backend verifies loan and collateral type]
    F --> G[Backend loads default PLEDGED status]
    G --> H[Backend generates collateral number]
    H --> I[Save collateral]
    I --> J[Save images and documents]
    J --> K[Return CollateralResponse]
```

Status lifecycle model:

```text
PLEDGED

↓

WITH_BORROWER or DEPOSITED_IN_BRANCH

↓

RETURNED or REPOSSESSION_INITIATED

↓

REPOSSESSED

↓

UNDER_AUCTION

↓

SOLD
```

State model note:

The status values are seeded and updateable through `statusId`, but the backend does not enforce a strict state transition order. The diagram is a business interpretation, not a hard-coded workflow.

Business Scenarios:

Scenario 1: Add vehicle collateral to a loan.

Steps:

1. User selects an existing loan.
2. User selects collateral type `Vehicle`.
3. User enters collateral name, estimated value, and valuation date.
4. User adds vehicle-specific asset details.
5. User optionally uploads vehicle images and registration documents.
6. Backend saves the collateral with status `PLEDGED`.

Expected Result:

The loan shows a collateral record with generated collateral number, value, type, status, images, and documents.

Scenario 2: Add land collateral.

Steps:

1. User selects an existing loan.
2. User selects collateral type `Land`.
3. User enters land title or plot information in `assetDetails`.
4. User uploads title or land document.

Expected Result:

The land collateral is available for loan review.

Scenario 3: Upload collateral images after creation.

Steps:

1. User opens an existing collateral record.
2. User uploads an image to `POST /api/collaterals/{id}/images`.
3. Backend verifies the file is an image.
4. Backend checks total image count does not exceed five.
5. Backend saves the image and sets primary image path if missing.

Expected Result:

The image appears in the collateral image list.

Scenario 4: Upload collateral document after creation.

Steps:

1. User opens an existing collateral record.
2. User uploads a file with optional `documentName`.
3. Backend stores the file and saves document metadata.

Expected Result:

The document appears in the collateral document list.

Scenario 5: Update collateral status to returned.

Steps:

1. User selects a collateral after loan closure or operational release.
2. User sends update with `statusId` for `RETURNED`.
3. Backend verifies status exists.
4. Backend updates the collateral.

Expected Result:

Collateral response shows `statusName` as `RETURNED`.

Scenario 6: Delete collateral.

Steps:

1. User selects collateral to delete.
2. Backend deletes stored image files and document files.
3. Backend deletes child image and document rows.
4. Backend deletes collateral row.

Expected Result:

Collateral and its attachments are removed from the system.

## 6. Business Rules

Implemented Rules:

- Collateral must be linked to an existing loan.
- Collateral must have an existing collateral type.
- Collateral name is required.
- Estimated value is required and must be greater than zero.
- Valuation date is required.
- Collateral number is generated by the backend.
- Collateral number must be unique.
- New collateral uses default status `PLEDGED`.
- Default status `PLEDGED` must exist in the collateral status lookup table.
- JSON create and multipart create are both supported.
- JSON update and multipart update are both supported.
- Multipart `assetDetails` must be valid JSON.
- Update applies only non-null fields.
- Update can change type when `collateralTypeId` is provided.
- Update can change status when `statusId` is provided.
- Update cannot change parent `loanId`.
- Image uploads must have MIME type starting with `image/`.
- A collateral can have a maximum of five images.
- Document upload requires a non-empty file.
- Document display name defaults to provided `documentName`, then original filename, then `Collateral Document`.
- Listing collaterals by loan verifies loan existence.
- Getting images/documents verifies collateral existence.
- Deleting collateral deletes stored image/document files before deleting child rows and collateral row.
- Collateral CRUD does not post accounting entries.

Decision Rules:

```text
IF create request is missing
THEN reject with "Collateral request is required".
```

```text
IF loanId is missing
THEN reject with "Loan is required".
```

```text
IF collateralTypeId is missing
THEN reject with "Collateral type is required".
```

```text
IF collateralName is blank
THEN reject with "Collateral name is required".
```

```text
IF estimatedValue is missing or less than/equal to zero
THEN reject with "Estimated value must be greater than 0".
```

```text
IF valuationDate is missing
THEN reject with "Valuation date is required".
```

```text
IF loan does not exist
THEN reject with "Loan not found".
```

```text
IF collateral type does not exist
THEN reject with "Collateral type not found".
```

```text
IF default status PLEDGED does not exist
THEN reject with "Default collateral status not found".
```

```text
IF image MIME type does not start with image/
THEN reject with "Collateral image must be an image file".
```

```text
IF existing images plus new images exceed five
THEN reject with "A collateral can have a maximum of 5 images".
```

```text
IF uploaded document file is empty
THEN reject with "File is required".
```

```text
IF user asks whether collateral affects accounting
THEN explain that current collateral CRUD has no direct accounting impact.
```

Not Implemented Rules:

- Product-level collateral requirement enforcement is not implemented in this module.
- Collateral coverage ratio validation is not implemented.
- Independent valuation approval is not implemented.
- Collateral transfer to another loan is not implemented in the active Spring service.
- Collateral release approval workflow is not implemented.
- Repossession workflow automation is not implemented.
- Auction and sale accounting automation is not implemented.
- Collateral calendar event automation is not implemented in this service.
- Original image preview permission is listed in permissions but not shown as a separate backend endpoint here.

## 7. Validation Rules

Backend validations:

| Validation | Location | Error Message |
| ---------- | -------- | ------------- |
| Create request cannot be null | `validateCreateRequest()` | `Collateral request is required` |
| Loan is required | `validateCreateRequest()` | `Loan is required` |
| Collateral type is required | `validateCreateRequest()` | `Collateral type is required` |
| Collateral name is required | `validateCreateRequest()` | `Collateral name is required` |
| Estimated value must be positive | `validateCreateRequest()` | `Estimated value must be greater than 0` |
| Valuation date is required | `validateCreateRequest()` | `Valuation date is required` |
| Loan must exist | `findLoanById()` | `Loan not found` |
| Collateral must exist | `findCollateralById()` | `Collateral not found` |
| Collateral type must exist | `findCollateralTypeById()` | `Collateral type not found` |
| Collateral status must exist | `findCollateralStatusById()` | `Collateral status not found` |
| Default status must exist | Create flow | `Default collateral status not found` |
| Collateral number must be generated uniquely | `generateCollateralNumber()` | `Unable to generate a unique collateral number` |
| Uploaded image must be an image | `storeCollateralImage()` | `Collateral image must be an image file` |
| Image count cannot exceed five | `saveImages()` | `A collateral can have a maximum of 5 images` |
| Document upload requires file | `uploadDocument()` | `File is required` |
| Multipart asset details must parse as JSON | `parseAssetDetails()` | `assetDetails must be valid JSON` |
| File storage must succeed | Create/update file handling | `Unable to store collateral file: {message}` |
| Document must exist before delete | `deleteDocument()` | `Document not found` |
| Image must exist before delete | `deleteImage()` | `Collateral image not found` |

Database constraints:

| Constraint | Field |
| ---------- | ----- |
| Unique collateral number | `collateral_number` |
| Non-null loan | `loan_id` |
| Non-null collateral type | `collateral_type_id` |
| Non-null status | `status_id` |
| Non-null collateral name | `collateral_name` |
| Non-null estimated value | `estimated_value` |
| Non-null valuation date | `valuation_date` |
| Non-null image file path | `collateral_images.file_path` |
| Non-null document file path | `collateral_documents.file_path` |

Frontend validation guidance:

- Require loan selection before create.
- Require collateral type.
- Require collateral name.
- Require estimated value greater than zero.
- Require valuation date.
- Submit JSON when no files are included.
- Submit multipart form data when images/documents are included.
- Restrict image file picker to image files.
- Prevent more than five images per collateral.
- Validate `assetDetails` as JSON before multipart submission.

## 8. Permissions

Loan collateral tab permissions:

| Permission | Description | AI Interpretation |
| ---------- | ----------- | ----------------- |
| `loans.collateral.view` | View collateral linked to loan. | User can view collateral inside a loan. |
| `loans.collateral.create` | Add collateral. | User can add collateral from loan context. |
| `loans.collateral.update` | Edit collateral. | User can update collateral from loan context. |
| `loans.collateral.delete` | Delete collateral. | User can delete collateral from loan context. |
| `loans.collateral.transfer` | Transfer collateral to another loan. | Listed permission, but transfer endpoint is not implemented here. |
| `loans.collateral.upload_images` | Upload collateral images. | User can upload images where enforced. |
| `loans.collateral.upload_documents` | Upload collateral documents. | User can upload documents where enforced. |
| `loans.collateral.print` | Print loan collateral report. | Listed permission, print endpoint not confirmed here. |

Collateral records permissions:

| Permission | Description | AI Interpretation |
| ---------- | ----------- | ----------------- |
| `collateral.records.view` | View collateral list. | User can view collateral records. |
| `collateral.records.create` | Add collateral. | User can create collateral from collateral module. |
| `collateral.records.update` | Edit collateral. | User can update collateral records. |
| `collateral.records.delete` | Delete collateral. | User can remove collateral records. |
| `collateral.records.transfer` | Transfer collateral to another loan. | Listed permission, transfer endpoint not implemented here. |
| `collateral.records.upload_images` | Upload collateral images. | User can upload collateral images where enforced. |
| `collateral.records.upload_documents` | Upload collateral documents. | User can upload collateral documents where enforced. |
| `collateral.records.view_original_image` | View original collateral image. | Listed permission, separate backend endpoint not confirmed here. |
| `collateral.records.print` | Print collateral report. | Listed permission, print endpoint not confirmed here. |

Collateral calendar permissions:

| Permission | Description | AI Interpretation |
| ---------- | ----------- | ----------------- |
| `collateral.calendar.view` | View collateral/calendar events. | User can view collateral calendar if frontend supports it. |
| `collateral.calendar.create` | Create calendar event if supported. | Calendar event service is separate from collateral CRUD. |
| `collateral.calendar.update` | Edit calendar event if supported. | Calendar event service is separate from collateral CRUD. |
| `collateral.calendar.delete` | Delete calendar event if supported. | Calendar event service is separate from collateral CRUD. |

Implementation note:

The active `CollateralController` does not show method-level permission annotations. Access may be enforced through global security, frontend route permissions, or RBAC configuration. The AI should not promise role access unless role-permission assignment is confirmed.

## 9. Accounting Impact

Accounting Impact:

No direct journal entry is posted when collateral is created, updated, viewed, uploaded, or deleted.

Reason:

Collateral records document pledged security. They do not move cash, create loan principal, recognize income, recognize expenses, or change borrower balances.

Accounting distinction:

| Event | Accounting Entry |
| ----- | ---------------- |
| Create collateral | None |
| Update collateral status | None |
| Upload collateral image | None |
| Upload collateral document | None |
| Delete collateral | None |
| Loan disbursement | Accounting handled by Loan Disbursement module |
| Loan repayment | Accounting handled by Repayments module |
| Sale of repossessed collateral | Future Feature, not implemented here |

AI explanation:

If a user asks whether adding collateral changes the ledger, explain that collateral supports loan security and credit review. Accounting entries are created by financial transactions such as disbursements, repayments, fees, penalties, expenses, or journal entries.

## 10. API Documentation

Security:

All collateral endpoints are expected to use authenticated API access with `Authorization: Bearer <token>`.

Create Collateral with JSON:

```http
POST /api/collaterals
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "loanId": 1,
  "collateralTypeId": 1,
  "collateralName": "2020 Toyota Corolla",
  "estimatedValue": 15000000,
  "valuationDate": "2026-07-01",
  "conditionStatus": "Good",
  "description": "Vehicle in good condition, regularly serviced",
  "assetDetails": {
    "registrationNumber": "RAB123A",
    "engineNumber": "ENG23456",
    "chassisNumber": "CH98765",
    "model": "Toyota Corolla",
    "year": 2023,
    "colour": "White",
    "mileage": 35000
  }
}
```

Create Collateral with Files:

```http
POST /api/collaterals
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

| Field | Type | Required | Notes |
| ----- | ---- | -------- | ----- |
| `loanId` | Number | Yes | Existing loan ID. |
| `collateralTypeId` | Number | Yes | Existing collateral type ID. |
| `collateralName` | Text | Yes | Collateral name. |
| `estimatedValue` | Number | Yes | Must be greater than zero. |
| `valuationDate` | Date | Yes | Format accepted by Spring `LocalDate`, usually `YYYY-MM-DD`. |
| `conditionStatus` | Text | No | Free-text condition. |
| `description` | Text | No | Notes. |
| `assetDetails` | JSON text | No | Must be valid JSON. |
| `collateralImages` | File list | No | Image aliases are supported. |
| `documents` | File list | No | Document aliases are supported. |
| `documentNames` | Text list | No | Optional document display names. |
| `documentName` | Text | No | Shared or single document display name. |

Accepted image field aliases:

`collateralImages`, `collateralImage`, `collateralPhotos`, `collateralPhoto`, `images`, `image`, `photos`, `photo`.

Accepted document field aliases:

`documents`, `documentFiles`, `files`.

List Collaterals:

```http
GET /api/collaterals
Authorization: Bearer <token>
```

List Collaterals By Loan:

```http
GET /api/collaterals?loanId=1
Authorization: Bearer <token>
```

Get Collateral By ID:

```http
GET /api/collaterals/{id}
Authorization: Bearer <token>
```

Update Collateral with JSON:

```http
PUT /api/collaterals/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

Request:

```json
{
  "collateralTypeId": 1,
  "statusId": 4,
  "collateralName": "2020 Toyota Corolla",
  "estimatedValue": 14500000,
  "valuationDate": "2026-08-01",
  "conditionStatus": "Excellent",
  "description": "Updated valuation",
  "assetDetails": {
    "mileage": 36000
  }
}
```

Update Collateral with Files:

```http
PUT /api/collaterals/{id}
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Uses the same optional file aliases as multipart create. Only non-null fields are updated.

Delete Collateral:

```http
DELETE /api/collaterals/{id}
Authorization: Bearer <token>
```

Get Collateral Types:

```http
GET /api/collaterals/types
Authorization: Bearer <token>
```

Get Collateral Statuses:

```http
GET /api/collaterals/statuses
Authorization: Bearer <token>
```

Upload Collateral Document:

```http
POST /api/collaterals/{id}/documents
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

| Field | Type | Required | Notes |
| ----- | ---- | -------- | ----- |
| `file` | File | Yes | Supporting document. |
| `documentName` | Text | No | Display name. Defaults to original filename, then `Collateral Document`. |

Upload Collateral Image:

```http
POST /api/collaterals/{id}/images
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

Form fields:

| Field | Type | Required | Notes |
| ----- | ---- | -------- | ----- |
| `file` | File | Yes | Must be an image file. |

Get Collateral Images:

```http
GET /api/collaterals/{id}/images
Authorization: Bearer <token>
```

Delete Collateral Image:

```http
DELETE /api/collaterals/images/{imageId}
Authorization: Bearer <token>
```

Get Collateral Documents:

```http
GET /api/collaterals/{id}/documents
Authorization: Bearer <token>
```

Delete Collateral Document:

```http
DELETE /api/collaterals/documents/{documentId}
Authorization: Bearer <token>
```

Common success response shape:

```json
{
  "success": true,
  "message": "Collateral created successfully",
  "data": {
    "id": 1,
    "collateralNumber": "COL-000001",
    "loanId": 1,
    "loanNumber": "LN-2026-0001",
    "collateralTypeId": 1,
    "collateralTypeName": "Vehicle",
    "statusId": 1,
    "statusName": "PLEDGED",
    "collateralName": "2020 Toyota Corolla",
    "estimatedValue": 15000000,
    "valuationDate": "2026-07-01",
    "conditionStatus": "Good",
    "description": "Vehicle in good condition",
    "collateralImagePath": "/uploads/collaterals/1/images/example.jpg",
    "assetDetails": {
      "registrationNumber": "RAB123A"
    },
    "images": [],
    "documents": [],
    "createdBy": null,
    "createdAt": "2026-08-04T10:00:00",
    "updatedAt": "2026-08-04T10:00:00"
  }
}
```

## 11. AI Tool Mapping

AI tools should represent business capabilities, not database operations.

| Tool | Purpose | Inputs | Outputs | Use When |
| ---- | ------- | ------ | ------- | -------- |
| `createCollateral()` | Add collateral to a loan. | Loan, type, name, value, valuation date, optional details/files. | `CollateralResponse`. | User wants to pledge or register collateral. |
| `getLoanCollaterals()` | Retrieve collateral for a loan. | `loanId` or resolved loan number. | List of `CollateralResponse`. | User asks what collateral secures a loan. |
| `listCollaterals()` | Retrieve all collateral records. | Optional filters if future API supports them. | List of `CollateralResponse`. | User asks for collateral list. |
| `getCollateral()` | Retrieve one collateral with images/documents. | `collateralId`. | `CollateralResponse`. | User asks about a specific collateral. |
| `updateCollateral()` | Patch collateral details or status. | `collateralId`, changed fields. | Updated `CollateralResponse`. | User corrects value, condition, description, type, or status. |
| `deleteCollateral()` | Remove collateral and attachments. | `collateralId`. | Success/failure response. | User explicitly asks to delete collateral. |
| `getCollateralTypes()` | Fetch collateral type options. | None. | List of `CollateralTypeResponse`. | User needs type list or form options. |
| `getCollateralStatuses()` | Fetch collateral status options. | None. | List of `CollateralStatusResponse`. | User needs status list or wants to change status. |
| `uploadCollateralImage()` | Attach image to collateral. | `collateralId`, image file. | `CollateralImageResponse`. | User uploads collateral photo/image. |
| `uploadCollateralDocument()` | Attach document to collateral. | `collateralId`, file, optional document name. | `CollateralDocumentResponse`. | User uploads title, registration, or support document. |
| `explainCollateralCoverage()` | Explain collateral value compared with loan amount. | Loan summary and collateral list. | Plain-language explanation. | User asks whether collateral is enough. Must avoid claiming enforced policy unless implemented. |

Tool Call Rules:

- Use `getCollateralTypes()` before create if the user gives a type name but not a type ID.
- Use `getCollateralStatuses()` before status update if the user gives a status name but not a status ID.
- Use `createCollateral()` only when required fields are available: loan, collateral type, collateral name, estimated value, valuation date.
- Use multipart create/update when files are included.
- Use JSON create/update when no files are included.
- Use `uploadCollateralImage()` for images after collateral creation.
- Use `uploadCollateralDocument()` for supporting documents after collateral creation.
- Use `deleteCollateral()` only after the user clearly confirms deletion intent.

## 12. Navigation

Known frontend routes from `permissions-matrix.md`:

| Screen | Route | Purpose |
| ------ | ----- | ------- |
| Collateral List | `/dashboard/collaterals` | View collateral records. |
| Add Collateral | `/dashboard/add-collateral` | Create collateral record. |
| Collateral Calendar | `/dashboard/calendar` | View collateral/calendar events if supported by frontend. |

Related navigation:

| Screen | Route Pattern | Purpose |
| ------ | ------------- | ------- |
| Loan Details | `/dashboard/loans/:loanId` | View loan context and collateral tab where frontend supports it. |

Navigation Context:

| If User Says | AI Should Navigate To |
| ------------ | --------------------- |
| `Open collateral` | `/dashboard/collaterals` |
| `Add collateral` | `/dashboard/add-collateral` |
| `Open collateral calendar` | `/dashboard/calendar` |
| `Show collateral for this loan` | Loan details collateral tab or collateral list filtered by loan, depending on frontend support. |

## 13. Example User Questions

1. How do I add collateral?
2. What collateral secures this loan?
3. Show collateral for loan 1.
4. Show all collateral records.
5. Add a vehicle as collateral.
6. Add land collateral.
7. What collateral types exist?
8. What collateral statuses exist?
9. What fields are required to create collateral?
10. Is estimated value required?
11. Why must estimated value be greater than zero?
12. Is valuation date required?
13. What is asset details?
14. How do I store vehicle registration number?
15. How do I store land title number?
16. Can I upload collateral images?
17. How many collateral images can I upload?
18. Why did image upload fail?
19. Can I upload a PDF collateral document?
20. Does collateral document need a type?
21. Can I delete collateral documents?
22. Can I delete collateral images?
23. What happens when I delete collateral?
24. Does deleting collateral delete files too?
25. Can collateral be transferred to another loan?
26. Can I update collateral status?
27. What does PLEDGED mean?
28. What does WITH_BORROWER mean?
29. What does RETURNED mean?
30. What does REPOSSESSED mean?
31. Is collateral required before approval?
32. Does the system enforce collateral coverage ratio?
33. Does collateral post accounting entries?
34. Does repossessed collateral create accounting?
35. Can I update estimated value?
36. Can I update valuation date?
37. Can I update collateral type?
38. Can I change the loan attached to collateral?
39. Why did collateral creation fail with Loan not found?
40. Why did collateral creation fail with Collateral type not found?
41. Why did update fail with Collateral status not found?
42. Why did create fail with Default collateral status not found?
43. Why did asset details fail?
44. What content type should I use with images?
45. Should I use JSON or form data?
46. What is collateral number?
47. Who generates collateral number?
48. Can users enter collateral number manually?
49. What is the primary image path?
50. Why is primary image path empty?
51. How do I preview collateral documents?
52. Which permissions are needed to upload collateral images?
53. Which permissions are needed to upload collateral documents?
54. Which permissions are needed to delete collateral?
55. What is collateral calendar?
56. Can collateral create calendar events?
57. Can collateral be sold?
58. Is auction workflow implemented?
59. Can collateral be released?
60. Summarize this collateral.

## 14. AI Reasoning Guide

AI Explanation Rules:

If user asks:

`Show collateral for this loan.`

AI should:

1. Resolve the loan ID from context or loan number.
2. Call `getLoanCollaterals(loanId)`.
3. Return collateral name, type, status, estimated value, valuation date, condition, and attachment counts when available.
4. Mention if no collateral exists.

If user asks:

`Add collateral.`

AI should:

1. Ask for the loan if not known.
2. Ask for collateral type, name, estimated value, and valuation date.
3. Ask optional condition, description, and asset details.
4. Use multipart request if files are included; otherwise use JSON request.
5. Return the created collateral summary.

If user asks:

`Why did collateral creation fail?`

AI should:

1. Check missing required fields.
2. Check value is greater than zero.
3. Check loan and type exist.
4. Check `assetDetails` is valid JSON for multipart requests.
5. Explain the exact backend error if available.

If user asks:

`Can I upload more photos?`

AI should:

1. Retrieve current image count if a tool exists.
2. Explain the five-image maximum.
3. If already at five, advise deleting an old image before uploading a new one.

If user asks:

`Does collateral affect accounting?`

AI should:

1. Explain that collateral CRUD has no direct accounting impact.
2. Explain that it supports loan security and recovery documentation.
3. Mention that sale or repossession accounting is a future workflow unless implemented elsewhere.

If user asks:

`Is collateral enough for this loan?`

AI should:

1. Retrieve loan amount or outstanding balance.
2. Retrieve collateral estimated values.
3. Compare total collateral estimated value with loan amount or balance.
4. Clearly state that this is an interpretation, not an enforced backend approval rule unless a policy is implemented.

AI Response Templates:

Collateral Summary:

```text
Collateral Summary

Collateral Number: {collateralNumber}
Name: {collateralName}
Loan: {loanNumber}
Type: {collateralTypeName}
Status: {statusName}
Estimated Value: {estimatedValue}
Valuation Date: {valuationDate}
Condition: {conditionStatus or "Not recorded"}
Description: {description or "Not recorded"}
Images: {imageCount}
Documents: {documentCount}
```

Loan Collateral List:

```text
Collateral for {loanNumber}

1. {collateralName}
   Type: {collateralTypeName}
   Status: {statusName}
   Estimated Value: {estimatedValue}
   Valuation Date: {valuationDate}
```

Missing Create Data:

```text
I need these required fields before creating collateral:

- Loan
- Collateral type
- Collateral name
- Estimated value greater than 0
- Valuation date
```

Collateral Error Explanation:

```text
The collateral could not be saved because {errorMessage}.

What to check:
- The loan exists.
- The collateral type exists.
- Estimated value is greater than 0.
- Valuation date is provided.
- assetDetails is valid JSON when using multipart form data.
```

Dataset Generation Pattern:

User:

`Add a Toyota Corolla worth 15,000,000 as collateral for loan LN-2026-0001.`

AI Reasoning:

```text
Resolve loan number
Resolve collateral type Vehicle
Ask for valuation date if missing
Create collateral
Return collateral summary
```

User:

`Why can't I upload this collateral image?`

AI Reasoning:

```text
Check file exists and is not empty
Check MIME type starts with image/
Check collateral has fewer than 5 images
Return exact issue
```

## 15. Related Modules

| Module | Relationship |
| ------ | ------------ |
| Loan Applications | Collateral can support credit review during application processing. |
| Loan Approval | Collateral may influence approval decisions, but enforcement is not implemented in this collateral service. |
| Loan Disbursement | Collateral does not post disbursement entries and does not directly change disbursement logic. |
| Repayments | Repayments may eventually trigger release business decisions, but release workflow is not implemented here. |
| Guarantors | Both collateral and guarantors support loan risk mitigation. |
| Loan Files | Loan files are separate; collateral documents are attached directly to collateral records. |
| Collections | Collateral status values include repossession and auction states useful for collections. |
| Accounting | Collateral CRUD has no direct accounting impact. |
| User Roles | Permissions define who may view, create, update, delete, upload, print, or access collateral calendar. |

Relationship to Other Risk Support:

```text
Collateral
Supports repayment assurance through pledged assets.

Guarantor
Supports repayment assurance through a person.

Loan Files
Stores broader loan documentation.
```

## 16. Keywords

Primary keywords:

collateral, loan collateral, pledged asset, loan security, security asset, collateral record, collateral type, collateral status, estimated value, valuation date, collateral image, collateral document, collateral photo, title document, registration document.

Synonyms:

| System Term | User Synonyms |
| ----------- | ------------- |
| Collateral | Security, pledged asset, asset security, loan security, guarantee asset |
| Collateral type | Asset type, security type, pledge type |
| Estimated value | Valuation, asset value, collateral value, assessed value |
| Valuation date | Assessment date, value date, appraisal date |
| Collateral status | Asset status, security status, collateral condition |
| PLEDGED | Securing loan, committed, pledged to loan |
| WITH_BORROWER | Held by borrower, borrower keeps asset |
| DEPOSITED_IN_BRANCH | Held by institution, deposited, stored at branch |
| RETURNED | Released, given back, returned to borrower |
| REPOSSESSED | Taken back, recovered, seized |
| UNDER_AUCTION | Auctioning, being sold, liquidation |
| SOLD | Sold collateral, disposed asset |
| LOST | Missing, lost asset |
| Collateral image | Photo, picture, image, asset photo |
| Collateral document | Title, registration, certificate, attachment, proof |

Search phrases:

- add collateral
- loan security
- pledged asset
- collateral value
- collateral valuation
- collateral types
- collateral statuses
- collateral image upload
- collateral document upload
- collateral not found
- collateral type not found
- collateral status not found
- maximum collateral images
- asset details JSON
- delete collateral document
- delete collateral image
- collateral accounting impact

## 17. FAQs

Q: What is collateral?

A: Collateral is an asset pledged as security for a loan.

Q: What fields are required to create collateral?

A: `loanId`, `collateralTypeId`, `collateralName`, `estimatedValue`, and `valuationDate`.

Q: What status is assigned when collateral is created?

A: The backend assigns the default status `PLEDGED`.

Q: Who generates the collateral number?

A: The backend generates it through the number sequence service.

Q: Can users enter collateral number manually?

A: Not through the create DTO. It is generated by the backend.

Q: Can collateral be created with files?

A: Yes. The same create endpoint supports multipart form data with image and document fields.

Q: Can collateral be created without files?

A: Yes. Use JSON create when no files are included.

Q: How many images can collateral have?

A: A maximum of five images.

Q: Are documents limited to five?

A: No five-document limit is implemented in the active service.

Q: Must document type be provided?

A: No. The backend stores document name and file metadata, but not a document type.

Q: Does collateral create accounting entries?

A: No. Collateral CRUD does not post journal entries.

Q: Can collateral be transferred to another loan?

A: Not through the active Spring collateral service.

Q: Can collateral status be updated?

A: Yes. Send an existing `statusId` in update request.

Q: Does the backend enforce status transition order?

A: No. Status can be changed to any existing status through update.

Q: Can collateral be deleted?

A: Yes. Deletion removes stored image/document files, child rows, and the collateral record.

Q: Why did upload fail with `Collateral image must be an image file`?

A: The uploaded file MIME type did not start with `image/`.

Q: Why did create fail with `assetDetails must be valid JSON`?

A: The multipart `assetDetails` form field was not valid JSON text.

## 18. Common Errors

Error:

`Collateral request is required`

Cause:

The request body was null.

Resolution:

Send a valid JSON body or multipart form fields.

Error:

`Loan is required`

Cause:

The create request did not include `loanId`.

Resolution:

Select or resolve the loan before creating collateral.

Error:

`Collateral type is required`

Cause:

The create request did not include `collateralTypeId`.

Resolution:

Fetch collateral types and select one.

Error:

`Collateral name is required`

Cause:

The create request has a missing or blank collateral name.

Resolution:

Provide a clear collateral name.

Error:

`Estimated value must be greater than 0`

Cause:

Estimated value is missing, zero, or negative.

Resolution:

Enter a positive estimated value.

Error:

`Valuation date is required`

Cause:

The create request did not include valuation date.

Resolution:

Provide the valuation date.

Error:

`Loan not found`

Cause:

The provided `loanId` does not exist.

Resolution:

Verify the loan ID or search by loan number.

Error:

`Collateral type not found`

Cause:

The provided collateral type ID does not exist.

Resolution:

Fetch collateral types and use a valid ID.

Error:

`Collateral status not found`

Cause:

The provided status ID does not exist.

Resolution:

Fetch collateral statuses and use a valid ID.

Error:

`Default collateral status not found`

Cause:

The seeded `PLEDGED` status is missing.

Resolution:

Run or verify collateral status seeding.

Error:

`Unable to generate a unique collateral number`

Cause:

The number sequence produced repeated collisions.

Resolution:

Check number sequence configuration and existing collateral numbers.

Error:

`Collateral image must be an image file`

Cause:

The uploaded image file has a non-image MIME type.

Resolution:

Upload a valid image file.

Error:

`A collateral can have a maximum of 5 images`

Cause:

The upload would exceed five images on the collateral.

Resolution:

Delete an existing image before uploading another.

Error:

`File is required`

Cause:

Document upload received an empty or missing file.

Resolution:

Attach a non-empty file using form field `file`.

Error:

`assetDetails must be valid JSON`

Cause:

Multipart `assetDetails` field could not be parsed as JSON.

Resolution:

Send valid JSON text.

## 19. Developer Notes

Implementation Notes:

- `CollateralController` exposes both JSON and multipart create/update endpoints on the same URI differentiated by `Content-Type`.
- Multipart create/update accepts multiple aliases for image and document file fields.
- `parseAssetDetails()` parses multipart `assetDetails` text into a map and rejects invalid JSON.
- `createCollateralEntity()` validates required fields, verifies loan/type, loads status `PLEDGED`, generates a number, saves collateral, then saves images/documents.
- `generateCollateralNumber()` uses `NumberSequenceService.COLLATERAL_SEQUENCE` and retries up to five times if a generated number already exists.
- `saveImages()` filters empty files, checks the five-image limit, verifies image MIME type, stores files under `collaterals/{collateralId}/images`, and persists image metadata.
- `uploadImage()` sets `collateralImagePath` to the uploaded image path if no primary image path exists.
- During create, if images are supplied, the first saved image becomes `collateralImagePath`.
- During multipart update, the first uploaded image becomes `collateralImagePath` only if the collateral does not already have a primary image path.
- `saveDocuments()` stores files under `collaterals/{collateralId}` and resolves document names from provided names, original file name, or `Collateral Document`.
- `mapWithDocuments()` includes images and documents in the response for single collateral lookup and update.
- `getCollateralsByLoanId()` verifies loan existence and returns records ordered by `createdAt` descending.
- `deleteCollateral()` deletes stored attachment files before deleting image/document rows and the collateral record.
- `createdBy`, `uploadedBy`, and file uploader fields are present but not populated by the current service.

Business Events:

```text
Collateral Created

↓

Collateral Viewed

↓

Collateral Updated

↓

Collateral Image Uploaded

↓

Collateral Document Uploaded

↓

Collateral Image Deleted

↓

Collateral Document Deleted

↓

Collateral Deleted
```

Business Event Confidence:

| Event | Confidence | Reason |
| ----- | ---------- | ------ |
| Collateral Created | High | Implemented by `POST /api/collaterals`. |
| Collateral Viewed/List | High | Implemented by `GET /api/collaterals` and `GET /api/collaterals/{id}`. |
| Collateral Updated | High | Implemented by `PUT /api/collaterals/{id}`. |
| Collateral Deleted | High | Implemented by `DELETE /api/collaterals/{id}`. |
| Image Uploaded | High | Implemented by `POST /api/collaterals/{id}/images`. |
| Image Deleted | High | Implemented by `DELETE /api/collaterals/images/{imageId}`. |
| Document Uploaded | High | Implemented by `POST /api/collaterals/{id}/documents`. |
| Document Deleted | High | Implemented by `DELETE /api/collaterals/documents/{documentId}`. |
| Collateral Transferred | Low | Permission exists, endpoint not implemented here. |
| Collateral Valuation Approved | Low | Not implemented in active collateral service. |
| Collateral Sold Accounting Posted | Low | Not implemented in active collateral service. |

AI service boundary:

The AI should call collateral tools backed by `CollateralService` and API endpoints. It should not infer hidden collateral approval, transfer, release, sale, or accounting workflows from older non-Spring files unless those behaviors are implemented in the active Spring Boot service.

Sample Record:

```json
{
  "id": 1,
  "collateralNumber": "COL-000001",
  "loanId": 3,
  "loanNumber": "LN-2026-0003",
  "collateralTypeId": 1,
  "collateralTypeName": "Vehicle",
  "statusId": 1,
  "statusName": "PLEDGED",
  "collateralName": "2020 Toyota Corolla",
  "estimatedValue": 15000000,
  "valuationDate": "2026-07-01",
  "conditionStatus": "Good",
  "description": "Vehicle in good condition, regularly serviced",
  "collateralImagePath": "/uploads/collaterals/1/images/example.jpg",
  "assetDetails": {
    "registrationNumber": "RAB123A",
    "engineNumber": "ENG23456",
    "chassisNumber": "CH98765",
    "model": "Toyota Corolla",
    "year": 2023,
    "colour": "White",
    "mileage": 35000
  },
  "images": [],
  "documents": [],
  "createdBy": null,
  "createdAt": "2026-08-04T10:00:00",
  "updatedAt": "2026-08-04T10:00:00"
}
```

AI data quality guidance:

- Prefer showing `collateralNumber` and `loanNumber` in summaries.
- Do not call collateral value a forced recovery value; it is only an estimate.
- If `assetDetails` is missing, say asset-specific details are not recorded.
- If user asks about legal ownership, do not infer owner unless ownership fields exist in `assetDetails`.
- If user asks whether collateral is enough, compare values but state that backend policy enforcement is not implemented here.
- If user asks for release, transfer, repossession, auction, or sale workflow, identify the current status fields and clearly mark workflow automation as not implemented in this module.

## 20. Future Improvements

Future Feature:

Collateral valuation approval workflow.

Future Feature:

Collateral coverage ratio rules by loan product.

Future Feature:

Collateral requirement enforcement before approval or disbursement.

Future Feature:

Collateral transfer endpoint for moving collateral to another loan.

Future Feature:

Collateral release workflow after loan closure.

Future Feature:

Repossession workflow with approvals, notes, and collection actions.

Future Feature:

Auction workflow and sale tracking.

Future Feature:

Accounting integration for repossessed collateral sale proceeds.

Future Feature:

Collateral calendar automation for valuation expiry, insurance expiry, registration renewal, and inspection dates.

Future Feature:

Document type, expiry date, verification status, and reviewer tracking for collateral documents.

Future Feature:

Primary image selection and replacement endpoint.

Future Feature:

Collateral owner details as structured fields instead of optional JSON.

Future Feature:

Collateral search by collateral number, loan number, borrower, type, status, and value range.
