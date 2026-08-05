package org.example.iam_charity_backend.bank_accounts.mapper;

import org.example.iam_charity_backend.bank_accounts.dto.response.BankAccountResponse;
import org.example.iam_charity_backend.bank_accounts.entity.BankAccount;
import org.springframework.stereotype.Component;

@Component
public class BankAccountMapper {
    public BankAccountResponse toResponse(BankAccount account) {
        BankAccountResponse response = new BankAccountResponse();
        response.setId(account.getId());
        response.setBankName(account.getBankName());
        response.setAccountName(account.getAccountName());
        response.setAccountNumber(account.getAccountNumber());
        response.setChartAccountId(account.getChartAccount().getId());
        response.setChartAccountCode(account.getChartAccount().getCode());
        response.setChartAccountName(account.getChartAccount().getName());
        response.setOpeningBalance(account.getOpeningBalance());
        response.setOpeningBalanceDate(account.getOpeningBalanceDate());
        response.setDefaultAccount(account.getDefaultAccount());
        response.setActive(account.getActive());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());
        return response;
    }
}
