package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.accounting.entity.JournalEntry;
import org.example.iam_charity_backend.accounting.service.AccountingPostingService;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanDisbursementRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanDisbursementResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanDisbursement;
import org.example.iam_charity_backend.loans.entity.LoanRepaymentSchedule;
import org.example.iam_charity_backend.loans.mapper.LoanDisbursementMapper;
import org.example.iam_charity_backend.loans.repository.LoanDisbursementRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanDisbursementServiceImpl implements LoanDisbursementService {
    private static final String DEFAULT_COMPANY = ChartOfAccount.DEFAULT_COMPANY_NAME;
    private static final String DEFAULT_CASH_ACCOUNT_CODE = "1010";

    private final LoanDisbursementRepository loanDisbursementRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final LoanDisbursementMapper loanDisbursementMapper;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final AccountingPostingService accountingPostingService;
    private final LoanRepaymentScheduleRepository loanRepaymentScheduleRepository;
    private final RepaymentScheduleGenerator repaymentScheduleGenerator;

    public LoanDisbursementServiceImpl(
            LoanDisbursementRepository loanDisbursementRepository,
            LoanRepository loanRepository,
            UserRepository userRepository,
            LoanDisbursementMapper loanDisbursementMapper,
            ChartOfAccountRepository chartOfAccountRepository,
            AccountingPostingService accountingPostingService,
            LoanRepaymentScheduleRepository loanRepaymentScheduleRepository,
            RepaymentScheduleGenerator repaymentScheduleGenerator
    ) {
        this.loanDisbursementRepository = loanDisbursementRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.loanDisbursementMapper = loanDisbursementMapper;
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.accountingPostingService = accountingPostingService;
        this.loanRepaymentScheduleRepository = loanRepaymentScheduleRepository;
        this.repaymentScheduleGenerator = repaymentScheduleGenerator;
    }

    @Override
    @Transactional
    public LoanDisbursementResponse createDisbursement(CreateLoanDisbursementRequest request) {
        validateCreateRequest(request);
        Loan loan = findLoanById(request.getLoanId());
        validateLoanForDisbursement(loan);

        User disbursedBy = findUserById(request.getDisbursedById());
        BigDecimal amount = request.getAmount();
        validateDisbursementAmount(loan, amount);
        ChartOfAccount sourceAccount = findSourceAccount(request.getSourceAccountId());

        LocalDateTime disbursementDate = request.getDisbursementDate() != null
                ? request.getDisbursementDate()
                : LocalDateTime.now();
        prepareLoanDatesForDisbursement(loan, disbursementDate);

        LoanDisbursement disbursement = new LoanDisbursement();
        disbursement.setLoan(loan);
        disbursement.setAmount(amount);
        disbursement.setDisbursementDate(disbursementDate);
        disbursement.setPaymentMethod(
                request.getPaymentMethod() != null
                        ? request.getPaymentMethod()
                        : LoanDisbursement.DisbursementPaymentMethod.CASH
        );
        disbursement.setReferenceNumber(request.getReferenceNumber());
        disbursement.setSourceAccount(sourceAccount);
        disbursement.setNotes(request.getNotes());
        disbursement.setDisbursedBy(disbursedBy);

        LoanDisbursement saved = loanDisbursementRepository.save(disbursement);
        JournalEntry journalEntry = accountingPostingService.postLoanDisbursement(saved, sourceAccount);
        saved.setAccountingJournalId(journalEntry.getId());
        saved = loanDisbursementRepository.save(saved);

        loan.setStatus(LoanStatus.DISBURSED);
        loan.setDisbursedAmount(amount);
        loan.setDisbursementDate(disbursementDate);
        loanRepaymentScheduleRepository.deleteByLoanId(loan.getId());
        loanRepaymentScheduleRepository.flush();
        List<LoanRepaymentSchedule> schedules = repaymentScheduleGenerator.generate(loan);
        loan.setMaturityDate(schedules.get(schedules.size() - 1).getDueDate());
        loanRepository.save(loan);

        return loanDisbursementMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanDisbursementResponse getDisbursementById(Long id) {
        return loanDisbursementMapper.toResponse(findDisbursementById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanDisbursementResponse> getDisbursementsByLoanId(Long loanId) {
        findLoanById(loanId);
        return loanDisbursementRepository.findByLoanIdOrderByDisbursementDateDesc(loanId).stream()
                .map(loanDisbursementMapper::toResponse)
                .toList();
    }

    private Loan findLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private LoanDisbursement findDisbursementById(Long id) {
        return loanDisbursementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan disbursement not found"));
    }

    private User findUserById(Long userId) {
        if (userId == null) {
            throw new BadRequestException("Disbursed by user is required");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ChartOfAccount findSourceAccount(Long sourceAccountId) {
        if (sourceAccountId != null) {
            return chartOfAccountRepository.findById(sourceAccountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Source account not found"));
        }
        return chartOfAccountRepository.findByCompanyNameAndCode(DEFAULT_COMPANY, DEFAULT_CASH_ACCOUNT_CODE)
                .orElseThrow(() -> new ResourceNotFoundException("Default cash account not found"));
    }

    private void validateLoanForDisbursement(Loan loan) {
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new BadRequestException("Only approved loans can be disbursed");
        }
    }

    private void validateDisbursementAmount(Loan loan, BigDecimal amount) {
        BigDecimal approvedAmount = loan.getApprovedAmount();
        if (approvedAmount != null && amount.compareTo(approvedAmount) != 0) {
            throw new BadRequestException(
                    "Disbursement amount must match the approved amount of " + approvedAmount
            );
        }
    }

    private void prepareLoanDatesForDisbursement(Loan loan, LocalDateTime disbursementDate) {
        LocalDate releaseDate = disbursementDate.toLocalDate();
        if (loan.getFirstRepaymentDate() == null) {
            loan.setFirstRepaymentDate(calculateFirstRepaymentDate(releaseDate, loan.getRepaymentFrequency(), loan.getLoanTermMonths()));
        }
        if (loan.getFirstRepaymentDate() != null && loan.getFirstRepaymentDate().isBefore(releaseDate)) {
            throw new BadRequestException("First repayment date cannot be before the disbursement date");
        }
        loan.setMaturityDate(null);
    }

    private LocalDate calculateFirstRepaymentDate(LocalDate releaseDate, RepaymentFrequency frequency, Integer termMonths) {
        RepaymentFrequency repaymentFrequency = frequency == null ? RepaymentFrequency.MONTHLY : frequency;
        return switch (repaymentFrequency) {
            case DAILY -> releaseDate.plusDays(1);
            case WEEKLY -> releaseDate.plusWeeks(1);
            case BI_WEEKLY -> releaseDate.plusWeeks(2);
            case MONTHLY -> releaseDate.plusMonths(1);
            case QUARTERLY -> releaseDate.plusMonths(3);
            case LUMP_SUM -> releaseDate.plusMonths(termMonths == null ? 1 : termMonths);
        };
    }

    private void validateCreateRequest(CreateLoanDisbursementRequest request) {
        if (request == null) {
            throw new BadRequestException("Disbursement request is required");
        }
        if (request.getLoanId() == null) {
            throw new BadRequestException("Loan is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be greater than 0");
        }
        if (request.getDisbursedById() == null) {
            throw new BadRequestException("Disbursed by user is required");
        }
    }
}
