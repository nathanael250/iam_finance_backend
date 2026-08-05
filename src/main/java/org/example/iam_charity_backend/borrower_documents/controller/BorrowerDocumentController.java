package org.example.iam_charity_backend.borrower_documents.controller;

import org.example.iam_charity_backend.borrower_documents.dto.request.CreateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.dto.request.UpdateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.dto.response.BorrowerDocumentResponse;
import org.example.iam_charity_backend.borrower_documents.service.BorrowerDocumentService;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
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
import java.time.LocalDate;

@RestController
@RequestMapping("/api/borrower-documents")
public class BorrowerDocumentController {

    private final BorrowerDocumentService borrowerDocumentService;
    private final FileStorageService fileStorageService;

    public BorrowerDocumentController(BorrowerDocumentService borrowerDocumentService, FileStorageService fileStorageService) {
        this.borrowerDocumentService = borrowerDocumentService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BorrowerDocumentResponse>> createBorrowerDocument(
            @RequestBody CreateBorrowerDocumentRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Borrower document uploaded successfully",
                        borrowerDocumentService.createBorrowerDocument(request)
                ));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BorrowerDocumentResponse>> createBorrowerDocumentWithFile(
            @RequestParam Long borrowerId,
            @RequestParam Long documentTypeId,
            @RequestParam String documentName,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "document", required = false) MultipartFile document,
            @RequestParam(value = "attachment", required = false) MultipartFile attachment,
            @RequestParam(required = false) LocalDate issueDate,
            @RequestParam(required = false) LocalDate expiryDate,
            @RequestParam(required = false) Long uploadedById,
            @RequestParam(required = false) String status
    ) throws IOException {
        MultipartFile uploadedFile = firstFile(file, document, attachment);
        if (uploadedFile == null || uploadedFile.isEmpty()) {
            throw new BadRequestException("Document file is required");
        }

        String contentType = uploadedFile.getContentType();
        if (contentType == null) {
            throw new BadRequestException("File content type is required");
        }

        String filePath = fileStorageService.storeFile(uploadedFile, "borrower-documents");

        CreateBorrowerDocumentRequest request = new CreateBorrowerDocumentRequest();
        request.setBorrowerId(borrowerId);
        request.setDocumentTypeId(documentTypeId);
        request.setDocumentName(documentName);
        request.setFilePath(filePath);
        request.setIssueDate(issueDate);
        request.setExpiryDate(expiryDate);
        request.setUploadedById(uploadedById);
        if (hasText(status)) {
            request.setStatus(parseDocumentStatus(status));
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Borrower document uploaded successfully",
                        borrowerDocumentService.createBorrowerDocument(request)
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BorrowerDocumentResponse>>> getAllBorrowerDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower documents retrieved successfully",
                borrowerDocumentService.getAllBorrowerDocuments(page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BorrowerDocumentResponse>> getBorrowerDocumentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower document retrieved successfully",
                borrowerDocumentService.getBorrowerDocumentById(id)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BorrowerDocumentResponse>> updateBorrowerDocument(
            @PathVariable Long id,
            @RequestBody UpdateBorrowerDocumentRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower document updated successfully",
                borrowerDocumentService.updateBorrowerDocument(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBorrowerDocument(@PathVariable Long id) {
        borrowerDocumentService.deleteBorrowerDocument(id);
        return ResponseEntity.ok(ApiResponse.success("Borrower document deleted successfully", null));
    }

    private MultipartFile firstFile(MultipartFile... files) {
        if (files == null) return null;
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) return file;
        }
        return null;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument.BorrowerDocumentStatus parseDocumentStatus(String value) {
        if (!hasText(value)) return null;
        try {
            return org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument.BorrowerDocumentStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return org.example.iam_charity_backend.borrower_documents.entity.BorrowerDocument.BorrowerDocumentStatus.fromDatabaseValue(value);
        }
    }
}
