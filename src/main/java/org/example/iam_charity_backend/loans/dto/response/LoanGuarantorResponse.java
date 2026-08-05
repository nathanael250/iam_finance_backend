package org.example.iam_charity_backend.loans.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LoanGuarantorResponse {

    private Long id;
    private Long loanId;
    private String loanNumber;
    private String country;
    private String firstName;
    private String lastName;
    private String nationalId;
    private String phone;
    private String email;
    private String address;
    private String occupation;
    private String employerName;
    private String relationshipToBorrower;
    private String status;
    private String photo;
    private String description;
    private String file;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
