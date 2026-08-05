package org.example.iam_charity_backend.assets.controller;

import org.example.iam_charity_backend.assets.dto.request.AssetSubtypeRequest;
import org.example.iam_charity_backend.assets.dto.response.AssetSubtypeResponse;
import org.example.iam_charity_backend.assets.service.AssetManagementService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asset-subtypes")
public class AssetSubtypeController {
    private final AssetManagementService service;

    public AssetSubtypeController(AssetManagementService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AssetSubtypeResponse>> createSubtype(@RequestBody AssetSubtypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset subtype created successfully", service.createAssetSubtype(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssetSubtypeResponse>> updateSubtype(@PathVariable Long id, @RequestBody AssetSubtypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset subtype updated successfully", service.updateAssetSubtype(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSubtype(@PathVariable Long id) {
        service.deleteAssetSubtype(id);
        return ResponseEntity.ok(ApiResponse.success("Asset subtype deleted successfully", null));
    }
}
