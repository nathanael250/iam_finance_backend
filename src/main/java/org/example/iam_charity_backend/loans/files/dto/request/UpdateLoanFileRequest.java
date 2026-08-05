package org.example.iam_charity_backend.loans.files.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateLoanFileRequest {

    private String displayName;
    private String description;
    private String documentType;
    private Long updatedBy;
}
