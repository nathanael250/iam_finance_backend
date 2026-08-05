package org.example.iam_charity_backend.bank_accounts.service;

import org.example.iam_charity_backend.bank_accounts.dto.request.BankAccountRequest;
import org.example.iam_charity_backend.bank_accounts.dto.response.BankAccountResponse;
import org.example.iam_charity_backend.bank_accounts.entity.BankAccount;
import org.example.iam_charity_backend.bank_accounts.mapper.BankAccountMapper;
import org.example.iam_charity_backend.bank_accounts.repository.BankAccountRepository;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BankAccountServiceImpl implements BankAccountService {
    private final BankAccountRepository bankAccountRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final BankAccountMapper mapper;

    public BankAccountServiceImpl(
            BankAccountRepository bankAccountRepository,
            ChartOfAccountRepository chartOfAccountRepository,
            BankAccountMapper mapper
    ) {
        this.bankAccountRepository = bankAccountRepository;
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankAccountResponse> getBankAccounts(Boolean active) {
        return (active == null
                ? bankAccountRepository.findAllByOrderByBankNameAscAccountNameAsc()
                : bankAccountRepository.findByActiveOrderByBankNameAscAccountNameAsc(active))
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountResponse getBankAccount(Long id) {
        return mapper.toResponse(findBankAccount(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BankAccountResponse getDefaultBankAccount() {
        return bankAccountRepository.findFirstByDefaultAccountTrueAndActiveTrue()
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Default bank account not found"));
    }

    @Override
    @Transactional
    public BankAccountResponse createBankAccount(BankAccountRequest request) {
        validateRequest(request, null);
        BankAccount account = new BankAccount();
        applyFields(account, request);
        if (Boolean.TRUE.equals(account.getDefaultAccount())) {
            clearOtherDefaults(null);
        }
        return mapper.toResponse(bankAccountRepository.save(account));
    }

    @Override
    @Transactional
    public BankAccountResponse updateBankAccount(Long id, BankAccountRequest request) {
        validateRequest(request, id);
        BankAccount account = findBankAccount(id);
        applyFields(account, request);
        if (Boolean.TRUE.equals(account.getDefaultAccount())) {
            clearOtherDefaults(id);
        }
        return mapper.toResponse(bankAccountRepository.save(account));
    }

    @Override
    @Transactional
    public void deactivateBankAccount(Long id) {
        BankAccount account = findBankAccount(id);
        account.setActive(false);
        if (Boolean.TRUE.equals(account.getDefaultAccount())) {
            account.setDefaultAccount(false);
        }
        bankAccountRepository.save(account);
    }

    private void applyFields(BankAccount account, BankAccountRequest request) {
        account.setBankName(request.getBankName().trim());
        account.setAccountName(request.getAccountName().trim());
        account.setAccountNumber(request.getAccountNumber().trim());
        account.setChartAccount(findChartAccount(request.getChartAccountId()));
        account.setOpeningBalance(request.getOpeningBalance() == null ? BigDecimal.ZERO : request.getOpeningBalance());
        account.setOpeningBalanceDate(request.getOpeningBalanceDate());
        account.setDefaultAccount(request.getDefaultAccount() == null ? Boolean.FALSE : request.getDefaultAccount());
        account.setActive(request.getActive() == null ? Boolean.TRUE : request.getActive());
    }

    private void validateRequest(BankAccountRequest request, Long currentId) {
        if (request == null) throw new BadRequestException("Bank account request is required");
        validateName(request.getBankName(), "Bank name is required");
        validateName(request.getAccountName(), "Account name is required");
        validateName(request.getAccountNumber(), "Account number is required");
        if (request.getChartAccountId() == null) throw new BadRequestException("Chart account is required");
        if (currentId == null && bankAccountRepository.existsByAccountNumberIgnoreCase(request.getAccountNumber().trim())) {
            throw new BadRequestException("Bank account number already exists");
        }
        if (currentId != null && bankAccountRepository.existsByAccountNumberIgnoreCaseAndIdNot(request.getAccountNumber().trim(), currentId)) {
            throw new BadRequestException("Bank account number already exists");
        }
        BigDecimal openingBalance = request.getOpeningBalance() == null ? BigDecimal.ZERO : request.getOpeningBalance();
        if (openingBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Opening balance cannot be negative");
        }
        if (openingBalance.compareTo(BigDecimal.ZERO) > 0 && request.getOpeningBalanceDate() == null) {
            throw new BadRequestException("Opening balance date is required when opening balance is greater than zero");
        }
    }

    private void clearOtherDefaults(Long keepId) {
        for (BankAccount account : bankAccountRepository.findByDefaultAccountTrue()) {
            if (keepId == null || !account.getId().equals(keepId)) {
                account.setDefaultAccount(false);
                bankAccountRepository.save(account);
            }
        }
    }

    private BankAccount findBankAccount(Long id) {
        return bankAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));
    }

    private ChartOfAccount findChartAccount(Long id) {
        return chartOfAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chart account not found"));
    }

    private void validateName(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new BadRequestException(message);
    }
}
