package org.example.iam_charity_backend.loans.controller;

import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanGuarantorRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateLoanGuarantorRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanGuarantorResponse;
import org.example.iam_charity_backend.loans.service.LoanGuarantorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/guarantors")
public class LoanGuarantorController {

    private final LoanGuarantorService loanGuarantorService;
    private final FileStorageService fileStorageService;

    public LoanGuarantorController(LoanGuarantorService loanGuarantorService, FileStorageService fileStorageService) {
        this.loanGuarantorService = loanGuarantorService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<LoanGuarantorResponse>> createGuarantor(
            @RequestParam(required = false) Long loanId,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String nationalId,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String occupation,
            @RequestParam(required = false) String employerName,
            @RequestParam(required = false) String relationshipToBorrower,
            @RequestParam(required = false) String description,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) throws IOException {
        CreateLoanGuarantorRequest request = new CreateLoanGuarantorRequest();
        request.setLoanId(loanId);
        request.setCountry(country);
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setNationalId(nationalId);
        request.setPhone(phone);
        request.setEmail(email);
        request.setAddress(address);
        request.setOccupation(occupation);
        request.setEmployerName(employerName);
        request.setRelationshipToBorrower(relationshipToBorrower);
        request.setDescription(description);
        if (photo != null && !photo.isEmpty()) {
            request.setPhoto(fileStorageService.storeFile(photo, "guarantors/photos"));
        }
        if (file != null && !file.isEmpty()) {
            request.setFile(fileStorageService.storeFile(file, "guarantors/files"));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Guarantor added successfully", loanGuarantorService.createGuarantor(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LoanGuarantorResponse>>> getGuarantors(
            @RequestParam(required = false) Long loanId
    ) {
        if (loanId != null) {
            return ResponseEntity.ok(ApiResponse.success("Guarantors retrieved successfully", loanGuarantorService.getGuarantorsByLoanId(loanId)));
        }
        return ResponseEntity.ok(ApiResponse.success("Guarantors retrieved successfully", loanGuarantorService.getAllGuarantors()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanGuarantorResponse>> getGuarantorById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Guarantor retrieved successfully", loanGuarantorService.getGuarantorById(id)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<LoanGuarantorResponse>> updateGuarantor(
            @PathVariable Long id,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String nationalId,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String occupation,
            @RequestParam(required = false) String employerName,
            @RequestParam(required = false) String relationshipToBorrower,
            @RequestParam(required = false) String description,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) throws IOException {
        UpdateLoanGuarantorRequest request = new UpdateLoanGuarantorRequest();
        request.setCountry(country);
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setNationalId(nationalId);
        request.setPhone(phone);
        request.setEmail(email);
        request.setAddress(address);
        request.setOccupation(occupation);
        request.setEmployerName(employerName);
        request.setRelationshipToBorrower(relationshipToBorrower);
        request.setDescription(description);
        if (photo != null && !photo.isEmpty()) {
            request.setPhoto(fileStorageService.storeFile(photo, "guarantors/photos"));
        }
        if (file != null && !file.isEmpty()) {
            request.setFile(fileStorageService.storeFile(file, "guarantors/files"));
        }
        return ResponseEntity.ok(ApiResponse.success("Guarantor updated successfully", loanGuarantorService.updateGuarantor(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGuarantor(@PathVariable Long id) {
        loanGuarantorService.deleteGuarantor(id);
        return ResponseEntity.ok(ApiResponse.success("Guarantor deleted successfully", null));
    }
}
