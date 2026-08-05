package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CollateralDocumentResponse {

    private Long id;
    private Long collateralId;
    private String documentName;
    private String originalFileName;
    private String filePath;
    private String mimeType;
    private Long fileSize;
    private Long uploadedBy;
    private LocalDateTime uploadedAt;
}
