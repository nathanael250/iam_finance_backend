package org.example.iam_charity_backend.disbursers.controller;

import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.disbursers.dto.request.CreateDisburserRequest;
import org.example.iam_charity_backend.disbursers.dto.request.UpdateDisburserRequest;
import org.example.iam_charity_backend.disbursers.dto.response.DisburserResponse;
import org.example.iam_charity_backend.disbursers.service.DisburserService;
import org.springframework.http.HttpStatus;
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

@RestController
@RequestMapping("/api/disbursers")
public class DisburserController {

    private final DisburserService disburserService;

    public DisburserController(DisburserService disburserService) {
        this.disburserService = disburserService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DisburserResponse>> createDisburser(@RequestBody CreateDisburserRequest request) {
        DisburserResponse response = disburserService.createDisburser(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Disburser created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DisburserResponse>>> getAllDisbursers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Disbursers retrieved successfully",
                disburserService.getAllDisbursers(page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DisburserResponse>> getDisburserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Disburser retrieved successfully",
                disburserService.getDisburserById(id)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DisburserResponse>> updateDisburser(
            @PathVariable Long id,
            @RequestBody UpdateDisburserRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Disburser updated successfully",
                disburserService.updateDisburser(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDisburser(@PathVariable Long id) {
        disburserService.deleteDisburser(id);
        return ResponseEntity.ok(ApiResponse.success("Disburser deleted successfully", null));
    }
}
