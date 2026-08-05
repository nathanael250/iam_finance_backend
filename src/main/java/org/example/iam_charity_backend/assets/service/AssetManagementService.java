package org.example.iam_charity_backend.assets.service;

import org.example.iam_charity_backend.assets.dto.request.*;
import org.example.iam_charity_backend.assets.dto.response.*;
import org.example.iam_charity_backend.assets.entity.AssetAttachment.AttachmentType;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface AssetManagementService {
    List<AssetTypeResponse> getAssetTypes(Boolean active);
    AssetTypeResponse createAssetType(AssetTypeRequest request);
    AssetTypeResponse updateAssetType(Long id, AssetTypeRequest request);
    void deleteAssetType(Long id);

    List<AssetSubtypeResponse> getAssetSubtypes(Long assetTypeId, Boolean active);
    AssetSubtypeResponse createAssetSubtype(AssetSubtypeRequest request);
    AssetSubtypeResponse updateAssetSubtype(Long id, AssetSubtypeRequest request);
    void deleteAssetSubtype(Long id);

    List<AssetCategoryResponse> getAssetCategories(Boolean active);
    AssetCategoryResponse createAssetCategory(AssetCategoryRequest request);
    AssetCategoryResponse updateAssetCategory(Long id, AssetCategoryRequest request);
    void deleteAssetCategory(Long id);

    List<AssetLookupResponse> getDepreciationMethods(Boolean active);
    List<AssetLookupResponse> getAssetStatuses(Boolean active);
    List<AssetLookupResponse> getAssetConditions(Boolean active);
    List<AssetLookupResponse> getAcquisitionTypes(Boolean active);

    List<AssetResponse> getAssets(Long branchId, Long assetCategoryId, Long assetStatusId, Boolean capitalized);
    AssetResponse getAssetById(Long id);
    AssetResponse createAsset(CreateAssetRequest request);
    AssetResponse updateAsset(Long id, UpdateAssetRequest request);
    void deleteAsset(Long id);

    AssetDisposalPreviewResponse previewAssetDisposal(Long assetId, DisposeAssetRequest request);
    AssetDisposalResponse disposeAsset(Long assetId, DisposeAssetRequest request);
    AssetVerificationResponse verifyAsset(Long assetId, VerifyAssetRequest request);
    AssetTransferResponse transferAsset(Long assetId, TransferAssetRequest request);
    AssetMaintenanceResponse addMaintenance(Long assetId, CreateAssetMaintenanceRequest request);

    AssetAttachmentResponse uploadAttachment(Long assetId, AttachmentType fileType, Long uploadedById, MultipartFile file) throws IOException;
    List<AssetAttachmentResponse> getAttachments(Long assetId);
    List<AssetVerificationResponse> getVerifications(Long assetId);
    List<AssetTransferResponse> getTransfers(Long assetId);
    List<AssetMaintenanceResponse> getMaintenance(Long assetId);

    AssetRegisterReportResponse getAssetRegisterReport(LocalDate asOfDate, Long categoryId, String departmentName, String status, String condition, String assignedTo);
    List<CapitalizedAssetReportResponse> getCapitalizedAssetsReport();
    List<DepreciationScheduleReportResponse> getDepreciationScheduleReport(LocalDate fromDate, LocalDate toDate);
    List<DisposedAssetReportResponse> getDisposedAssetsReport();
}
