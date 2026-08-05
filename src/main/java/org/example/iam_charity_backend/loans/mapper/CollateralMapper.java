package org.example.iam_charity_backend.loans.mapper;

import org.example.iam_charity_backend.loans.dto.response.CollateralDocumentResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralImageResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralStatusResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralTypeResponse;
import org.example.iam_charity_backend.loans.entity.Collateral;
import org.example.iam_charity_backend.loans.entity.CollateralDocument;
import org.example.iam_charity_backend.loans.entity.CollateralImage;
import org.example.iam_charity_backend.loans.entity.CollateralStatus;
import org.example.iam_charity_backend.loans.entity.CollateralType;
import org.springframework.stereotype.Component;

@Component
public class CollateralMapper {

    public CollateralResponse toResponse(Collateral collateral) {
        CollateralResponse response = new CollateralResponse();
        response.setId(collateral.getId());
        response.setCollateralNumber(collateral.getCollateralNumber());
        response.setLoanId(collateral.getLoan().getId());
        response.setLoanNumber(collateral.getLoan().getLoanNumber());
        response.setCollateralTypeId(collateral.getCollateralType().getId());
        response.setCollateralTypeName(collateral.getCollateralType().getName());
        response.setStatusId(collateral.getStatus().getId());
        response.setStatusName(collateral.getStatus().getName());
        response.setCollateralName(collateral.getCollateralName());
        response.setEstimatedValue(collateral.getEstimatedValue());
        response.setValuationDate(collateral.getValuationDate());
        response.setConditionStatus(collateral.getConditionStatus());
        response.setDescription(collateral.getDescription());
        response.setCollateralImagePath(collateral.getCollateralImagePath());
        response.setAssetDetails(collateral.getAssetDetails());
        response.setCreatedBy(collateral.getCreatedBy());
        response.setCreatedAt(collateral.getCreatedAt());
        response.setUpdatedAt(collateral.getUpdatedAt());
        return response;
    }

    public CollateralTypeResponse toTypeResponse(CollateralType type) {
        CollateralTypeResponse response = new CollateralTypeResponse();
        response.setId(type.getId());
        response.setName(type.getName());
        response.setDescription(type.getDescription());
        response.setCreatedAt(type.getCreatedAt());
        return response;
    }

    public CollateralStatusResponse toStatusResponse(CollateralStatus status) {
        CollateralStatusResponse response = new CollateralStatusResponse();
        response.setId(status.getId());
        response.setName(status.getName());
        response.setDescription(status.getDescription());
        response.setCreatedAt(status.getCreatedAt());
        return response;
    }

    public CollateralDocumentResponse toDocumentResponse(CollateralDocument document) {
        CollateralDocumentResponse response = new CollateralDocumentResponse();
        response.setId(document.getId());
        response.setCollateralId(document.getCollateral().getId());
        response.setDocumentName(document.getDocumentName());
        response.setOriginalFileName(document.getOriginalFileName());
        response.setFilePath(document.getFilePath());
        response.setMimeType(document.getMimeType());
        response.setFileSize(document.getFileSize());
        response.setUploadedBy(document.getUploadedBy());
        response.setUploadedAt(document.getUploadedAt());
        return response;
    }

    public CollateralImageResponse toImageResponse(CollateralImage image) {
        CollateralImageResponse response = new CollateralImageResponse();
        response.setId(image.getId());
        response.setCollateralId(image.getCollateral().getId());
        response.setOriginalFileName(image.getOriginalFileName());
        response.setFilePath(image.getFilePath());
        response.setMimeType(image.getMimeType());
        response.setFileSize(image.getFileSize());
        response.setUploadedBy(image.getUploadedBy());
        response.setUploadedAt(image.getUploadedAt());
        return response;
    }
}
