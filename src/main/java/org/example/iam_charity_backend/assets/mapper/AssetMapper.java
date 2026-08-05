package org.example.iam_charity_backend.assets.mapper;

import org.example.iam_charity_backend.assets.dto.response.*;
import org.example.iam_charity_backend.assets.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AssetMapper {

    public AssetTypeResponse toTypeResponse(AssetType type) {
        AssetTypeResponse response = new AssetTypeResponse();
        response.setId(type.getId());
        response.setName(type.getName());
        response.setDescription(type.getDescription());
        response.setActive(type.getActive());
        response.setCreatedAt(type.getCreatedAt());
        return response;
    }

    public AssetSubtypeResponse toSubtypeResponse(AssetSubtype subtype) {
        AssetSubtypeResponse response = new AssetSubtypeResponse();
        response.setId(subtype.getId());
        response.setAssetTypeId(subtype.getAssetType().getId());
        response.setAssetTypeName(subtype.getAssetType().getName());
        response.setName(subtype.getName());
        response.setDescription(subtype.getDescription());
        response.setActive(subtype.getActive());
        response.setCreatedAt(subtype.getCreatedAt());
        return response;
    }

    public AssetLookupResponse toLookupResponse(DepreciationMethod lookup) {
        AssetLookupResponse response = new AssetLookupResponse();
        response.setId(lookup.getId());
        response.setName(lookup.getName());
        response.setDescription(lookup.getDescription());
        response.setActive(lookup.getActive());
        return response;
    }

    public AssetLookupResponse toLookupResponse(AssetStatus lookup) {
        AssetLookupResponse response = new AssetLookupResponse();
        response.setId(lookup.getId());
        response.setName(lookup.getName());
        response.setDescription(lookup.getDescription());
        response.setActive(lookup.getActive());
        return response;
    }

    public AssetLookupResponse toLookupResponse(AssetCondition lookup) {
        AssetLookupResponse response = new AssetLookupResponse();
        response.setId(lookup.getId());
        response.setName(lookup.getName());
        response.setDescription(lookup.getDescription());
        response.setActive(lookup.getActive());
        return response;
    }

    public AssetLookupResponse toLookupResponse(AcquisitionType lookup) {
        AssetLookupResponse response = new AssetLookupResponse();
        response.setId(lookup.getId());
        response.setName(lookup.getName());
        response.setDescription(lookup.getDescription());
        response.setActive(lookup.getActive());
        return response;
    }

    public AssetCategoryResponse toCategoryResponse(AssetCategory category) {
        AssetCategoryResponse response = new AssetCategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setAssetAccountId(category.getAssetAccount().getId());
        response.setAssetAccountName(category.getAssetAccount().getName());
        if (category.getAccumulatedDepreciationAccount() != null) {
            response.setAccumulatedDepreciationAccountId(category.getAccumulatedDepreciationAccount().getId());
            response.setAccumulatedDepreciationAccountName(category.getAccumulatedDepreciationAccount().getName());
        }
        if (category.getDepreciationExpenseAccount() != null) {
            response.setDepreciationExpenseAccountId(category.getDepreciationExpenseAccount().getId());
            response.setDepreciationExpenseAccountName(category.getDepreciationExpenseAccount().getName());
        }
        if (category.getDisposalGainLossAccount() != null) {
            response.setDisposalGainLossAccountId(category.getDisposalGainLossAccount().getId());
            response.setDisposalGainLossAccountName(category.getDisposalGainLossAccount().getName());
        }
        response.setDepreciationMethodId(category.getDepreciationMethod().getId());
        response.setDepreciationMethodName(category.getDepreciationMethod().getName());
        response.setUsefulLifeMonths(category.getUsefulLifeMonths());
        response.setDefaultSalvagePercentage(category.getDefaultSalvagePercentage());
        response.setActive(category.getActive());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());
        return response;
    }

    public AssetResponse toAssetResponse(Asset asset, BigDecimal currentBookValue, BigDecimal accumulatedDepreciation) {
        AssetResponse response = new AssetResponse();
        response.setId(asset.getId());
        response.setAssetNumber(asset.getAssetNumber());
        response.setAssetName(asset.getAssetName());
        response.setAssetCategoryId(asset.getAssetCategory().getId());
        response.setAssetCategoryName(asset.getAssetCategory().getName());
        response.setBranchId(asset.getBranch().getId());
        response.setBranchName(asset.getBranch().getName());
        if (asset.getVendor() != null) {
            response.setVendorId(asset.getVendor().getId());
            response.setVendorName(vendorName(asset));
        }
        response.setBrand(asset.getBrand());
        response.setModel(asset.getModel());
        response.setCapitalized(asset.getCapitalized());
        response.setAcquisitionTypeId(asset.getAcquisitionType().getId());
        response.setAcquisitionTypeName(asset.getAcquisitionType().getName());
        response.setAcquisitionDate(asset.getAcquisitionDate());
        response.setAcquisitionValue(asset.getAcquisitionValue());
        response.setOpeningAccumulatedDepreciation(asset.getOpeningAccumulatedDepreciation());
        if (asset.getOffsetAccount() != null) {
            response.setOffsetAccountId(asset.getOffsetAccount().getId());
            response.setOffsetAccountName(asset.getOffsetAccount().getName());
        }
        response.setAcquisitionJournalEntryId(asset.getAcquisitionJournalEntryId());
        response.setDepreciationMethodId(asset.getDepreciationMethod().getId());
        response.setDepreciationMethodName(asset.getDepreciationMethod().getName());
        response.setInServiceDate(asset.getInServiceDate());
        response.setUsefulLifeMonths(asset.getUsefulLifeMonths());
        response.setSalvageValue(asset.getSalvageValue());
        response.setAssetStatusId(asset.getAssetStatus().getId());
        response.setAssetStatusName(asset.getAssetStatus().getName());
        response.setDepartment(asset.getDepartment());
        response.setLocation(asset.getLocation());
        response.setCustodian(asset.getCustodian());
        response.setCurrentBookValue(currentBookValue);
        response.setAccumulatedDepreciation(accumulatedDepreciation);
        response.setSerialNumber(asset.getSerialNumber());
        response.setAssetTag(asset.getAssetTag());
        response.setDescription(asset.getDescription());
        response.setAssignedTo(asset.getAssignedTo());
        if (asset.getCondition() != null) {
            response.setAssetConditionId(asset.getCondition().getId());
            response.setAssetConditionName(asset.getCondition().getName());
        }
        if (asset.getCreatedBy() != null) {
            response.setCreatedById(asset.getCreatedBy().getId());
            response.setCreatedByName(asset.getCreatedBy().getName());
        }
        response.setCreatedAt(asset.getCreatedAt());
        response.setUpdatedAt(asset.getUpdatedAt());
        return response;
    }

    public AssetBookValueResponse toBookValueResponse(AssetBookValue value) {
        AssetBookValueResponse response = new AssetBookValueResponse();
        response.setId(value.getId());
        response.setBookDate(value.getBookDate());
        response.setBookValue(value.getBookValue());
        return response;
    }

    public AssetAttachmentResponse toAttachmentResponse(AssetAttachment attachment) {
        AssetAttachmentResponse response = new AssetAttachmentResponse();
        response.setId(attachment.getId());
        response.setFileName(attachment.getFileName());
        response.setFileUrl(attachment.getFileUrl());
        response.setFileType(attachment.getFileType());
        if (attachment.getUploadedBy() != null) {
            response.setUploadedById(attachment.getUploadedBy().getId());
            response.setUploadedByName(attachment.getUploadedBy().getName());
        }
        response.setUploadedAt(attachment.getCreatedAt());
        return response;
    }

    public AssetDisposalResponse toDisposalResponse(AssetDisposal disposal) {
        AssetDisposalResponse response = new AssetDisposalResponse();
        response.setId(disposal.getId());
        response.setAssetId(disposal.getAsset().getId());
        response.setDisposalDate(disposal.getDisposalDate());
        response.setDisposalAmount(disposal.getSaleAmount());
        if (disposal.getProceedsAccount() != null) {
            response.setDestinationAccountId(disposal.getProceedsAccount().getId());
            response.setDestinationAccountName(disposal.getProceedsAccount().getName());
        }
        response.setGainAmount(disposal.getGainAmount());
        response.setLossAmount(disposal.getLossAmount());
        response.setGainLoss(disposal.getGainAmount().subtract(disposal.getLossAmount()));
        response.setJournalEntryId(disposal.getJournalEntryId());
        response.setRemarks(disposal.getNotes());
        return response;
    }

    public AssetVerificationResponse toVerificationResponse(AssetVerification verification) {
        AssetVerificationResponse response = new AssetVerificationResponse();
        response.setId(verification.getId());
        response.setVerificationDate(verification.getVerificationDate());
        if (verification.getVerifiedBy() != null) {
            response.setVerifiedById(verification.getVerifiedBy().getId());
            response.setVerifiedByName(verification.getVerifiedBy().getName());
        }
        if (verification.getCondition() != null) {
            response.setConditionId(verification.getCondition().getId());
            response.setConditionName(verification.getCondition().getName());
        }
        response.setRemarks(verification.getRemarks());
        return response;
    }

    public AssetTransferResponse toTransferResponse(AssetTransfer transfer) {
        AssetTransferResponse response = new AssetTransferResponse();
        response.setId(transfer.getId());
        if (transfer.getFromBranch() != null) {
            response.setFromBranchId(transfer.getFromBranch().getId());
            response.setFromBranchName(transfer.getFromBranch().getName());
        }
        if (transfer.getToBranch() != null) {
            response.setToBranchId(transfer.getToBranch().getId());
            response.setToBranchName(transfer.getToBranch().getName());
        }
        response.setFromDepartment(transfer.getFromDepartment());
        response.setToDepartment(transfer.getToDepartment());
        response.setFromLocation(transfer.getFromLocation());
        response.setToLocation(transfer.getToLocation());
        response.setFromCustodian(transfer.getFromCustodian());
        response.setToCustodian(transfer.getToCustodian());
        response.setTransferDate(transfer.getTransferDate());
        if (transfer.getTransferredBy() != null) {
            response.setTransferredById(transfer.getTransferredBy().getId());
            response.setTransferredByName(transfer.getTransferredBy().getName());
        }
        response.setRemarks(transfer.getRemarks());
        return response;
    }

    public AssetMaintenanceResponse toMaintenanceResponse(AssetMaintenance maintenance) {
        AssetMaintenanceResponse response = new AssetMaintenanceResponse();
        response.setId(maintenance.getId());
        response.setMaintenanceDate(maintenance.getMaintenanceDate());
        response.setMaintenanceType(maintenance.getMaintenanceType());
        if (maintenance.getVendor() != null) {
            response.setVendorId(maintenance.getVendor().getId());
            response.setVendorName(maintenance.getVendor().getCompanyName());
        }
        response.setCost(maintenance.getCost());
        response.setDescription(maintenance.getDescription());
        response.setNextMaintenanceDate(maintenance.getNextMaintenanceDate());
        return response;
    }

    public String vendorName(Asset asset) {
        if (asset.getVendor().getCompanyName() != null && !asset.getVendor().getCompanyName().isBlank()) {
            return asset.getVendor().getCompanyName();
        }
        return ((asset.getVendor().getFirstName() == null ? "" : asset.getVendor().getFirstName()) + " "
                + (asset.getVendor().getLastName() == null ? "" : asset.getVendor().getLastName())).trim();
    }
}
