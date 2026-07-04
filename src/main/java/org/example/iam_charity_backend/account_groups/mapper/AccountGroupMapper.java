package org.example.iam_charity_backend.account_groups.mapper;

import org.example.iam_charity_backend.account_groups.dto.request.CreateAccountGroupRequest;
import org.example.iam_charity_backend.account_groups.dto.request.UpdateAccountGroupRequest;
import org.example.iam_charity_backend.account_groups.dto.response.AccountGroupResponse;
import org.example.iam_charity_backend.account_groups.entity.AccountGroup;
import org.springframework.stereotype.Component;

@Component
public class AccountGroupMapper {

    public AccountGroup toEntity(CreateAccountGroupRequest request) {
        AccountGroup accountGroup = new AccountGroup();
        accountGroup.setName(request.getName());
        accountGroup.setDescription(request.getDescription());
        return accountGroup;
    }

    public void updateEntity(AccountGroup accountGroup, UpdateAccountGroupRequest request) {
        if (request.getName() != null) {
            accountGroup.setName(request.getName());
        }
        if (request.getDescription() != null) {
            accountGroup.setDescription(request.getDescription());
        }
    }

    public AccountGroupResponse toResponse(AccountGroup accountGroup) {
        AccountGroupResponse response = new AccountGroupResponse();
        response.setId(accountGroup.getId());
        response.setName(accountGroup.getName());
        response.setDescription(accountGroup.getDescription());
        response.setCreatedAt(accountGroup.getCreatedAt());
        return response;
    }
}
