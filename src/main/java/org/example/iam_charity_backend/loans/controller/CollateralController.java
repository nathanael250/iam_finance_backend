package org.example.iam_charity_backend.loans.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.response.CollateralDocumentResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralImageResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralStatusResponse;
import org.example.iam_charity_backend.loans.dto.response.CollateralTypeResponse;
import org.example.iam_charity_backend.loans.service.CollateralService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collaterals")
public class CollateralController {

    private final CollateralService collateralService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CollateralController(CollateralService collateralService) {
        this.collateralService = collateralService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<CollateralResponse>> createCollateral(
            @RequestBody CreateCollateralRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Collateral created successfully", collateralService.createCollateral(request)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CollateralResponse>> createCollateralWithFiles(
            @RequestParam(required = false) Long loanId,
            @RequestParam(required = false) Long collateralTypeId,
            @RequestParam(required = false) String collateralName,
            @RequestParam(required = false) BigDecimal estimatedValue,
            @RequestParam(required = false) LocalDate valuationDate,
            @RequestParam(required = false) String conditionStatus,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String assetDetails,
            @RequestParam(value = "collateralImages", required = false) List<MultipartFile> collateralImages,
            @RequestParam(value = "collateralImage", required = false) List<MultipartFile> collateralImage,
            @RequestParam(value = "collateralPhotos", required = false) List<MultipartFile> collateralPhotos,
            @RequestParam(value = "collateralPhoto", required = false) List<MultipartFile> collateralPhoto,
            @RequestParam(value = "images", required = false) List<MultipartFile> images,
            @RequestParam(value = "image", required = false) List<MultipartFile> image,
            @RequestParam(value = "photos", required = false) List<MultipartFile> photos,
            @RequestParam(value = "photo", required = false) List<MultipartFile> photo,
            @RequestParam(value = "documents", required = false) List<MultipartFile> documents,
            @RequestParam(value = "documentFiles", required = false) List<MultipartFile> documentFiles,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            @RequestParam(value = "documentNames", required = false) List<String> documentNames,
            @RequestParam(value = "documentName", required = false) String documentName
    ) throws IOException {
        CreateCollateralRequest request = new CreateCollateralRequest();
        request.setLoanId(loanId);
        request.setCollateralTypeId(collateralTypeId);
        request.setCollateralName(collateralName);
        request.setEstimatedValue(estimatedValue);
        request.setValuationDate(valuationDate);
        request.setConditionStatus(conditionStatus);
        request.setDescription(description);
        request.setAssetDetails(parseAssetDetails(assetDetails));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Collateral created successfully",
                        collateralService.createCollateral(
                                request,
                                mergeFileLists(collateralImages, collateralImage, collateralPhotos, collateralPhoto, images, image, photos, photo),
                                firstFileList(documents, documentFiles, files),
                                resolveDocumentNames(documentNames, documentName)
                        )
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CollateralResponse>>> getCollaterals(
            @RequestParam(required = false) Long loanId
    ) {
        if (loanId != null) {
            return ResponseEntity.ok(ApiResponse.success("Collaterals retrieved successfully", collateralService.getCollateralsByLoanId(loanId)));
        }
        return ResponseEntity.ok(ApiResponse.success("Collaterals retrieved successfully", collateralService.getAllCollaterals()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CollateralResponse>> getCollateralById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Collateral retrieved successfully", collateralService.getCollateralById(id)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<CollateralResponse>> updateCollateral(
            @PathVariable Long id,
            @RequestBody UpdateCollateralRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Collateral updated successfully", collateralService.updateCollateral(id, request)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CollateralResponse>> updateCollateralWithFiles(
            @PathVariable Long id,
            @RequestParam(required = false) Long collateralTypeId,
            @RequestParam(required = false) Long statusId,
            @RequestParam(required = false) String collateralName,
            @RequestParam(required = false) BigDecimal estimatedValue,
            @RequestParam(required = false) LocalDate valuationDate,
            @RequestParam(required = false) String conditionStatus,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String assetDetails,
            @RequestParam(value = "collateralImages", required = false) List<MultipartFile> collateralImages,
            @RequestParam(value = "collateralImage", required = false) List<MultipartFile> collateralImage,
            @RequestParam(value = "collateralPhotos", required = false) List<MultipartFile> collateralPhotos,
            @RequestParam(value = "collateralPhoto", required = false) List<MultipartFile> collateralPhoto,
            @RequestParam(value = "images", required = false) List<MultipartFile> images,
            @RequestParam(value = "image", required = false) List<MultipartFile> image,
            @RequestParam(value = "photos", required = false) List<MultipartFile> photos,
            @RequestParam(value = "photo", required = false) List<MultipartFile> photo,
            @RequestParam(value = "documents", required = false) List<MultipartFile> documents,
            @RequestParam(value = "documentFiles", required = false) List<MultipartFile> documentFiles,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            @RequestParam(value = "documentNames", required = false) List<String> documentNames,
            @RequestParam(value = "documentName", required = false) String documentName
    ) throws IOException {
        UpdateCollateralRequest request = new UpdateCollateralRequest();
        request.setCollateralTypeId(collateralTypeId);
        request.setStatusId(statusId);
        request.setCollateralName(collateralName);
        request.setEstimatedValue(estimatedValue);
        request.setValuationDate(valuationDate);
        request.setConditionStatus(conditionStatus);
        request.setDescription(description);
        request.setAssetDetails(parseAssetDetails(assetDetails));

        return ResponseEntity.ok(ApiResponse.success(
                "Collateral updated successfully",
                collateralService.updateCollateral(
                        id,
                        request,
                        mergeFileLists(collateralImages, collateralImage, collateralPhotos, collateralPhoto, images, image, photos, photo),
                        firstFileList(documents, documentFiles, files),
                        resolveDocumentNames(documentNames, documentName)
                )
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCollateral(@PathVariable Long id) {
        collateralService.deleteCollateral(id);
        return ResponseEntity.ok(ApiResponse.success("Collateral deleted successfully", null));
    }

    @GetMapping("/types")
    public ResponseEntity<ApiResponse<List<CollateralTypeResponse>>> getCollateralTypes() {
        return ResponseEntity.ok(ApiResponse.success("Collateral types retrieved successfully", collateralService.getAllCollateralTypes()));
    }

    @GetMapping("/statuses")
    public ResponseEntity<ApiResponse<List<CollateralStatusResponse>>> getCollateralStatuses() {
        return ResponseEntity.ok(ApiResponse.success("Collateral statuses retrieved successfully", collateralService.getAllCollateralStatuses()));
    }

    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CollateralDocumentResponse>> uploadDocument(
            @PathVariable Long id,
            @RequestParam(value = "documentName", required = false) String documentName,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded successfully", collateralService.uploadDocument(id, documentName, file)));
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CollateralImageResponse>> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Image uploaded successfully", collateralService.uploadImage(id, file)));
    }

    @GetMapping("/{id}/images")
    public ResponseEntity<ApiResponse<List<CollateralImageResponse>>> getImages(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Images retrieved successfully", collateralService.getImagesByCollateralId(id)));
    }

    @DeleteMapping("/images/{imageId}")
    public ResponseEntity<ApiResponse<Void>> deleteImage(@PathVariable Long imageId) {
        collateralService.deleteImage(imageId);
        return ResponseEntity.ok(ApiResponse.success("Image deleted successfully", null));
    }

    @GetMapping("/{id}/documents")
    public ResponseEntity<ApiResponse<List<CollateralDocumentResponse>>> getDocuments(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Documents retrieved successfully", collateralService.getDocumentsByCollateralId(id)));
    }

    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable Long documentId) {
        collateralService.deleteDocument(documentId);
        return ResponseEntity.ok(ApiResponse.success("Document deleted successfully", null));
    }

    @SafeVarargs
    private final List<MultipartFile> firstFileList(List<MultipartFile>... fileLists) {
        if (fileLists == null) return List.of();
        for (List<MultipartFile> fileList : fileLists) {
            if (fileList != null && !fileList.isEmpty()) {
                return fileList;
            }
        }
        return List.of();
    }

    @SafeVarargs
    private final List<MultipartFile> mergeFileLists(List<MultipartFile>... fileLists) {
        List<MultipartFile> mergedFiles = new ArrayList<>();
        if (fileLists == null) return mergedFiles;
        for (List<MultipartFile> fileList : fileLists) {
            if (fileList == null) continue;
            for (MultipartFile file : fileList) {
                if (file != null && !file.isEmpty()) {
                    mergedFiles.add(file);
                }
            }
        }
        return mergedFiles;
    }

    private Map<String, Object> parseAssetDetails(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(value, new TypeReference<>() {});
        } catch (JsonProcessingException exception) {
            throw new BadRequestException("assetDetails must be valid JSON");
        }
    }

    private List<String> resolveDocumentNames(List<String> documentNames, String documentName) {
        if (documentNames != null && !documentNames.isEmpty()) {
            return documentNames;
        }
        if (documentName == null || documentName.isBlank()) {
            return List.of();
        }
        List<String> names = new ArrayList<>();
        names.add(documentName);
        return names;
    }
}
