package org.example.iam_charity_backend.borrowers.controller;

import org.example.iam_charity_backend.borrowers.dto.request.CreateBorrowerRequest;
import org.example.iam_charity_backend.borrowers.dto.request.UpdateBorrowerRequest;
import org.example.iam_charity_backend.borrowers.dto.response.BorrowerResponse;
import org.example.iam_charity_backend.borrowers.service.BorrowerService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.example.iam_charity_backend.common.response.PageResponse;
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
@RequestMapping("/api/borrowers")
public class BorrowerController {

    private final BorrowerService borrowerService;

    public BorrowerController(BorrowerService borrowerService) {
        this.borrowerService = borrowerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BorrowerResponse>> createBorrower(@RequestBody CreateBorrowerRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Borrower created successfully", borrowerService.createBorrower(request)));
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

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BorrowerResponse>> updateBorrower(
            @PathVariable Long id,
            @RequestBody UpdateBorrowerRequest request
    ) {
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
}
