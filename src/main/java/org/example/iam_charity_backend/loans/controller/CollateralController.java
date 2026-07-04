package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateCollateralRequest;
import org.example.iam_charity_backend.loans.dto.response.CollateralDocumentResponse;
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
import java.util.List;

@RestController
@RequestMapping("/api/collaterals")
public class CollateralController {

    private final CollateralService collateralService;
    private final FileStorageService fileStorageService;

    public CollateralController(CollateralService collateralService, FileStorageService fileStorageService) {
        this.collateralService = collateralService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CollateralResponse>> createCollateral(
            @RequestBody CreateCollateralRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Collateral created successfully", collateralService.createCollateral(request)));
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

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CollateralResponse>> updateCollateral(
            @PathVariable Long id,
            @RequestBody UpdateCollateralRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Collateral updated successfully", collateralService.updateCollateral(id, request)));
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
            @RequestParam("documentType") String documentType,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded successfully", collateralService.uploadDocument(id, documentType, file)));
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
}
