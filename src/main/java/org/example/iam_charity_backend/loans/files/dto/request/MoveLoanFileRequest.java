package org.example.iam_charity_backend.loans.files.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MoveLoanFileRequest {

    private Long destinationFolderId;
    private Long movedBy;
}
