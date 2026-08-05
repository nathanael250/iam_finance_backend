package org.example.iam_charity_backend.assets.controller;

import org.example.iam_charity_backend.assets.dto.request.AssetCategoryRequest;
import org.example.iam_charity_backend.assets.dto.response.AssetCategoryResponse;
import org.example.iam_charity_backend.assets.service.AssetManagementService;
import org.example.iam_charity_backend.common.response.ApiResponse;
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

import java.util.List;

@RestController
@RequestMapping("/api/asset-categories")
public class AssetCategoryController {
    private final AssetManagementService service;

    public AssetCategoryController(AssetManagementService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AssetCategoryResponse>>> getCategories(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Asset categories retrieved successfully", service.getAssetCategories(active)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AssetCategoryResponse>> createCategory(@RequestBody AssetCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset category created successfully", service.createAssetCategory(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssetCategoryResponse>> updateCategory(@PathVariable Long id, @RequestBody AssetCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Asset category updated successfully", service.updateAssetCategory(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        service.deleteAssetCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Asset category deleted successfully", null));
    }
}
