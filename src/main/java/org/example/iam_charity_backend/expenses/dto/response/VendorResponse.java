package org.example.iam_charity_backend.expenses.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.iam_charity_backend.expenses.entity.Vendor.VendorStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class VendorResponse {
    private Long id;
    private String vendorNumber;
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
    private VendorStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
