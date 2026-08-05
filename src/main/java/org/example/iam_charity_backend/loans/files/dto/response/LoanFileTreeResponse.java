package org.example.iam_charity_backend.loans.files.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanFileTreeResponse {

    private Long loanId;
    private LoanFileFolderResponse root;
}
