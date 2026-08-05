package org.example.iam_charity_backend.account_types.service;

import org.example.iam_charity_backend.account_types.dto.response.AccountTypeResponse;

import java.util.List;

public interface AccountTypeService {
    List<AccountTypeResponse> findAll(Long groupId);
    AccountTypeResponse findById(Long id);
}
