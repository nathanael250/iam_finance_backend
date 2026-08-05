package org.example.iam_charity_backend.loans.files.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class LoanFileFolderResponse {

    private Long id;
    private Long loanId;
    private Long parentFolderId;
    private String name;
    private String description;
    private Boolean root;
    private Boolean active;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<LoanFileFolderResponse> folders = new ArrayList<>();
    private List<LoanFileResponse> files = new ArrayList<>();
}
