package org.example.iam_charity_backend.bank_accounts.controller;

import org.example.iam_charity_backend.bank_accounts.dto.request.BankAccountRequest;
import org.example.iam_charity_backend.bank_accounts.dto.response.BankAccountResponse;
import org.example.iam_charity_backend.bank_accounts.service.BankAccountService;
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
@RequestMapping("/api/bank-accounts")
public class BankAccountController {
    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BankAccountResponse>>> getBankAccounts(@RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Bank accounts retrieved successfully", bankAccountService.getBankAccounts(active)));
    }

    @GetMapping("/default")
    public ResponseEntity<ApiResponse<BankAccountResponse>> getDefaultBankAccount() {
        return ResponseEntity.ok(ApiResponse.success("Default bank account retrieved successfully", bankAccountService.getDefaultBankAccount()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BankAccountResponse>> getBankAccount(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Bank account retrieved successfully", bankAccountService.getBankAccount(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BankAccountResponse>> createBankAccount(@RequestBody BankAccountRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Bank account created successfully", bankAccountService.createBankAccount(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BankAccountResponse>> updateBankAccount(@PathVariable Long id, @RequestBody BankAccountRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Bank account updated successfully", bankAccountService.updateBankAccount(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivateBankAccount(@PathVariable Long id) {
        bankAccountService.deactivateBankAccount(id);
        return ResponseEntity.ok(ApiResponse.success("Bank account deactivated successfully", null));
    }
}
