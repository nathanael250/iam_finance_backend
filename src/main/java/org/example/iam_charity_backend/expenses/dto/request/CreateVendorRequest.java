package org.example.iam_charity_backend.expenses.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateVendorRequest {
    private String companyName;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
    private String country;
    private String taxIdentificationNumber;
    private String address;
    private String city;
    private String province;
    private String paymentTerms;
    private String notes;
}
