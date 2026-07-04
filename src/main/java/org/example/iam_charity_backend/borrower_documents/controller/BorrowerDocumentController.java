package org.example.iam_charity_backend.borrower_documents.controller;

import org.example.iam_charity_backend.borrower_documents.dto.request.CreateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.dto.request.UpdateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.dto.response.BorrowerDocumentResponse;
import org.example.iam_charity_backend.borrower_documents.service.BorrowerDocumentService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.springframework.http.HttpStatus;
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

@RestController
@RequestMapping("/api/borrower-documents")
public class BorrowerDocumentController {

    private final BorrowerDocumentService borrowerDocumentService;

    public BorrowerDocumentController(BorrowerDocumentService borrowerDocumentService) {
        this.borrowerDocumentService = borrowerDocumentService;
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
}
