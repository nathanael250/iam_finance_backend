package org.example.iam_charity_backend.account_types.controller;

import java.util.List;

import org.example.iam_charity_backend.account_types.dto.response.AccountTypeResponse;
import org.example.iam_charity_backend.account_types.service.AccountTypeService;
import org.example.iam_charity_backend.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account-types")
public class AccountTypeController {
    private final AccountTypeService accountTypeService;

    public AccountTypeController(AccountTypeService accountTypeService) {
        this.accountTypeService = accountTypeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountTypeResponse>>> findAll(@RequestParam(required = false) Long groupId) {
        return ResponseEntity.ok(ApiResponse.success("Account types retrieved successfully", accountTypeService.findAll(groupId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountTypeResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Account type retrieved successfully", accountTypeService.findById(id)));
    }
}
