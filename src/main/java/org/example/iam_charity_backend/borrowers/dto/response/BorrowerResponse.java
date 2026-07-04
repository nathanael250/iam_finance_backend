package org.example.iam_charity_backend.borrowers.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerGender;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerStatus;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerTitle;
import org.example.iam_charity_backend.borrowers.entity.Borrower.MaritalStatus;
import org.example.iam_charity_backend.borrowers.entity.Borrower.WorkingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class BorrowerResponse {

    private Long id;
    private Long branchId;
    private String branchName;
    private String clientNumber;
    private BorrowerTitle title;
    private String firstName;
    private String middleName;
    private String lastName;
    private String borrowerPhoto;
    private BorrowerGender gender;
    private MaritalStatus maritalStatus;
    private LocalDate dateOfBirth;
    private String IdentificationNumber;
    private String mobile;
    private String telephone;
    private String email;
    private String address;
    private String city;
    private String provinceState;
    private String country;
    private String zipcode;
    private String businessName;
    private WorkingStatus workingStatus;
    private String occupation;
    private BigDecimal monthlyIncome;
    private String employerName;
    private String employerAddress;
    private String description;
    private BorrowerStatus status;
    private Long assignedOfficerId;
    private String assignedOfficerName;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
