package org.example.iam_charity_backend.loans.files.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateLoanFileFolderRequest {

    private Long parentFolderId;
    private String name;
    private String description;
    private Long createdBy;
}
