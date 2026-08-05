package org.example.iam_charity_backend.borrowers.controller;

import org.example.iam_charity_backend.borrower_documents.dto.request.CreateBorrowerDocumentRequest;
import org.example.iam_charity_backend.borrower_documents.service.BorrowerDocumentService;
import org.example.iam_charity_backend.borrowers.dto.request.CreateBorrowerRequest;
import org.example.iam_charity_backend.borrowers.dto.request.UpdateBorrowerRequest;
import org.example.iam_charity_backend.borrowers.dto.response.BorrowerResponse;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerGender;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerStatus;
import org.example.iam_charity_backend.borrowers.entity.Borrower.BorrowerTitle;
import org.example.iam_charity_backend.borrowers.entity.Borrower.MaritalStatus;
import org.example.iam_charity_backend.borrowers.entity.Borrower.WorkingStatus;
import org.example.iam_charity_backend.borrowers.service.BorrowerService;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/borrowers")
public class BorrowerController {

    private final BorrowerService borrowerService;
    private final FileStorageService fileStorageService;
    private final BorrowerDocumentService borrowerDocumentService;

    public BorrowerController(BorrowerService borrowerService, FileStorageService fileStorageService, BorrowerDocumentService borrowerDocumentService) {
        this.borrowerService = borrowerService;
        this.fileStorageService = fileStorageService;
        this.borrowerDocumentService = borrowerDocumentService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<BorrowerResponse>> createBorrower(@RequestBody CreateBorrowerRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Borrower created successfully", borrowerService.createBorrower(request)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BorrowerResponse>> createBorrowerWithDocuments(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String clientNumber,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String middleName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String maritalStatus,
            @RequestParam(required = false) LocalDate dateOfBirth,
            @RequestParam(required = false) String IdentificationNumber,
            @RequestParam(required = false) String mobile,
            @RequestParam(required = false) String telephone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String provinceState,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String zipcode,
            @RequestParam(required = false) String businessName,
            @RequestParam(required = false) String workingStatus,
            @RequestParam(required = false) String occupation,
            @RequestParam(required = false) BigDecimal monthlyIncome,
            @RequestParam(required = false) String employerName,
            @RequestParam(required = false) String employerAddress,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assignedOfficerId,
            @RequestParam(required = false) Long createdById,
            @RequestParam(value = "borrowerPhoto", required = false) MultipartFile borrowerPhoto,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "document1", required = false) MultipartFile document1,
            @RequestParam(value = "document1Name", required = false) String document1Name,
            @RequestParam(value = "document1TypeId", required = false) Long document1TypeId,
            @RequestParam(value = "document2", required = false) MultipartFile document2,
            @RequestParam(value = "document2Name", required = false) String document2Name,
            @RequestParam(value = "document2TypeId", required = false) Long document2TypeId,
            @RequestParam(value = "document3", required = false) MultipartFile document3,
            @RequestParam(value = "document3Name", required = false) String document3Name,
            @RequestParam(value = "document3TypeId", required = false) Long document3TypeId
    ) throws IOException {
        CreateBorrowerRequest request = new CreateBorrowerRequest();
        request.setBranchId(branchId);
        request.setClientNumber(clientNumber);
        request.setTitle(parseBorrowerTitle(title));
        request.setFirstName(firstName);
        request.setMiddleName(middleName);
        request.setLastName(lastName);
        request.setGender(parseBorrowerGender(gender));
        request.setMaritalStatus(parseMaritalStatus(maritalStatus));
        request.setDateOfBirth(dateOfBirth);
        request.setIdentificationNumber(IdentificationNumber);
        request.setMobile(mobile);
        request.setTelephone(telephone);
        request.setEmail(email);
        request.setAddress(address);
        request.setCity(city);
        request.setProvinceState(provinceState);
        request.setCountry(country);
        request.setZipcode(zipcode);
        request.setBusinessName(businessName);
        request.setWorkingStatus(parseWorkingStatus(workingStatus));
        request.setOccupation(occupation);
        request.setMonthlyIncome(monthlyIncome);
        request.setEmployerName(employerName);
        request.setEmployerAddress(employerAddress);
        request.setDescription(description);
        request.setStatus(parseBorrowerStatus(status));
        request.setAssignedOfficerId(assignedOfficerId);
        request.setCreatedById(createdById);
        request.setBorrowerPhoto(storeBorrowerPhoto(firstFile(borrowerPhoto, photo, image)));

        BorrowerResponse borrower = borrowerService.createBorrower(request);

        createBorrowerDocumentIfProvided(borrower.getId(), document1, document1Name, document1TypeId, createdById);
        createBorrowerDocumentIfProvided(borrower.getId(), document2, document2Name, document2TypeId, createdById);
        createBorrowerDocumentIfProvided(borrower.getId(), document3, document3Name, document3TypeId, createdById);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Borrower created successfully", borrower));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BorrowerResponse>>> getAllBorrowers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrowers retrieved successfully",
                borrowerService.getAllBorrowers(page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BorrowerResponse>> getBorrowerById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower retrieved successfully",
                borrowerService.getBorrowerById(id)
        ));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<BorrowerResponse>> updateBorrower(
            @PathVariable Long id,
            @RequestBody UpdateBorrowerRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower updated successfully",
                borrowerService.updateBorrower(id, request)
        ));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BorrowerResponse>> updateBorrowerWithPhoto(
            @PathVariable Long id,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String clientNumber,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String middleName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String maritalStatus,
            @RequestParam(required = false) LocalDate dateOfBirth,
            @RequestParam(required = false) String IdentificationNumber,
            @RequestParam(required = false) String mobile,
            @RequestParam(required = false) String telephone,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String provinceState,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String zipcode,
            @RequestParam(required = false) String businessName,
            @RequestParam(required = false) String workingStatus,
            @RequestParam(required = false) String occupation,
            @RequestParam(required = false) BigDecimal monthlyIncome,
            @RequestParam(required = false) String employerName,
            @RequestParam(required = false) String employerAddress,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assignedOfficerId,
            @RequestParam(required = false) Long createdById,
            @RequestParam(value = "borrowerPhoto", required = false) MultipartFile borrowerPhoto,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) throws IOException {
        UpdateBorrowerRequest request = new UpdateBorrowerRequest();
        request.setBranchId(branchId);
        request.setClientNumber(clientNumber);
        request.setTitle(parseBorrowerTitle(title));
        request.setFirstName(firstName);
        request.setMiddleName(middleName);
        request.setLastName(lastName);
        request.setGender(parseBorrowerGender(gender));
        request.setMaritalStatus(parseMaritalStatus(maritalStatus));
        request.setDateOfBirth(dateOfBirth);
        request.setIdentificationNumber(IdentificationNumber);
        request.setMobile(mobile);
        request.setTelephone(telephone);
        request.setEmail(email);
        request.setAddress(address);
        request.setCity(city);
        request.setProvinceState(provinceState);
        request.setCountry(country);
        request.setZipcode(zipcode);
        request.setBusinessName(businessName);
        request.setWorkingStatus(parseWorkingStatus(workingStatus));
        request.setOccupation(occupation);
        request.setMonthlyIncome(monthlyIncome);
        request.setEmployerName(employerName);
        request.setEmployerAddress(employerAddress);
        request.setDescription(description);
        request.setStatus(parseBorrowerStatus(status));
        request.setAssignedOfficerId(assignedOfficerId);
        request.setCreatedById(createdById);
        request.setBorrowerPhoto(storeBorrowerPhoto(firstFile(borrowerPhoto, photo, image)));
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower updated successfully",
                borrowerService.updateBorrower(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBorrower(@PathVariable Long id) {
        borrowerService.deleteBorrower(id);
        return ResponseEntity.ok(ApiResponse.success("Borrower deleted successfully", null));
    }

    private MultipartFile firstFile(MultipartFile... files) {
        if (files == null) return null;
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) return file;
        }
        return null;
    }

    private String storeBorrowerPhoto(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new BadRequestException("Borrower photo must be an image file");
        }
        return fileStorageService.storeFile(file, "borrowers/photos");
    }

    private String storeBorrowerDocument(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        return fileStorageService.storeFile(file, "borrower-documents");
    }

    private void createBorrowerDocumentIfProvided(Long borrowerId, MultipartFile file, String documentName, Long documentTypeId, Long uploadedById) throws IOException {
        if (file == null || file.isEmpty()) return;
        if (!hasText(documentName)) {
            throw new BadRequestException("Document name is required when document file is provided");
        }
        if (documentTypeId == null) {
            throw new BadRequestException("Document type ID is required when document file is provided");
        }

        String filePath = storeBorrowerDocument(file);

        CreateBorrowerDocumentRequest docRequest = new CreateBorrowerDocumentRequest();
        docRequest.setBorrowerId(borrowerId);
        docRequest.setDocumentTypeId(documentTypeId);
        docRequest.setDocumentName(documentName);
        docRequest.setFilePath(filePath);
        docRequest.setUploadedById(uploadedById);

        borrowerDocumentService.createBorrowerDocument(docRequest);
    }

    private BorrowerTitle parseBorrowerTitle(String value) {
        if (!hasText(value)) return null;
        try {
            return BorrowerTitle.valueOf(normalizeEnum(value));
        } catch (IllegalArgumentException ignored) {
            return BorrowerTitle.fromDatabaseValue(value);
        }
    }

    private BorrowerGender parseBorrowerGender(String value) {
        if (!hasText(value)) return null;
        try {
            return BorrowerGender.valueOf(normalizeEnum(value));
        } catch (IllegalArgumentException ignored) {
            return BorrowerGender.fromDatabaseValue(value);
        }
    }

    private MaritalStatus parseMaritalStatus(String value) {
        if (!hasText(value)) return null;
        try {
            return MaritalStatus.valueOf(normalizeEnum(value));
        } catch (IllegalArgumentException ignored) {
            return MaritalStatus.fromDatabaseValue(value);
        }
    }

    private WorkingStatus parseWorkingStatus(String value) {
        if (!hasText(value)) return null;
        try {
            return WorkingStatus.valueOf(normalizeEnum(value));
        } catch (IllegalArgumentException ignored) {
            return WorkingStatus.fromDatabaseValue(value);
        }
    }

    private BorrowerStatus parseBorrowerStatus(String value) {
        if (!hasText(value)) return null;
        try {
            return BorrowerStatus.valueOf(normalizeEnum(value));
        } catch (IllegalArgumentException ignored) {
            return BorrowerStatus.fromDatabaseValue(value);
        }
    }

    private String normalizeEnum(String value) {
        return value.trim().replace('-', '_').replace(' ', '_').toUpperCase();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
