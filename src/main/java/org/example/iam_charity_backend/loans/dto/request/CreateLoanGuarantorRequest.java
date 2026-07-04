package org.example.iam_charity_backend.loans.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateLoanGuarantorRequest {

    private Long loanId;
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

    @JsonAlias({"photo", "guarantor_photo", "guarantorPhoto"})
    private String photo;

    @JsonAlias({"description", "guarantor_description", "guarantorDescription"})
    private String description;

    @JsonAlias({"file", "guarantor_file", "guarantorFile"})
    private String file;
}
