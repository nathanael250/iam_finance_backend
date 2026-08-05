package org.example.iam_charity_backend.expenses.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.expenses.dto.request.CreateVendorRequest;
import org.example.iam_charity_backend.expenses.dto.request.UpdateVendorRequest;
import org.example.iam_charity_backend.expenses.dto.response.FileResponse;
import org.example.iam_charity_backend.expenses.dto.response.VendorResponse;
import org.example.iam_charity_backend.expenses.entity.Vendor.VendorStatus;
import org.example.iam_charity_backend.expenses.service.VendorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VendorResponse>>> getVendors(
            @RequestParam(required = false) VendorStatus status,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String phoneNumber
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Vendors retrieved successfully",
                vendorService.getVendors(status, companyName, phoneNumber)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VendorResponse>> getVendorById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Vendor retrieved successfully", vendorService.getVendorById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VendorResponse>> createVendor(@RequestBody CreateVendorRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Vendor created successfully", vendorService.createVendor(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VendorResponse>> updateVendor(
            @PathVariable Long id,
            @RequestBody UpdateVendorRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Vendor updated successfully", vendorService.updateVendor(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteVendor(@PathVariable Long id) {
        vendorService.deactivateVendor(id);
        return ResponseEntity.ok(ApiResponse.success("Vendor deactivated successfully", null));
    }

    @PostMapping("/{id}/files")
    public ResponseEntity<ApiResponse<FileResponse>> uploadFile(
            @PathVariable Long id,
            @RequestParam(required = false) Long uploadedById,
            @RequestParam MultipartFile file
    ) throws IOException {
        return ResponseEntity.ok(ApiResponse.success("Vendor file uploaded successfully", vendorService.uploadFile(id, uploadedById, file)));
    }

    @GetMapping("/{id}/files")
    public ResponseEntity<ApiResponse<List<FileResponse>>> getFiles(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Vendor files retrieved successfully", vendorService.getFiles(id)));
    }
}
