package org.example.iam_charity_backend.assets.controller;

import org.example.iam_charity_backend.assets.dto.request.*;
import org.example.iam_charity_backend.assets.dto.response.*;
import org.example.iam_charity_backend.assets.entity.AssetAttachment.AttachmentType;
import org.example.iam_charity_backend.assets.service.AssetManagementService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {
    private final AssetManagementService service;

    public AssetController(AssetManagementService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AssetResponse>>> getAssets(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Long assetCategoryId,
            @RequestParam(required = false) Long assetStatusId,
            @RequestParam(required = false) Boolean capitalized
    ) {
        return ResponseEntity.ok(ApiResponse.success("Assets retrieved successfully", service.getAssets(branchId, assetCategoryId, assetStatusId, capitalized)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssetResponse>> getAsset(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Asset retrieved successfully", service.getAssetById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AssetResponse>> createAsset(@RequestBody CreateAssetRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset created successfully", service.createAsset(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssetResponse>> updateAsset(@PathVariable Long id, @RequestBody UpdateAssetRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset updated successfully", service.updateAsset(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAsset(@PathVariable Long id) {
        service.deleteAsset(id);
        return ResponseEntity.ok(ApiResponse.success("Asset deleted successfully", null));
    }

    @PostMapping("/{id}/dispose")
    public ResponseEntity<ApiResponse<AssetDisposalResponse>> disposeAsset(@PathVariable Long id, @RequestBody DisposeAssetRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset disposed successfully", service.disposeAsset(id, request)));
    }

    @PostMapping("/{id}/dispose/preview")
    public ResponseEntity<ApiResponse<AssetDisposalPreviewResponse>> previewAssetDisposal(@PathVariable Long id, @RequestBody DisposeAssetRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset disposal preview generated successfully", service.previewAssetDisposal(id, request)));
    }

    @PostMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<AssetVerificationResponse>> verifyAsset(@PathVariable Long id, @RequestBody VerifyAssetRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset verified successfully", service.verifyAsset(id, request)));
    }

    @GetMapping("/{id}/verifications")
    public ResponseEntity<ApiResponse<List<AssetVerificationResponse>>> getVerifications(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Asset verifications retrieved successfully", service.getVerifications(id)));
    }

    @PostMapping("/{id}/transfer")
    public ResponseEntity<ApiResponse<AssetTransferResponse>> transferAsset(@PathVariable Long id, @RequestBody TransferAssetRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset transferred successfully", service.transferAsset(id, request)));
    }

    @GetMapping("/{id}/transfers")
    public ResponseEntity<ApiResponse<List<AssetTransferResponse>>> getTransfers(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Asset transfers retrieved successfully", service.getTransfers(id)));
    }

    @PostMapping("/{id}/maintenance")
    public ResponseEntity<ApiResponse<AssetMaintenanceResponse>> addMaintenance(@PathVariable Long id, @RequestBody CreateAssetMaintenanceRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset maintenance added successfully", service.addMaintenance(id, request)));
    }

    @GetMapping("/{id}/maintenance")
    public ResponseEntity<ApiResponse<List<AssetMaintenanceResponse>>> getMaintenance(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Asset maintenance retrieved successfully", service.getMaintenance(id)));
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<ApiResponse<AssetAttachmentResponse>> uploadAttachment(
            @PathVariable Long id,
            @RequestParam(required = false) AttachmentType fileType,
            @RequestParam(required = false) Long uploadedById,
            @RequestParam MultipartFile file
    ) throws IOException {
        return ResponseEntity.ok(ApiResponse.success("Asset attachment uploaded successfully", service.uploadAttachment(id, fileType, uploadedById, file)));
    }

    @GetMapping("/{id}/attachments")
    public ResponseEntity<ApiResponse<List<AssetAttachmentResponse>>> getAttachments(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Asset attachments retrieved successfully", service.getAttachments(id)));
    }

    @GetMapping("/reports/register")
    public ResponseEntity<ApiResponse<AssetRegisterReportResponse>> getAssetRegisterReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) String assignedTo
    ) {
        return ResponseEntity.ok(ApiResponse.success("Asset register report retrieved successfully", service.getAssetRegisterReport(asOfDate, categoryId, departmentName, status, condition, assignedTo)));
    }

    @GetMapping("/reports/capitalized")
    public ResponseEntity<ApiResponse<List<CapitalizedAssetReportResponse>>> getCapitalizedAssetsReport() {
        return ResponseEntity.ok(ApiResponse.success("Capitalized assets report retrieved successfully", service.getCapitalizedAssetsReport()));
    }

    @GetMapping("/reports/depreciation-schedule")
    public ResponseEntity<ApiResponse<List<DepreciationScheduleReportResponse>>> getDepreciationScheduleReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        return ResponseEntity.ok(ApiResponse.success("Depreciation schedule report retrieved successfully", service.getDepreciationScheduleReport(fromDate, toDate)));
    }

    @GetMapping("/reports/disposed")
    public ResponseEntity<ApiResponse<List<DisposedAssetReportResponse>>> getDisposedAssetsReport() {
        return ResponseEntity.ok(ApiResponse.success("Disposed assets report retrieved successfully", service.getDisposedAssetsReport()));
    }
}
