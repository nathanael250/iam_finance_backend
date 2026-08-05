package org.example.iam_charity_backend.loan_officers.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer.LoanOfficerStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class LoanOfficerResponse {

    private Long id;
    private Long userId;
    private String userName;
    private Long branchId;
    private String branchName;
    private String firstName;
    private String lastName;
    private String phone;
    private LoanOfficerStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
