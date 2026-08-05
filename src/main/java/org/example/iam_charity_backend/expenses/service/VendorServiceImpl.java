package org.example.iam_charity_backend.expenses.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.file.FileStorageService;
import org.example.iam_charity_backend.expenses.dto.request.CreateVendorRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateVendorRequest;
import org.example.iam_charity_backend.expenses.dto.response.FileResponse;
import org.example.iam_charity_backend.expenses.dto.response.VendorResponse;
import org.example.iam_charity_backend.expenses.entity.Vendor;
import org.example.iam_charity_backend.expenses.entity.Vendor.VendorStatus;
import org.example.iam_charity_backend.expenses.entity.VendorFile;
import org.example.iam_charity_backend.expenses.mapper.ExpenseMapper;
import org.example.iam_charity_backend.expenses.repository.ExpenseRepository;
import org.example.iam_charity_backend.expenses.repository.VendorFileRepository;
import org.example.iam_charity_backend.expenses.repository.VendorRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final VendorFileRepository vendorFileRepository;
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ExpenseMapper mapper;

    public VendorServiceImpl(
            VendorRepository vendorRepository,
            VendorFileRepository vendorFileRepository,
            ExpenseRepository expenseRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService,
            ExpenseMapper mapper
    ) {
        this.vendorRepository = vendorRepository;
        this.vendorFileRepository = vendorFileRepository;
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendorResponse> getVendors(VendorStatus status, String companyName, String phoneNumber) {
        return vendorRepository.findFiltered(status, blankToNull(companyName), blankToNull(phoneNumber)).stream()
                .map(mapper::toVendorResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VendorResponse getVendorById(Long id) {
        return mapper.toVendorResponse(findVendor(id));
    }

    @Override
    @Transactional
    public VendorResponse createVendor(CreateVendorRequest request) {
        validateCreate(request);
        Vendor vendor = new Vendor();
        vendor.setVendorNumber(generateVendorNumber());
        vendor.setCompanyName(request.getCompanyName());
        vendor.setFirstName(request.getFirstName());
        vendor.setLastName(request.getLastName());
        vendor.setPhoneNumber(request.getPhoneNumber());
        vendor.setEmail(request.getEmail());
        vendor.setCountry(request.getCountry());
        vendor.setTaxIdentificationNumber(request.getTaxIdentificationNumber());
        vendor.setAddress(request.getAddress());
        vendor.setCity(request.getCity());
        vendor.setProvince(request.getProvince());
        vendor.setPaymentTerms(request.getPaymentTerms());
        vendor.setNotes(request.getNotes());
        return mapper.toVendorResponse(vendorRepository.save(vendor));
    }

    @Override
    @Transactional
    public VendorResponse updateVendor(Long id, UpdateVendorRequest request) {
        if (request == null) throw new BadRequestException("Vendor request is required");
        Vendor vendor = findVendor(id);
        if (request.getPhoneNumber() != null && !hasText(request.getPhoneNumber())) {
            throw new BadRequestException("Phone number cannot be empty");
        }
        if (request.getCompanyName() != null) vendor.setCompanyName(request.getCompanyName());
        if (request.getFirstName() != null) vendor.setFirstName(request.getFirstName());
        if (request.getLastName() != null) vendor.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) vendor.setPhoneNumber(request.getPhoneNumber());
        if (request.getEmail() != null) vendor.setEmail(request.getEmail());
        if (request.getCountry() != null) vendor.setCountry(request.getCountry());
        if (request.getTaxIdentificationNumber() != null) vendor.setTaxIdentificationNumber(request.getTaxIdentificationNumber());
        if (request.getAddress() != null) vendor.setAddress(request.getAddress());
        if (request.getCity() != null) vendor.setCity(request.getCity());
        if (request.getProvince() != null) vendor.setProvince(request.getProvince());
        if (request.getPaymentTerms() != null) vendor.setPaymentTerms(request.getPaymentTerms());
        if (request.getNotes() != null) vendor.setNotes(request.getNotes());
        if (request.getStatus() != null) vendor.setStatus(request.getStatus());
        return mapper.toVendorResponse(vendorRepository.save(vendor));
    }

    @Override
    @Transactional
    public void deactivateVendor(Long id) {
        Vendor vendor = findVendor(id);
        vendor.setStatus(VendorStatus.INACTIVE);
        vendorRepository.save(vendor);
    }

    @Override
    @Transactional
    public FileResponse uploadFile(Long vendorId, Long uploadedById, MultipartFile file) throws IOException {
        Vendor vendor = findVendor(vendorId);
        User uploadedBy = uploadedById == null ? null : findUser(uploadedById);
        String filePath = fileStorageService.storeFile(file, "vendors/" + vendorId);

        VendorFile vendorFile = new VendorFile();
        vendorFile.setVendor(vendor);
        vendorFile.setFileName(file.getOriginalFilename());
        vendorFile.setFilePath(filePath);
        vendorFile.setFileSize(file.getSize());
        vendorFile.setUploadedBy(uploadedBy);
        return mapper.toVendorFileResponse(vendorFileRepository.save(vendorFile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileResponse> getFiles(Long vendorId) {
        findVendor(vendorId);
        return vendorFileRepository.findByVendorIdOrderByUploadedAtDesc(vendorId).stream()
                .map(mapper::toVendorFileResponse)
                .toList();
    }

    private Vendor findVendor(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validateCreate(CreateVendorRequest request) {
        if (request == null) throw new BadRequestException("Vendor request is required");
        if (!hasText(request.getPhoneNumber())) throw new BadRequestException("Phone number is required");
        if (!hasText(request.getCompanyName()) && !hasText(request.getFirstName()) && !hasText(request.getLastName())) {
            throw new BadRequestException("Vendor company name or contact name is required");
        }
    }

    private String generateVendorNumber() {
        long next = vendorRepository.count() + 1;
        String vendorNumber;
        do {
            vendorNumber = "VND-%06d".formatted(next++);
        } while (vendorRepository.existsByVendorNumber(vendorNumber));
        return vendorNumber;
    }

    private String blankToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
