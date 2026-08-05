package org.example.iam_charity_backend.account_types.service;

import org.example.iam_charity_backend.account_types.dto.response.AccountTypeResponse;
import org.example.iam_charity_backend.account_types.entity.AccountType;
import org.example.iam_charity_backend.account_types.mapper.AccountTypeMapper;
import org.example.iam_charity_backend.account_types.repository.AccountTypeRepository;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountTypeServiceImpl implements AccountTypeService {
    private final AccountTypeRepository accountTypeRepository;
    private final AccountTypeMapper mapper;

    public AccountTypeServiceImpl(AccountTypeRepository accountTypeRepository, AccountTypeMapper mapper) {
        this.accountTypeRepository = accountTypeRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountTypeResponse> findAll(Long groupId) {
        return (groupId == null
                ? accountTypeRepository.findAllByOrderByNameAsc()
                : accountTypeRepository.findByGroupIdOrderByNameAsc(groupId))
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountTypeResponse findById(Long id) {
        return mapper.toResponse(findAccountType(id));
    }

    private AccountType findAccountType(Long id) {
        return accountTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account type not found"));
    }
}
