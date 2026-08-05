package org.example.iam_charity_backend.bank_accounts.service;

import org.example.iam_charity_backend.bank_accounts.dto.request.BankAccountRequest;
import org.example.iam_charity_backend.bank_accounts.dto.response.BankAccountResponse;

import java.util.List;

public interface BankAccountService {
    List<BankAccountResponse> getBankAccounts(Boolean active);
    BankAccountResponse getBankAccount(Long id);
    BankAccountResponse getDefaultBankAccount();
    BankAccountResponse createBankAccount(BankAccountRequest request);
    BankAccountResponse updateBankAccount(Long id, BankAccountRequest request);
    void deactivateBankAccount(Long id);
}
