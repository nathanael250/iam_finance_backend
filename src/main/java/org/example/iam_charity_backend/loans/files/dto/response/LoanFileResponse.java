package org.example.iam_charity_backend.loans.files.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LoanFileResponse {

    private Long id;
    private Long loanId;
    private Long folderId;
    private String originalFileName;
    private String storedFileName;
    private String storagePath;
    private String mimeType;
    private String fileExtension;
    private Long fileSize;
    private String description;
    private String documentType;
    private Long uploadedBy;
    private LocalDateTime uploadedAt;
    private LocalDateTime updatedAt;
}
