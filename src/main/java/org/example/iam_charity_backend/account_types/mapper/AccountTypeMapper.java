package org.example.iam_charity_backend.account_types.mapper;

import org.example.iam_charity_backend.account_types.dto.response.AccountTypeResponse;
import org.example.iam_charity_backend.account_types.entity.AccountType;
import org.springframework.stereotype.Component;

@Component
public class AccountTypeMapper {
    public AccountTypeResponse toResponse(AccountType accountType) {
        AccountTypeResponse response = new AccountTypeResponse();
        response.setId(accountType.getId());
        response.setName(accountType.getName());
        response.setDescription(accountType.getDescription());
        response.setGroupId(accountType.getGroup().getId());
        response.setGroupName(accountType.getGroup().getName());
        response.setCreatedAt(accountType.getCreatedAt());
        return response;
    }
}
