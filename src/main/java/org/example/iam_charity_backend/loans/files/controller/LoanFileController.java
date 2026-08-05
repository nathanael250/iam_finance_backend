package org.example.iam_charity_backend.loans.files.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.loans.files.dto.request.CreateLoanFileFolderRequest;
import org.example.iam_charity_backend.loans.files.dto.request.MoveLoanFileRequest;
import org.example.iam_charity_backend.loans.files.dto.request.UpdateLoanFileFolderRequest;
import org.example.iam_charity_backend.loans.files.dto.request.UpdateLoanFileRequest;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileAuditLogResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileFolderResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileTreeResponse;
import org.example.iam_charity_backend.loans.files.service.LoanFileService;
import org.example.iam_charity_backend.loans.files.service.LoanFileService.LoanFileDownload;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
public class LoanFileController {

    private final LoanFileService loanFileService;

    public LoanFileController(LoanFileService loanFileService) {
        this.loanFileService = loanFileService;
    }

    @GetMapping("/api/loans/{loanId}/files/tree")
    public ResponseEntity<ApiResponse<LoanFileTreeResponse>> getTree(@PathVariable Long loanId) {
        return ResponseEntity.ok(ApiResponse.success("Loan file tree retrieved successfully", loanFileService.getTree(loanId)));
    }

    @PostMapping("/api/loans/{loanId}/folders")
    public ResponseEntity<ApiResponse<LoanFileFolderResponse>> createFolder(
            @PathVariable Long loanId,
            @RequestBody CreateLoanFileFolderRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Folder created successfully", loanFileService.createFolder(loanId, request)));
    }

    @PatchMapping("/api/loans/{loanId}/folders/{folderId}")
    public ResponseEntity<ApiResponse<LoanFileFolderResponse>> updateFolder(
            @PathVariable Long loanId,
            @PathVariable Long folderId,
            @RequestBody UpdateLoanFileFolderRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Folder updated successfully", loanFileService.updateFolder(loanId, folderId, request)));
    }

    @DeleteMapping("/api/loans/{loanId}/folders/{folderId}")
    public ResponseEntity<ApiResponse<Void>> deleteFolder(
            @PathVariable Long loanId,
            @PathVariable Long folderId,
            @RequestParam(required = false) Long deletedBy
    ) {
        loanFileService.deleteFolder(loanId, folderId, deletedBy);
        return ResponseEntity.ok(ApiResponse.success("Folder deleted successfully", null));
    }

    @PostMapping(value = "/api/loans/{loanId}/folders/{folderId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<List<LoanFileResponse>>> uploadFiles(
            @PathVariable Long loanId,
            @PathVariable Long folderId,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            @RequestParam(value = "files[]", required = false) List<MultipartFile> filesArray,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) Long uploadedBy
    ) throws IOException {
        List<MultipartFile> uploadFiles = files != null && !files.isEmpty() ? files : filesArray;
        return ResponseEntity.ok(ApiResponse.success(
                "Files uploaded successfully",
                loanFileService.uploadFiles(loanId, folderId, uploadFiles, description, documentType, uploadedBy)
        ));
    }

    @GetMapping("/api/loans/{loanId}/files/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long loanId,
            @PathVariable Long fileId
    ) throws IOException {
        LoanFileDownload download = loanFileService.getDownload(loanId, fileId);
        String contentType = download.mimeType() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : download.mimeType();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.fileName() + "\"")
                .body(download.resource());
    }

    @PatchMapping("/api/loans/{loanId}/files/{fileId}")
    public ResponseEntity<ApiResponse<LoanFileResponse>> updateFile(
            @PathVariable Long loanId,
            @PathVariable Long fileId,
            @RequestBody UpdateLoanFileRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("File updated successfully", loanFileService.updateFile(loanId, fileId, request)));
    }

    @PatchMapping("/api/loans/{loanId}/files/{fileId}/move")
    public ResponseEntity<ApiResponse<LoanFileResponse>> moveFile(
            @PathVariable Long loanId,
            @PathVariable Long fileId,
            @RequestBody MoveLoanFileRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("File moved successfully", loanFileService.moveFile(loanId, fileId, request)));
    }

    @DeleteMapping("/api/loans/{loanId}/files/{fileId}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(
            @PathVariable Long loanId,
            @PathVariable Long fileId,
            @RequestParam(required = false) Long deletedBy
    ) {
        loanFileService.deleteFile(loanId, fileId, deletedBy);
        return ResponseEntity.ok(ApiResponse.success("File deleted successfully", null));
    }

    @GetMapping("/api/loans/{loanId}/files/audit-logs")
    public ResponseEntity<ApiResponse<List<LoanFileAuditLogResponse>>> getAuditLogs(
            @PathVariable Long loanId,
            @RequestParam(required = false) Long folderId,
            @RequestParam(required = false) Long fileId,
            @RequestParam(required = false) String action
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Loan file audit logs retrieved successfully",
                loanFileService.getAuditLogs(loanId, folderId, fileId, action)
        ));
    }
}
