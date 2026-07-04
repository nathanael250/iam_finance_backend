package org.example.iam_charity_backend.account_groups.service;

import org.example.iam_charity_backend.account_groups.dto.request.CreateAccountGroupRequest;
import org.example.iam_charity_backend.account_groups.dto.request.UpdateAccountGroupRequest;
import org.example.iam_charity_backend.account_groups.dto.response.AccountGroupResponse;

import java.util.List;

public interface AccountGroupService {

    AccountGroupResponse create(CreateAccountGroupRequest request);

    AccountGroupResponse update(Long id, UpdateAccountGroupRequest request);

    void delete(Long id);

    AccountGroupResponse findById(Long id);

    List<AccountGroupResponse> findAll();
}
