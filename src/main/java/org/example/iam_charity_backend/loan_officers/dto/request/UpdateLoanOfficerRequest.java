package org.example.iam_charity_backend.loan_officers.dto.request;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer.LoanOfficerStatus;

@Getter
@Setter
public class UpdateLoanOfficerRequest {

    private Long userId;
    private Long branchId;
    private String firstName;
    private String lastName;
    private String phone;
    private LoanOfficerStatus status;
}
