package org.example.iam_charity_backend.loans.files.service;

import org.example.iam_charity_backend.loans.files.dto.request.CreateLoanFileFolderRequest;
import org.example.iam_charity_backend.loans.files.dto.request.MoveLoanFileRequest;
import org.example.iam_charity_backend.loans.files.dto.request.UpdateLoanFileFolderRequest;
import org.example.iam_charity_backend.loans.files.dto.request.UpdateLoanFileRequest;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileAuditLogResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileFolderResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileResponse;
import org.example.iam_charity_backend.loans.files.dto.response.LoanFileTreeResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface LoanFileService {

    LoanFileTreeResponse getTree(Long loanId);

    LoanFileFolderResponse createFolder(Long loanId, CreateLoanFileFolderRequest request);

    LoanFileFolderResponse updateFolder(Long loanId, Long folderId, UpdateLoanFileFolderRequest request);

    void deleteFolder(Long loanId, Long folderId, Long deletedBy);

    List<LoanFileResponse> uploadFiles(Long loanId, Long folderId, List<MultipartFile> files, String description, String documentType, Long uploadedBy) throws IOException;

    LoanFileResponse updateFile(Long loanId, Long fileId, UpdateLoanFileRequest request);

    LoanFileResponse moveFile(Long loanId, Long fileId, MoveLoanFileRequest request);

    void deleteFile(Long loanId, Long fileId, Long deletedBy);

    LoanFileDownload getDownload(Long loanId, Long fileId) throws IOException;

    List<LoanFileAuditLogResponse> getAuditLogs(Long loanId, Long folderId, Long fileId, String action);

    record LoanFileDownload(Resource resource, String fileName, String mimeType) {
    }
}
