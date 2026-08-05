package org.example.iam_charity_backend.expenses.service;

import org.example.iam_charity_backend.expenses.dto.request.CreateVendorRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateVendorRequest;
import org.example.iam_charity_backend.expenses.dto.response.FileResponse;
import org.example.iam_charity_backend.expenses.dto.response.VendorResponse;
import org.example.iam_charity_backend.expenses.entity.Vendor.VendorStatus;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface VendorService {
    List<VendorResponse> getVendors(VendorStatus status, String companyName, String phoneNumber);
    VendorResponse getVendorById(Long id);
    VendorResponse createVendor(CreateVendorRequest request);
    VendorResponse updateVendor(Long id, UpdateVendorRequest request);
    void deactivateVendor(Long id);
    FileResponse uploadFile(Long vendorId, Long uploadedById, MultipartFile file) throws IOException;
    List<FileResponse> getFiles(Long vendorId);
}
