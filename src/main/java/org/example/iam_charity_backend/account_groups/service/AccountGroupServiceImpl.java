package org.example.iam_charity_backend.account_groups.service;

import org.example.iam_charity_backend.account_groups.dto.request.CreateAccountGroupRequest;
import org.example.iam_charity_backend.account_groups.dto.request.UpdateAccountGroupRequest;
import org.example.iam_charity_backend.account_groups.dto.response.AccountGroupResponse;
import org.example.iam_charity_backend.account_groups.entity.AccountGroup;
import org.example.iam_charity_backend.account_groups.mapper.AccountGroupMapper;
import org.example.iam_charity_backend.account_groups.repository.AccountGroupRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountGroupServiceImpl implements AccountGroupService {

    private final AccountGroupRepository accountGroupRepository;
    private final AccountGroupMapper accountGroupMapper;

    public AccountGroupServiceImpl(
            AccountGroupRepository accountGroupRepository,
            AccountGroupMapper accountGroupMapper
    ) {
        this.accountGroupRepository = accountGroupRepository;
        this.accountGroupMapper = accountGroupMapper;
    }

    @Override
    @Transactional
    public AccountGroupResponse create(CreateAccountGroupRequest request) {
        validateCreateRequest(request);
        if (accountGroupRepository.existsByName(request.getName())) {
            throw new BadRequestException("Account group already exists");
        }
        return accountGroupMapper.toResponse(accountGroupRepository.save(accountGroupMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public AccountGroupResponse update(Long id, UpdateAccountGroupRequest request) {
        AccountGroup accountGroup = findAccountGroupById(id);
        validateUpdateRequest(id, request);
        accountGroupMapper.updateEntity(accountGroup, request);
        return accountGroupMapper.toResponse(accountGroupRepository.save(accountGroup));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        accountGroupRepository.delete(findAccountGroupById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountGroupResponse findById(Long id) {
        return accountGroupMapper.toResponse(findAccountGroupById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountGroupResponse> findAll() {
        return accountGroupRepository.findAll().stream()
                .map(accountGroupMapper::toResponse)
                .toList();
    }

    private AccountGroup findAccountGroupById(Long id) {
        return accountGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account group not found"));
    }

    private void validateCreateRequest(CreateAccountGroupRequest request) {
        if (request == null) {
            throw new BadRequestException("Account group request is required");
        }
        if (!hasText(request.getName())) {
            throw new BadRequestException("Account group name is required");
        }
    }

    private void validateUpdateRequest(Long id, UpdateAccountGroupRequest request) {
        if (request == null) {
            throw new BadRequestException("Account group request is required");
        }
        if (request.getName() != null) {
            if (!hasText(request.getName())) {
                throw new BadRequestException("Account group name cannot be empty");
            }
            if (accountGroupRepository.existsByNameAndIdNot(request.getName(), id)) {
                throw new BadRequestException("Account group already exists");
            }
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
