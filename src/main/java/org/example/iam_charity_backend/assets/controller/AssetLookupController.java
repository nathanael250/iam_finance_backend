package org.example.iam_charity_backend.assets.controller;

import org.example.iam_charity_backend.assets.dto.response.AssetLookupResponse;
import org.example.iam_charity_backend.assets.service.AssetManagementService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/assets/lookups")
public class AssetLookupController {
    private final AssetManagementService service;

    public AssetLookupController(AssetManagementService service) {
        this.service = service;
    }

    @GetMapping("/depreciation-methods")
    public ResponseEntity<ApiResponse<List<AssetLookupResponse>>> getDepreciationMethods(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Depreciation methods retrieved successfully", service.getDepreciationMethods(active)));
    }

    @GetMapping("/statuses")
    public ResponseEntity<ApiResponse<List<AssetLookupResponse>>> getAssetStatuses(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Asset statuses retrieved successfully", service.getAssetStatuses(active)));
    }

    @GetMapping("/conditions")
    public ResponseEntity<ApiResponse<List<AssetLookupResponse>>> getAssetConditions(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Asset conditions retrieved successfully", service.getAssetConditions(active)));
    }

    @GetMapping("/acquisition-types")
    public ResponseEntity<ApiResponse<List<AssetLookupResponse>>> getAcquisitionTypes(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Acquisition types retrieved successfully", service.getAcquisitionTypes(active)));
    }
}
