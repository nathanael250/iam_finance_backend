package org.example.iam_charity_backend.document_types.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.document_types.dto.request.CreateDocumentTypeRequest;
import org.example.iam_charity_backend.document_types.dto.request.UpdateDocumentTypeRequest;
import org.example.iam_charity_backend.document_types.dto.response.DocumentTypeResponse;
import org.example.iam_charity_backend.document_types.service.DocumentTypeService;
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
@RequestMapping("/api/document-types")
public class DocumentTypeController {

    private final DocumentTypeService documentTypeService;

    public DocumentTypeController(DocumentTypeService documentTypeService) {
        this.documentTypeService = documentTypeService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DocumentTypeResponse>> createDocumentType(
            @RequestBody CreateDocumentTypeRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Document type created successfully",
                        documentTypeService.createDocumentType(request)
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DocumentTypeResponse>>> getAllDocumentTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Document types retrieved successfully",
                documentTypeService.getAllDocumentTypes(page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentTypeResponse>> getDocumentTypeById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Document type retrieved successfully",
                documentTypeService.getDocumentTypeById(id)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DocumentTypeResponse>> updateDocumentType(
            @PathVariable Long id,
            @RequestBody UpdateDocumentTypeRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Document type updated successfully",
                documentTypeService.updateDocumentType(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDocumentType(@PathVariable Long id) {
        documentTypeService.deleteDocumentType(id);
        return ResponseEntity.ok(ApiResponse.success("Document type deleted successfully", null));
    }
}
