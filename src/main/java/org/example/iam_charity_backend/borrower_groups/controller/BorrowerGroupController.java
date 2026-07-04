package org.example.iam_charity_backend.borrower_groups.controller;

import org.example.iam_charity_backend.borrower_groups.dto.request.AddBorrowerGroupMemberRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.CreateBorrowerGroupRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.UpdateBorrowerGroupMemberRequest;
import org.example.iam_charity_backend.borrower_groups.dto.request.UpdateBorrowerGroupRequest;
import org.example.iam_charity_backend.borrower_groups.dto.response.BorrowerGroupMemberResponse;
import org.example.iam_charity_backend.borrower_groups.dto.response.BorrowerGroupResponse;
import org.example.iam_charity_backend.borrower_groups.service.BorrowerGroupService;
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
@RequestMapping("/api/borrower-groups")
public class BorrowerGroupController {

    private final BorrowerGroupService borrowerGroupService;

    public BorrowerGroupController(BorrowerGroupService borrowerGroupService) {
        this.borrowerGroupService = borrowerGroupService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BorrowerGroupResponse>> createBorrowerGroup(
            @RequestBody CreateBorrowerGroupRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Borrower group created successfully",
                        borrowerGroupService.createBorrowerGroup(request)
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BorrowerGroupResponse>>> getAllBorrowerGroups(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower groups retrieved successfully",
                borrowerGroupService.getAllBorrowerGroups(page, size)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BorrowerGroupResponse>> getBorrowerGroupById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower group retrieved successfully",
                borrowerGroupService.getBorrowerGroupById(id)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BorrowerGroupResponse>> updateBorrowerGroup(
            @PathVariable Long id,
            @RequestBody UpdateBorrowerGroupRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower group updated successfully",
                borrowerGroupService.updateBorrowerGroup(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBorrowerGroup(@PathVariable Long id) {
        borrowerGroupService.deleteBorrowerGroup(id);
        return ResponseEntity.ok(ApiResponse.success("Borrower group deleted successfully", null));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<ApiResponse<BorrowerGroupMemberResponse>> addMember(
            @PathVariable Long id,
            @RequestBody AddBorrowerGroupMemberRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Borrower added to group successfully",
                        borrowerGroupService.addMember(id, request)
                ));
    }

    @GetMapping("/members")
    public ResponseEntity<ApiResponse<PageResponse<BorrowerGroupMemberResponse>>> getAllMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower group members retrieved successfully",
                borrowerGroupService.getAllMembers(page, size)
        ));
    }

    @GetMapping("/members/{id}")
    public ResponseEntity<ApiResponse<BorrowerGroupMemberResponse>> getMemberById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower group member retrieved successfully",
                borrowerGroupService.getMemberById(id)
        ));
    }

    @PutMapping("/members/{id}")
    public ResponseEntity<ApiResponse<BorrowerGroupMemberResponse>> updateMember(
            @PathVariable Long id,
            @RequestBody UpdateBorrowerGroupMemberRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Borrower group member updated successfully",
                borrowerGroupService.updateMember(id, request)
        ));
    }

    @DeleteMapping("/members/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMember(@PathVariable Long id) {
        borrowerGroupService.deleteMember(id);
        return ResponseEntity.ok(ApiResponse.success("Borrower group member deleted successfully", null));
    }
}
