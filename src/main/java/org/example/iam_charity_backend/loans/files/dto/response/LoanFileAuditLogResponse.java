package org.example.iam_charity_backend.loans.files.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LoanFileAuditLogResponse {

    private Long id;
    private Long loanId;
    private Long folderId;
    private Long fileId;
    private String action;
    private String details;
    private Long performedBy;
    private LocalDateTime performedAt;
}
