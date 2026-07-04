package org.example.iam_charity_backend.chart_of_accounts.service;

import org.example.iam_charity_backend.account_groups.entity.AccountGroup;
import org.example.iam_charity_backend.account_groups.repository.AccountGroupRepository;
import org.example.iam_charity_backend.account_types.entity.AccountType;
import org.example.iam_charity_backend.account_types.repository.AccountTypeRepository;
import org.example.iam_charity_backend.chart_of_accounts.dto.request.CreateChartOfAccountRequest;
import org.example.iam_charity_backend.chart_of_accounts.dto.request.UpdateChartOfAccountRequest;
import org.example.iam_charity_backend.chart_of_accounts.dto.response.ChartOfAccountResponse;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.mapper.ChartOfAccountMapper;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.cash_flow_types.entity.CashFlowType;
import org.example.iam_charity_backend.cash_flow_types.repository.CashFlowTypeRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChartOfAccountServiceImpl implements ChartOfAccountService {

    private final ChartOfAccountRepository chartOfAccountRepository;
    private final ChartOfAccountMapper chartOfAccountMapper;
    private final AccountGroupRepository accountGroupRepository;
    private final AccountTypeRepository accountTypeRepository;
    private final CashFlowTypeRepository cashFlowTypeRepository;

    public ChartOfAccountServiceImpl(
            ChartOfAccountRepository chartOfAccountRepository,
            ChartOfAccountMapper chartOfAccountMapper,
            AccountGroupRepository accountGroupRepository,
            AccountTypeRepository accountTypeRepository,
            CashFlowTypeRepository cashFlowTypeRepository
    ) {
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.chartOfAccountMapper = chartOfAccountMapper;
        this.accountGroupRepository = accountGroupRepository;
        this.accountTypeRepository = accountTypeRepository;
        this.cashFlowTypeRepository = cashFlowTypeRepository;
    }

    @Override
    @Transactional
    public ChartOfAccountResponse createChartOfAccount(CreateChartOfAccountRequest request) {
        validateCreateRequest(request);
        String companyName = defaultCompanyName(request.getCompanyName());

        if (chartOfAccountRepository.existsByCompanyNameAndCode(companyName, request.getCode())) {
            throw new BadRequestException("Chart of account code already exists for this company");
        }

        ChartOfAccount account = chartOfAccountMapper.toEntity(request);
        AccountType accountType = findAccountTypeById(request.getAccountTypeId());
        AccountGroup accountGroup = findAccountGroupById(request.getAccountGroupId());
        validateAccountTypeGroup(accountType, accountGroup);
        account.setAccountType(accountType);
        account.setAccountGroup(accountGroup);
        if (request.getParentId() != null) {
            account.setParent(findChartOfAccountById(request.getParentId()));
        }
        if (request.getCashFlowTypeId() != null) {
            account.setCashFlowType(findCashFlowTypeById(request.getCashFlowTypeId()));
        }
        return chartOfAccountMapper.toResponse(chartOfAccountRepository.save(account));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ChartOfAccountResponse> getAllChartOfAccounts(String companyName, int page, int size) {
        Page<ChartOfAccount> accounts = chartOfAccountRepository.findByCompanyNameOrderByCodeAsc(
                defaultCompanyName(companyName),
                PaginationUtils.createPageRequest(page, size)
        );
        List<ChartOfAccountResponse> content = accounts.stream()
                .map(chartOfAccountMapper::toResponse)
                .toList();
        return PageResponse.from(accounts, content);
    }

    @Override
    @Transactional(readOnly = true)
    public ChartOfAccountResponse getChartOfAccountById(Long id) {
        return chartOfAccountMapper.toResponse(findChartOfAccountById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ChartOfAccountResponse getChartOfAccountByCode(String companyName, String code) {
        if (!hasText(code)) {
            throw new BadRequestException("Chart of account code is required");
        }
        ChartOfAccount account = chartOfAccountRepository
                .findByCompanyNameAndCode(defaultCompanyName(companyName), code)
                .orElseThrow(() -> new ResourceNotFoundException("Chart of account not found"));
        return chartOfAccountMapper.toResponse(account);
    }

    @Override
    @Transactional
    public ChartOfAccountResponse updateChartOfAccount(Long id, UpdateChartOfAccountRequest request) {
        ChartOfAccount account = findChartOfAccountById(id);
        if (Boolean.TRUE.equals(account.getLocked())) {
            throw new BadRequestException("Locked chart of account cannot be updated");
        }

        validateUpdateRequest(id, account, request);
        chartOfAccountMapper.updateEntity(account, request);
        applyReferences(account, request);
        return chartOfAccountMapper.toResponse(chartOfAccountRepository.save(account));
    }

    @Override
    @Transactional
    public void deleteChartOfAccount(Long id) {
        ChartOfAccount account = findChartOfAccountById(id);
        if (Boolean.TRUE.equals(account.getLocked())) {
            throw new BadRequestException("Locked chart of account cannot be deleted");
        }
        chartOfAccountRepository.delete(account);
    }

    private ChartOfAccount findChartOfAccountById(Long id) {
        return chartOfAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chart of account not found"));
    }

    private AccountGroup findAccountGroupById(Long id) {
        return accountGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account group not found"));
    }

    private AccountType findAccountTypeById(Long id) {
        return accountTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account type not found"));
    }

    private CashFlowType findCashFlowTypeById(Long id) {
        return cashFlowTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cash flow type not found"));
    }

    private void applyReferences(ChartOfAccount account, UpdateChartOfAccountRequest request) {
        AccountType accountType = account.getAccountType();
        AccountGroup accountGroup = account.getAccountGroup();
        if (request.getAccountTypeId() != null) {
            accountType = findAccountTypeById(request.getAccountTypeId());
        }
        if (request.getAccountGroupId() != null) {
            accountGroup = findAccountGroupById(request.getAccountGroupId());
        }
        validateAccountTypeGroup(accountType, accountGroup);
        account.setAccountType(accountType);
        account.setAccountGroup(accountGroup);
        if (request.getParentId() != null) {
            if (request.getParentId().equals(account.getId())) {
                throw new BadRequestException("Chart of account cannot be its own parent");
            }
            account.setParent(findChartOfAccountById(request.getParentId()));
        }
        if (request.getCashFlowTypeId() != null) {
            account.setCashFlowType(findCashFlowTypeById(request.getCashFlowTypeId()));
        }
    }

    private void validateAccountTypeGroup(AccountType accountType, AccountGroup accountGroup) {
        if (accountType.getGroup() == null || !accountType.getGroup().getId().equals(accountGroup.getId())) {
            throw new BadRequestException("Account type does not belong to the selected account group");
        }
    }

    private void validateCreateRequest(CreateChartOfAccountRequest request) {
        if (request == null) {
            throw new BadRequestException("Chart of account request is required");
        }
        if (!hasText(request.getCode())) {
            throw new BadRequestException("Chart of account code is required");
        }
        if (!hasText(request.getName())) {
            throw new BadRequestException("Chart of account name is required");
        }
        if (request.getAccountTypeId() == null) {
            throw new BadRequestException("Chart of account type is required");
        }
        if (request.getAccountGroupId() == null) {
            throw new BadRequestException("Chart of account group is required");
        }
    }

    private void validateUpdateRequest(Long id, ChartOfAccount account, UpdateChartOfAccountRequest request) {
        if (request == null) {
            throw new BadRequestException("Chart of account request is required");
        }
        if (request.getCode() != null && !hasText(request.getCode())) {
            throw new BadRequestException("Chart of account code cannot be empty");
        }
        if (request.getName() != null && !hasText(request.getName())) {
            throw new BadRequestException("Chart of account name cannot be empty");
        }
        if (request.getLedger() != null && !hasText(request.getLedger())) {
            throw new BadRequestException("Chart of account ledger cannot be empty");
        }
        if (request.getParentId() != null && request.getParentId().equals(id)) {
            throw new BadRequestException("Chart of account cannot be its own parent");
        }

        String companyName = request.getCompanyName() == null
                ? account.getCompanyName()
                : defaultCompanyName(request.getCompanyName());
        String code = request.getCode() == null ? account.getCode() : request.getCode();
        if (chartOfAccountRepository.existsByCompanyNameAndCodeAndIdNot(companyName, code, id)) {
            throw new BadRequestException("Chart of account code already exists for this company");
        }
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
