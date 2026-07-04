package org.example.iam_charity_backend.chart_of_accounts.mapper;

import org.example.iam_charity_backend.chart_of_accounts.dto.request.CreateChartOfAccountRequest;
import org.example.iam_charity_backend.chart_of_accounts.dto.request.UpdateChartOfAccountRequest;
import org.example.iam_charity_backend.chart_of_accounts.dto.response.ChartOfAccountResponse;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.springframework.stereotype.Component;

@Component
public class ChartOfAccountMapper {

    public ChartOfAccount toEntity(CreateChartOfAccountRequest request) {
        ChartOfAccount account = new ChartOfAccount();
        account.setCompanyName(defaultCompanyName(request.getCompanyName()));
        account.setCode(request.getCode());
        account.setName(request.getName());

        if (request.getBringForward() != null) {
            account.setBringForward(request.getBringForward());
        }
        if (hasText(request.getLedger())) {
            account.setLedger(request.getLedger());
        }
        if (request.getLocked() != null) {
            account.setLocked(request.getLocked());
        }

        return account;
    }

    public void updateEntity(ChartOfAccount account, UpdateChartOfAccountRequest request) {
        if (request.getCompanyName() != null) {
            account.setCompanyName(defaultCompanyName(request.getCompanyName()));
        }
        if (request.getCode() != null) {
            account.setCode(request.getCode());
        }
        if (request.getName() != null) {
            account.setName(request.getName());
        }
        if (request.getBringForward() != null) {
            account.setBringForward(request.getBringForward());
        }
        if (request.getLedger() != null) {
            account.setLedger(request.getLedger());
        }
        if (request.getLocked() != null) {
            account.setLocked(request.getLocked());
        }
    }

    public ChartOfAccountResponse toResponse(ChartOfAccount account) {
        ChartOfAccountResponse response = new ChartOfAccountResponse();
        response.setId(account.getId());
        response.setCompanyName(account.getCompanyName());
        response.setCode(account.getCode());
        response.setName(account.getName());
        if (account.getAccountType() != null) {
            response.setAccountTypeId(account.getAccountType().getId());
            response.setAccountTypeName(account.getAccountType().getName());
        }
        if (account.getAccountGroup() != null) {
            response.setAccountGroupId(account.getAccountGroup().getId());
            response.setAccountGroupName(account.getAccountGroup().getName());
        }
        if (account.getParent() != null) {
            response.setParentId(account.getParent().getId());
            response.setParentCode(account.getParent().getCode());
        }
        if (account.getCashFlowType() != null) {
            response.setCashFlowTypeId(account.getCashFlowType().getId());
            response.setCashFlowTypeName(account.getCashFlowType().getName());
        }
        response.setBringForward(account.getBringForward());
        response.setLedger(account.getLedger());
        response.setLocked(account.getLocked());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());
        return response;
    }

    private String defaultCompanyName(String companyName) {
        if (!hasText(companyName)) {
            return ChartOfAccount.DEFAULT_COMPANY_NAME;
        }
        return companyName.trim();
    }



    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
