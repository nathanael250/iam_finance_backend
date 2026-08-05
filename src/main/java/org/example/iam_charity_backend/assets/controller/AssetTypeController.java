package org.example.iam_charity_backend.assets.controller;

import org.example.iam_charity_backend.assets.dto.request.AssetSubtypeRequest;
import org.example.iam_charity_backend.assets.dto.request.AssetTypeRequest;
import org.example.iam_charity_backend.assets.dto.response.AssetSubtypeResponse;
import org.example.iam_charity_backend.assets.dto.response.AssetTypeResponse;
import org.example.iam_charity_backend.assets.service.AssetManagementService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asset-types")
public class AssetTypeController {
    private final AssetManagementService service;

    public AssetTypeController(AssetManagementService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AssetTypeResponse>>> getTypes(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Asset types retrieved successfully", service.getAssetTypes(active)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AssetTypeResponse>> createType(@RequestBody AssetTypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset type created successfully", service.createAssetType(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssetTypeResponse>> updateType(@PathVariable Long id, @RequestBody AssetTypeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset type updated successfully", service.updateAssetType(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteType(@PathVariable Long id) {
        service.deleteAssetType(id);
        return ResponseEntity.ok(ApiResponse.success("Asset type deleted successfully", null));
    }

    @GetMapping("/{id}/subtypes")
    public ResponseEntity<ApiResponse<List<AssetSubtypeResponse>>> getSubtypes(@PathVariable Long id, @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Asset subtypes retrieved successfully", service.getAssetSubtypes(id, active)));
    }

    @PostMapping("/{id}/subtypes")
    public ResponseEntity<ApiResponse<AssetSubtypeResponse>> createSubtype(@PathVariable Long id, @RequestBody AssetSubtypeRequest request) {
        request.setAssetTypeId(id);
        return ResponseEntity.ok(ApiResponse.success("Asset subtype created successfully", service.createAssetSubtype(request)));
    }
}
