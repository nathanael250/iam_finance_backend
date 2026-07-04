package org.example.iam_charity_backend.account_groups.controller;

import org.example.iam_charity_backend.account_groups.dto.request.CreateAccountGroupRequest;
import org.example.iam_charity_backend.account_groups.dto.request.UpdateAccountGroupRequest;
import org.example.iam_charity_backend.account_groups.dto.response.AccountGroupResponse;
import org.example.iam_charity_backend.account_groups.service.AccountGroupService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/account-groups")
public class AccountGroupController {

    private final AccountGroupService accountGroupService;

    public AccountGroupController(AccountGroupService accountGroupService) {
        this.accountGroupService = accountGroupService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccountGroupResponse>> create(@RequestBody CreateAccountGroupRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account group created successfully", accountGroupService.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountGroupResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(
                "Account groups retrieved successfully",
                accountGroupService.findAll()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountGroupResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Account group retrieved successfully",
                accountGroupService.findById(id)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountGroupResponse>> update(
            @PathVariable Long id,
            @RequestBody UpdateAccountGroupRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Account group updated successfully",
                accountGroupService.update(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        accountGroupService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Account group deleted successfully", null));
    }
}
