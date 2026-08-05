package org.example.iam_charity_backend.loans.penalty.service;

import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct;
import org.example.iam_charity_backend.loan_products.repository.LoanProductRepository;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.penalty.dto.request.PenaltySettingsRequest;
import org.example.iam_charity_backend.loans.penalty.dto.response.LoanPenaltySummaryResponse;
import org.example.iam_charity_backend.loans.penalty.dto.response.PenaltySettingsResponse;
import org.example.iam_charity_backend.loans.penalty.entity.LoanPenaltyOverride;
import org.example.iam_charity_backend.loans.penalty.entity.LoanProductPenaltySetting;
import org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltySource;
import org.example.iam_charity_backend.loans.penalty.repository.LoanPenaltyOverrideRepository;
import org.example.iam_charity_backend.loans.penalty.repository.LoanProductPenaltySettingRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class LoanPenaltySettingsServiceImpl implements LoanPenaltySettingsService {

    private static final String DEFAULT_COMPANY = "Great Company Admin";
    private static final String PENALTY_INCOME_ACCOUNT_CODE = "4030";

    private final LoanProductPenaltySettingRepository productPenaltyRepository;
    private final LoanPenaltyOverrideRepository loanOverrideRepository;
    private final LoanProductRepository loanProductRepository;
    private final LoanRepository loanRepository;
    private final ChartOfAccountRepository accountRepository;
    private final UserRepository userRepository;

    public LoanPenaltySettingsServiceImpl(
            LoanProductPenaltySettingRepository productPenaltyRepository,
            LoanPenaltyOverrideRepository loanOverrideRepository,
            LoanProductRepository loanProductRepository,
            LoanRepository loanRepository,
            ChartOfAccountRepository accountRepository,
            UserRepository userRepository
    ) {
        this.productPenaltyRepository = productPenaltyRepository;
        this.loanOverrideRepository = loanOverrideRepository;
        this.loanProductRepository = loanProductRepository;
        this.loanRepository = loanRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PenaltySettingsResponse getProductPenaltySettings(Long loanProductId) {
        LoanProduct loanProduct = findLoanProduct(loanProductId);
        return findApplicableProductRule(loanProductId, LocalDate.now(), LocalDate.now())
                .map(this::toProductResponse)
                .orElseGet(() -> emptyProductResponse(loanProduct));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PenaltySettingsResponse> getProductPenaltyRules(Long loanProductId) {
        findLoanProduct(loanProductId);
        return productPenaltyRepository.findByLoanProductIdOrderByEffectiveFromDescCreatedAtDesc(loanProductId)
                .stream()
                .map(this::toProductResponse)
                .toList();
    }

    @Override
    @Transactional
    public PenaltySettingsResponse saveProductPenaltySettings(Long loanProductId, PenaltySettingsRequest request) {
        if (request == null) throw new BadRequestException("Penalty settings request is required");
        LoanProduct loanProduct = findLoanProduct(loanProductId);
        LoanProductPenaltySetting setting = new LoanProductPenaltySetting();
        setting.setLoanProduct(loanProduct);
        applyRequest(setting, request);
        setting.setCreatedBy(setting.getCreatedBy() == null ? findUser(request.getCreatedById()) : setting.getCreatedBy());
        if (request.getUpdatedById() != null) setting.setUpdatedBy(findUser(request.getUpdatedById()));
        validate(setting.getLateRepaymentEnabled(), setting.getLateRepaymentGracePeriodDays(), setting.getLateRepaymentPenaltyType(), setting.getLateRepaymentPenaltyRate(), setting.getLateRepaymentFrequency(), "Late repayment");
        validate(setting.getAfterMaturityEnabled(), setting.getAfterMaturityGracePeriodDays(), setting.getAfterMaturityPenaltyType(), setting.getAfterMaturityPenaltyRate(), setting.getAfterMaturityFrequency(), "After maturity");
        return toProductResponse(productPenaltyRepository.save(setting));
    }

    @Override
    @Transactional(readOnly = true)
    public LoanPenaltySummaryResponse getLoanPenaltySummary(Long loanId) {
        Loan loan = findLoan(loanId);
        LocalDate calculationDate = LocalDate.now();
        LocalDate releaseDate = loanReleaseDate(loan);
        PenaltySettingsResponse productSettings = findApplicableProductRule(loan.getLoanProduct().getId(), calculationDate, releaseDate)
                .map(this::toProductResponse)
                .orElseGet(() -> emptyProductResponse(loan.getLoanProduct()));
        PenaltySettingsResponse loanSettings = loanOverrideRepository.findByLoanId(loanId)
                .map(this::toLoanOverrideResponse)
                .orElse(null);
        boolean hasLoanSettings = loanSettings != null;
        boolean hasOverride = hasLoanSettings && loanSettings.getSettingsSource() == PenaltySource.LOAN_OVERRIDE;

        LoanPenaltySummaryResponse response = new LoanPenaltySummaryResponse();
        response.setLoanId(loan.getId());
        response.setLoanNumber(loan.getLoanNumber());
        response.setLoanProductId(loan.getLoanProduct().getId());
        response.setLoanProductName(loan.getLoanProduct().getName());
        response.setPenaltySource(hasLoanSettings ? loanSettings.getSettingsSource() : PenaltySource.PRODUCT_SNAPSHOT);
        response.setPenaltySourceLabel(hasLoanSettings ? sourceLabel(loanSettings.getSettingsSource()) : "Product Snapshot");
        response.setActiveSettings(hasLoanSettings ? loanSettings : productSettings);
        response.setEffectiveFrom(response.getActiveSettings().getEffectiveFrom());
        response.setProductSettings(productSettings);
        response.setLoanSettings(loanSettings);
        response.setOverrideConfigured(hasOverride);
        response.setOverrideStatus(hasOverride ? "Configured" : "Not Configured");
        return response;
    }

    @Override
    @Transactional
    public PenaltySettingsResponse saveLoanPenaltyOverride(Long loanId, PenaltySettingsRequest request) {
        if (request == null) throw new BadRequestException("Penalty override request is required");
        Loan loan = findLoan(loanId);
        LoanPenaltyOverride override = loanOverrideRepository.findByLoanId(loanId).orElseGet(LoanPenaltyOverride::new);
        override.setLoan(loan);
        applyRequest(override, request);
        override.setSettingsSource(PenaltySource.LOAN_OVERRIDE);
        override.setCreatedBy(override.getCreatedBy() == null ? findUser(request.getCreatedById()) : override.getCreatedBy());
        if (request.getUpdatedById() != null) override.setUpdatedBy(findUser(request.getUpdatedById()));
        validate(override.getLateRepaymentEnabled(), override.getLateRepaymentGracePeriodDays(), override.getLateRepaymentPenaltyType(), override.getLateRepaymentPenaltyRate(), override.getLateRepaymentFrequency(), "Late repayment");
        validate(override.getAfterMaturityEnabled(), override.getAfterMaturityGracePeriodDays(), override.getAfterMaturityPenaltyType(), override.getAfterMaturityPenaltyRate(), override.getAfterMaturityFrequency(), "After maturity");
        return toLoanOverrideResponse(loanOverrideRepository.save(override));
    }

    @Override
    @Transactional
    public void deleteLoanPenaltyOverride(Long loanId) {
        Loan loan = findLoan(loanId);
        loanOverrideRepository.findByLoanId(loanId).ifPresent(setting -> {
            LoanProductPenaltySetting productSetting = findApplicableProductRule(loan.getLoanProduct().getId(), LocalDate.now(), loanReleaseDate(loan)).orElse(null);
            setting.setSettingsSource(PenaltySource.PRODUCT_SNAPSHOT);
            setting.setUpdatedBy(null);
            if (productSetting == null) {
                setting.setLateRepaymentEnabled(false);
                setting.setAfterMaturityEnabled(false);
                setting.setIncomeAccount(resolveIncomeAccount(null));
                setting.setEffectiveFrom(LocalDate.now());
            } else {
                copyProductToLoanSettings(productSetting, setting);
            }
            loanOverrideRepository.save(setting);
        });
    }

    @Override
    @Transactional
    public PenaltySettingsResponse ensureProductSnapshotForLoan(Long loanId, Long createdById) {
        Loan loan = findLoan(loanId);
        return loanOverrideRepository.findByLoanId(loanId)
                .map(this::toLoanOverrideResponse)
                .orElseGet(() -> {
                    LoanProductPenaltySetting productSetting = findApplicableProductRule(loan.getLoanProduct().getId(), LocalDate.now(), loanReleaseDate(loan)).orElse(null);
                    LoanPenaltyOverride snapshot = new LoanPenaltyOverride();
                    snapshot.setLoan(loan);
                    snapshot.setSettingsSource(PenaltySource.PRODUCT_SNAPSHOT);
                    snapshot.setCreatedBy(findUser(createdById));
                    snapshot.setEffectiveFrom(LocalDate.now());
                    if (productSetting == null) {
                        snapshot.setLateRepaymentEnabled(false);
                        snapshot.setAfterMaturityEnabled(false);
                        snapshot.setIncomeAccount(resolveIncomeAccount(null));
                    } else {
                        copyProductToLoanSettings(productSetting, snapshot);
                    }
                    return toLoanOverrideResponse(loanOverrideRepository.save(snapshot));
                });
    }

    private void applyRequest(LoanProductPenaltySetting setting, PenaltySettingsRequest request) {
        setting.setName(hasText(request.getName()) ? request.getName() : "Penalty Rule " + LocalDate.now());
        if (request.getDescription() != null) setting.setDescription(request.getDescription());
        applyLateRule(setting, request.getLateRepaymentPenalty());
        applyAfterMaturityRule(setting, request.getAfterMaturityPenalty());
        setting.setIncomeAccount(resolveIncomeAccount(request.getIncomeAccountId()));
        setting.setEffectiveFrom(request.getEffectiveFrom() == null ? LocalDate.now() : request.getEffectiveFrom());
        setting.setEffectiveTo(request.getEffectiveTo());
        setting.setAppliesToLoansReleasedFrom(request.getAppliesToLoansReleasedFrom());
        if (request.getActive() != null) setting.setActive(request.getActive());
    }

    private void applyRequest(LoanPenaltyOverride setting, PenaltySettingsRequest request) {
        applyLateRule(setting, request.getLateRepaymentPenalty());
        applyAfterMaturityRule(setting, request.getAfterMaturityPenalty());
        setting.setIncomeAccount(resolveIncomeAccount(request.getIncomeAccountId()));
        setting.setEffectiveFrom(request.getEffectiveFrom() == null ? LocalDate.now() : request.getEffectiveFrom());
    }

    private void applyLateRule(LoanProductPenaltySetting setting, PenaltySettingsRequest.PenaltyRuleRequest rule) {
        if (rule == null) return;
        setting.setLateRepaymentEnabled(enabled(rule));
        setting.setLateRepaymentGracePeriodDays(rule.getGracePeriodDays());
        setting.setLateRepaymentPenaltyType(rule.getPenaltyType());
        setting.setLateRepaymentPenaltyRate(rule.getPenaltyRate());
        setting.setLateRepaymentFrequency(rule.getFrequency());
        setting.setLateRepaymentCalculationBase(rule.getCalculationBase());
        setting.setLateRepaymentMaximumPenalty(rule.getMaximumPenalty());
    }

    private void applyAfterMaturityRule(LoanProductPenaltySetting setting, PenaltySettingsRequest.PenaltyRuleRequest rule) {
        if (rule == null) return;
        setting.setAfterMaturityEnabled(enabled(rule));
        setting.setAfterMaturityGracePeriodDays(rule.getGracePeriodDays());
        setting.setAfterMaturityPenaltyType(rule.getPenaltyType());
        setting.setAfterMaturityPenaltyRate(rule.getPenaltyRate());
        setting.setAfterMaturityFrequency(rule.getFrequency());
        setting.setAfterMaturityCalculationBase(rule.getCalculationBase());
        setting.setAfterMaturityMaximumPenalty(rule.getMaximumPenalty());
    }

    private void applyLateRule(LoanPenaltyOverride setting, PenaltySettingsRequest.PenaltyRuleRequest rule) {
        if (rule == null) return;
        setting.setLateRepaymentEnabled(enabled(rule));
        setting.setLateRepaymentGracePeriodDays(rule.getGracePeriodDays());
        setting.setLateRepaymentPenaltyType(rule.getPenaltyType());
        setting.setLateRepaymentPenaltyRate(rule.getPenaltyRate());
        setting.setLateRepaymentFrequency(rule.getFrequency());
        setting.setLateRepaymentCalculationBase(rule.getCalculationBase());
        setting.setLateRepaymentMaximumPenalty(rule.getMaximumPenalty());
    }

    private void applyAfterMaturityRule(LoanPenaltyOverride setting, PenaltySettingsRequest.PenaltyRuleRequest rule) {
        if (rule == null) return;
        setting.setAfterMaturityEnabled(enabled(rule));
        setting.setAfterMaturityGracePeriodDays(rule.getGracePeriodDays());
        setting.setAfterMaturityPenaltyType(rule.getPenaltyType());
        setting.setAfterMaturityPenaltyRate(rule.getPenaltyRate());
        setting.setAfterMaturityFrequency(rule.getFrequency());
        setting.setAfterMaturityCalculationBase(rule.getCalculationBase());
        setting.setAfterMaturityMaximumPenalty(rule.getMaximumPenalty());
    }

    private void copyProductToLoanSettings(LoanProductPenaltySetting productSetting, LoanPenaltyOverride loanSetting) {
        loanSetting.setLateRepaymentEnabled(productSetting.getLateRepaymentEnabled());
        loanSetting.setLateRepaymentGracePeriodDays(productSetting.getLateRepaymentGracePeriodDays());
        loanSetting.setLateRepaymentPenaltyType(productSetting.getLateRepaymentPenaltyType());
        loanSetting.setLateRepaymentPenaltyRate(productSetting.getLateRepaymentPenaltyRate());
        loanSetting.setLateRepaymentFrequency(productSetting.getLateRepaymentFrequency());
        loanSetting.setLateRepaymentCalculationBase(productSetting.getLateRepaymentCalculationBase());
        loanSetting.setLateRepaymentMaximumPenalty(productSetting.getLateRepaymentMaximumPenalty());
        loanSetting.setAfterMaturityEnabled(productSetting.getAfterMaturityEnabled());
        loanSetting.setAfterMaturityGracePeriodDays(productSetting.getAfterMaturityGracePeriodDays());
        loanSetting.setAfterMaturityPenaltyType(productSetting.getAfterMaturityPenaltyType());
        loanSetting.setAfterMaturityPenaltyRate(productSetting.getAfterMaturityPenaltyRate());
        loanSetting.setAfterMaturityFrequency(productSetting.getAfterMaturityFrequency());
        loanSetting.setAfterMaturityCalculationBase(productSetting.getAfterMaturityCalculationBase());
        loanSetting.setAfterMaturityMaximumPenalty(productSetting.getAfterMaturityMaximumPenalty());
        loanSetting.setIncomeAccount(productSetting.getIncomeAccount() == null ? resolveIncomeAccount(null) : productSetting.getIncomeAccount());
        loanSetting.setEffectiveFrom(productSetting.getEffectiveFrom() == null ? LocalDate.now() : productSetting.getEffectiveFrom());
    }

    private PenaltySettingsResponse toProductResponse(LoanProductPenaltySetting setting) {
        PenaltySettingsResponse response = new PenaltySettingsResponse();
        response.setId(setting.getId());
        response.setLoanProductId(setting.getLoanProduct().getId());
        response.setLoanProductName(setting.getLoanProduct().getName());
        response.setName(setting.getName());
        response.setDescription(setting.getDescription());
        response.setEffectiveTo(setting.getEffectiveTo());
        response.setAppliesToLoansReleasedFrom(setting.getAppliesToLoansReleasedFrom());
        response.setActive(setting.getActive());
        fillCommon(response, setting);
        response.setLateRepaymentPenalty(rule(setting.getLateRepaymentEnabled(), setting.getLateRepaymentGracePeriodDays(), setting.getLateRepaymentPenaltyType(), setting.getLateRepaymentPenaltyRate(), setting.getLateRepaymentFrequency(), setting.getLateRepaymentCalculationBase(), setting.getLateRepaymentMaximumPenalty(), setting.getIncomeAccount()));
        response.setAfterMaturityPenalty(rule(setting.getAfterMaturityEnabled(), setting.getAfterMaturityGracePeriodDays(), setting.getAfterMaturityPenaltyType(), setting.getAfterMaturityPenaltyRate(), setting.getAfterMaturityFrequency(), setting.getAfterMaturityCalculationBase(), setting.getAfterMaturityMaximumPenalty(), setting.getIncomeAccount()));
        return response;
    }

    private PenaltySettingsResponse toLoanOverrideResponse(LoanPenaltyOverride setting) {
        PenaltySettingsResponse response = new PenaltySettingsResponse();
        response.setId(setting.getId());
        response.setLoanId(setting.getLoan().getId());
        response.setLoanNumber(setting.getLoan().getLoanNumber());
        response.setLoanProductId(setting.getLoan().getLoanProduct().getId());
        response.setLoanProductName(setting.getLoan().getLoanProduct().getName());
        response.setSettingsSource(setting.getSettingsSource());
        response.setSettingsSourceLabel(sourceLabel(setting.getSettingsSource()));
        fillCommon(response, setting);
        response.setLateRepaymentPenalty(rule(setting.getLateRepaymentEnabled(), setting.getLateRepaymentGracePeriodDays(), setting.getLateRepaymentPenaltyType(), setting.getLateRepaymentPenaltyRate(), setting.getLateRepaymentFrequency(), setting.getLateRepaymentCalculationBase(), setting.getLateRepaymentMaximumPenalty(), setting.getIncomeAccount()));
        response.setAfterMaturityPenalty(rule(setting.getAfterMaturityEnabled(), setting.getAfterMaturityGracePeriodDays(), setting.getAfterMaturityPenaltyType(), setting.getAfterMaturityPenaltyRate(), setting.getAfterMaturityFrequency(), setting.getAfterMaturityCalculationBase(), setting.getAfterMaturityMaximumPenalty(), setting.getIncomeAccount()));
        return response;
    }

    private void fillCommon(PenaltySettingsResponse response, LoanProductPenaltySetting setting) {
        account(response, setting.getIncomeAccount());
        audit(response, setting.getCreatedBy(), setting.getUpdatedBy(), setting.getEffectiveFrom(), setting.getCreatedAt(), setting.getUpdatedAt());
    }

    private void fillCommon(PenaltySettingsResponse response, LoanPenaltyOverride setting) {
        account(response, setting.getIncomeAccount());
        audit(response, setting.getCreatedBy(), setting.getUpdatedBy(), setting.getEffectiveFrom(), setting.getCreatedAt(), setting.getUpdatedAt());
    }

    private PenaltySettingsResponse emptyProductResponse(LoanProduct loanProduct) {
        ChartOfAccount incomeAccount = resolveIncomeAccount(null);
        PenaltySettingsResponse response = new PenaltySettingsResponse();
        response.setLoanProductId(loanProduct.getId());
        response.setLoanProductName(loanProduct.getName());
        response.setName("No product penalty rule");
        response.setActive(false);
        account(response, incomeAccount);
        response.setLateRepaymentPenalty(rule(false, null, null, null, null, null, null, incomeAccount));
        response.setAfterMaturityPenalty(rule(false, null, null, null, null, null, null, incomeAccount));
        return response;
    }

    private PenaltySettingsResponse.PenaltyRuleResponse rule(Boolean enabled, Integer gracePeriodDays, Object penaltyType, BigDecimal rate, Object frequency, Object calculationBase, BigDecimal maximumPenalty, ChartOfAccount incomeAccount) {
        PenaltySettingsResponse.PenaltyRuleResponse response = new PenaltySettingsResponse.PenaltyRuleResponse();
        response.setEnabled(Boolean.TRUE.equals(enabled));
        response.setStatus(Boolean.TRUE.equals(enabled) ? "Enabled" : "Disabled");
        response.setGracePeriodDays(gracePeriodDays);
        response.setPenaltyType((org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyType) penaltyType);
        response.setPenaltyRate(rate);
        response.setFrequency((org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyFrequency) frequency);
        response.setCalculationBase((org.example.iam_charity_backend.loans.penalty.entity.PenaltyEnums.PenaltyCalculationBase) calculationBase);
        response.setMaximumPenalty(maximumPenalty);
        response.setIncomeAccountId(incomeAccount == null ? null : incomeAccount.getId());
        response.setIncomeAccountCode(incomeAccount == null ? null : incomeAccount.getCode());
        response.setIncomeAccountName(incomeAccount == null ? null : incomeAccount.getName());
        return response;
    }

    private void account(PenaltySettingsResponse response, ChartOfAccount account) {
        response.setIncomeAccountId(account == null ? null : account.getId());
        response.setIncomeAccountCode(account == null ? null : account.getCode());
        response.setIncomeAccountName(account == null ? null : account.getName());
    }

    private String sourceLabel(PenaltySource source) {
        if (source == PenaltySource.LOAN_OVERRIDE) return "Loan Override";
        return "Product Snapshot";
    }

    private void audit(PenaltySettingsResponse response, User createdBy, User updatedBy, LocalDate effectiveFrom, java.time.LocalDateTime createdAt, java.time.LocalDateTime updatedAt) {
        response.setEffectiveFrom(effectiveFrom);
        response.setCreatedById(createdBy == null ? null : createdBy.getId());
        response.setCreatedByName(createdBy == null ? null : createdBy.getName());
        response.setUpdatedById(updatedBy == null ? null : updatedBy.getId());
        response.setUpdatedByName(updatedBy == null ? null : updatedBy.getName());
        response.setCreatedAt(createdAt);
        response.setUpdatedAt(updatedAt);
    }

    private void validate(Boolean enabled, Integer gracePeriodDays, Object penaltyType, BigDecimal penaltyRate, Object frequency, String section) {
        if (!Boolean.TRUE.equals(enabled)) return;
        if (gracePeriodDays != null && gracePeriodDays < 0) throw new BadRequestException(section + " grace period cannot be negative");
        if (penaltyType == null) throw new BadRequestException(section + " penalty type is required when enabled");
        if (penaltyRate == null || penaltyRate.compareTo(BigDecimal.ZERO) <= 0) throw new BadRequestException(section + " penalty rate must be greater than zero when enabled");
        if (frequency == null) throw new BadRequestException(section + " frequency is required when enabled");
    }

    private java.util.Optional<LoanProductPenaltySetting> findApplicableProductRule(Long loanProductId, LocalDate calculationDate, LocalDate loanReleaseDate) {
        return productPenaltyRepository.findByLoanProductIdOrderByEffectiveFromDescCreatedAtDesc(loanProductId)
                .stream()
                .filter(setting -> Boolean.TRUE.equals(setting.getActive()))
                .filter(setting -> setting.getEffectiveFrom() == null || !setting.getEffectiveFrom().isAfter(calculationDate))
                .filter(setting -> setting.getEffectiveTo() == null || !setting.getEffectiveTo().isBefore(calculationDate))
                .filter(setting -> setting.getAppliesToLoansReleasedFrom() == null || !setting.getAppliesToLoansReleasedFrom().isAfter(loanReleaseDate))
                .max(Comparator
                        .comparing((LoanProductPenaltySetting setting) -> setting.getEffectiveFrom() == null ? LocalDate.MIN : setting.getEffectiveFrom())
                        .thenComparing(setting -> setting.getCreatedAt() == null ? java.time.LocalDateTime.MIN : setting.getCreatedAt()));
    }

    private LocalDate loanReleaseDate(Loan loan) {
        if (loan.getDisbursementDate() != null) return loan.getDisbursementDate().toLocalDate();
        if (loan.getApprovalDate() != null) return loan.getApprovalDate().toLocalDate();
        return loan.getApplicationDate() == null ? LocalDate.now() : loan.getApplicationDate().toLocalDate();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private Boolean enabled(PenaltySettingsRequest.PenaltyRuleRequest rule) {
        return Boolean.TRUE.equals(rule.getEnabled());
    }

    private ChartOfAccount resolveIncomeAccount(Long accountId) {
        if (accountId != null) {
            return accountRepository.findById(accountId).orElseThrow(() -> new ResourceNotFoundException("Penalty income account not found"));
        }
        return accountRepository.findByCompanyNameAndCode(DEFAULT_COMPANY, PENALTY_INCOME_ACCOUNT_CODE)
                .orElseThrow(() -> new ResourceNotFoundException("Penalty income account 4030 not found"));
    }

    private LoanProduct findLoanProduct(Long id) {
        return loanProductRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Loan product not found"));
    }

    private Loan findLoan(Long id) {
        return loanRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private User findUser(Long id) {
        if (id == null) return null;
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
