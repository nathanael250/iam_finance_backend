package org.example.iam_charity_backend.loans.service;

import org.example.iam_charity_backend.borrowers.entity.Borrower;
import org.example.iam_charity_backend.borrowers.repository.BorrowerRepository;
import org.example.iam_charity_backend.branches.entity.Branch;
import org.example.iam_charity_backend.branches.repository.BranchRepository;
import org.example.iam_charity_backend.disbursers.entity.Disburser;
import org.example.iam_charity_backend.disbursers.repository.DisburserRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.pagination.PaginationUtils;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct;
import org.example.iam_charity_backend.loan_products.entity.LoanProduct.RepaymentFrequency;
import org.example.iam_charity_backend.loan_products.repository.LoanProductRepository;
import org.example.iam_charity_backend.loans.dto.request.CreateLoanRequest;
import org.example.iam_charity_backend.loans.dto.request.LoanStatusActionRequest;
import org.example.iam_charity_backend.loans.dto.request.UpdateLoanRequest;
import org.example.iam_charity_backend.loans.dto.response.LoanApprovalHistoryResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanRepaymentScheduleResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanResponse;
import org.example.iam_charity_backend.loans.dto.response.LoanTermsResponse;
import org.example.iam_charity_backend.loans.dto.response.NextLoanNumberResponse;
import org.example.iam_charity_backend.loans.entity.Loan;
import org.example.iam_charity_backend.loans.entity.Loan.LoanStatus;
import org.example.iam_charity_backend.loans.entity.LoanApprovalHistory;
import org.example.iam_charity_backend.loans.entity.LoanApprovalHistory.LoanApprovalAction;
import org.example.iam_charity_backend.loans.entity.LoanDisbursement;
import org.example.iam_charity_backend.loans.mapper.LoanMapper;
import org.example.iam_charity_backend.loans.penalty.service.LoanPenaltySettingsService;
import org.example.iam_charity_backend.loan_officers.entity.LoanOfficer;
import org.example.iam_charity_backend.loan_officers.repository.LoanOfficerRepository;
import org.example.iam_charity_backend.loans.repository.LoanApprovalHistoryRepository;
import org.example.iam_charity_backend.loans.repository.LoanDisbursementRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepaymentScheduleRepository;
import org.example.iam_charity_backend.loans.repository.LoanRepository;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceContext;
import org.example.iam_charity_backend.number_sequences.service.NumberSequenceService;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final LoanApprovalHistoryRepository loanApprovalHistoryRepository;
    private final LoanRepaymentScheduleRepository loanRepaymentScheduleRepository;
    private final BranchRepository branchRepository;
    private final BorrowerRepository borrowerRepository;
    private final LoanProductRepository loanProductRepository;
    private final UserRepository userRepository;
    private final LoanOfficerRepository loanOfficerRepository;
    private final DisburserRepository disburserRepository;
    private final LoanDisbursementRepository loanDisbursementRepository;
    private final LoanMapper loanMapper;
    private final NumberSequenceService numberSequenceService;
    private final LoanPenaltySettingsService loanPenaltySettingsService;
    private final EntityManager entityManager;

    public LoanServiceImpl(
            LoanRepository loanRepository,
            LoanApprovalHistoryRepository loanApprovalHistoryRepository,
            LoanRepaymentScheduleRepository loanRepaymentScheduleRepository,
            BranchRepository branchRepository,
            BorrowerRepository borrowerRepository,
            LoanProductRepository loanProductRepository,
            UserRepository userRepository,
            LoanOfficerRepository loanOfficerRepository,
            DisburserRepository disburserRepository,
            LoanDisbursementRepository loanDisbursementRepository,
            LoanMapper loanMapper,
            NumberSequenceService numberSequenceService,
            LoanPenaltySettingsService loanPenaltySettingsService,
            EntityManager entityManager
    ) {
        this.loanRepository = loanRepository;
        this.loanApprovalHistoryRepository = loanApprovalHistoryRepository;
        this.loanRepaymentScheduleRepository = loanRepaymentScheduleRepository;
        this.branchRepository = branchRepository;
        this.borrowerRepository = borrowerRepository;
        this.loanProductRepository = loanProductRepository;
        this.userRepository = userRepository;
        this.loanOfficerRepository = loanOfficerRepository;
        this.disburserRepository = disburserRepository;
        this.loanDisbursementRepository = loanDisbursementRepository;
        this.loanMapper = loanMapper;
        this.numberSequenceService = numberSequenceService;
        this.loanPenaltySettingsService = loanPenaltySettingsService;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public LoanResponse createLoan(CreateLoanRequest request) {
        validateCreateDraftRequest(request);
        Branch branch = findBranchById(request.getBranchId());
        Borrower borrower = findBorrowerById(request.getBorrowerId());
        LoanOfficer loanOfficer = findLoanOfficerById(request.getLoanOfficerId());
        String loanNumber = generateUniqueLoanNumber(branch, borrower, loanOfficer);
        String loanAccount = generateLoanAccount(loanNumber);
        if (loanRepository.existsByLoanAccount(loanAccount)) {
            throw new BadRequestException("Loan account already exists");
        }

        LoanProduct loanProduct = request.getLoanProductId() == null ? null : findLoanProductById(request.getLoanProductId());
        validateDraftLoanProductRules(loanProduct, request.getAppliedAmount(), request.getLoanTermMonths());

        Loan loan = new Loan();
        loan.setBranch(branch);
        loan.setBorrower(borrower);
        loan.setLoanProduct(loanProduct);
        loan.setLoanNumber(loanNumber);
        loan.setLoanAccount(loanAccount);
        loan.setLoanPurpose(request.getLoanPurpose());
        if (request.getEconomicSector() != null) {
            loan.setEconomicSector(request.getEconomicSector());
        }
        loan.setAppliedAmount(request.getAppliedAmount());
        loan.setApprovedAmount(request.getApprovedAmount());
        loan.setInterestRate(request.getInterestRate());
        if (request.getInterestRateMethod() != null) {
            loan.setInterestRateMethod(request.getInterestRateMethod());
        }
        if (hasText(request.getCurrency())) {
            loan.setCurrency(request.getCurrency());
        }
        loan.setLoanTermMonths(request.getLoanTermMonths());
        if (request.getRepaymentFrequency() != null) {
            loan.setRepaymentFrequency(request.getRepaymentFrequency());
        }
        loan.setStatus(LoanStatus.DRAFT);
        loan.setLoanOfficer(loanOfficer);
        if (request.getDisbursedById() != null) {
            loan.setDisbursedBy(findDisburserById(request.getDisbursedById()));
        }
        loan.setFirstRepaymentDate(request.getFirstRepaymentDate());
        loan.setNotes(request.getNotes());
        validateLoanDateOrder(loan.getFirstRepaymentDate(), loan.getMaturityDate());

        Loan savedLoan = loanRepository.save(loan);
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public NextLoanNumberResponse getNextLoanNumber(Long borrowerId, Long branchId, Long loanOfficerId) {
        Borrower borrower = borrowerId == null ? null : findBorrowerById(borrowerId);
        LoanOfficer loanOfficer = loanOfficerId == null ? null : findLoanOfficerById(loanOfficerId);
        NextLoanNumberResponse response = new NextLoanNumberResponse();
        response.setLoanNumber(numberSequenceService.preview(
                NumberSequenceService.LOAN_SEQUENCE,
                branchId,
                buildNumberSequenceContext(borrower, loanOfficer)
        ).getNextNumber());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanResponse> getAllLoans(int page, int size) {
        Page<Loan> loans = loanRepository.findAll(PaginationUtils.createPageRequest(page, size));
        List<LoanResponse> content = loans.stream()
                .map(loanMapper::toResponse)
                .toList();
        return PageResponse.from(loans, content);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long id) {
        return loanMapper.toResponse(findLoanById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public LoanTermsResponse getLoanTerms(Long id) {
        Loan loan = findLoanById(id);
        List<LoanDisbursement> disbursements = loanDisbursementRepository.findByLoanIdOrderByDisbursementDateDesc(id);
        LoanDisbursement latestDisbursement = disbursements.isEmpty() ? null : disbursements.get(0);
        int scheduledRepayments = loanRepaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(id).size();

        LoanTermsResponse response = new LoanTermsResponse();
        response.setLoanId(loan.getId());
        response.setLoanNumber(loan.getLoanNumber());
        response.setLoanStatus(loan.getStatus());
        response.setLoanStatusLabel(toDisplayLabel(loan.getStatus()));
        response.setLoanApplicationId(loan.getLoanNumber());
        if (loan.getLoanProduct() != null) {
            response.setLoanProductId(loan.getLoanProduct().getId());
            response.setLoanProductName(loan.getLoanProduct().getName());
        }
        response.setLoanReminders("None");

        response.setDisbursedBy(resolveDisbursedBy(loan, latestDisbursement));
        response.setPrincipalAmount(firstNonNull(loan.getDisbursedAmount(), loan.getApprovedAmount(), loan.getAppliedAmount()));
        response.setCurrency(loan.getCurrency());
        response.setLoanReleaseDate(resolveLoanReleaseDate(loan, latestDisbursement));
        response.setLoanInterestMethod(loan.getInterestRateMethod());
        response.setLoanInterestMethodLabel(toDisplayLabel(loan.getInterestRateMethod()));
        response.setLoanInterestRate(loan.getInterestRate());
        response.setLoanInterest(formatInterest(loan));
        response.setLoanTermMonths(loan.getLoanTermMonths());
        response.setLoanDuration(formatDuration(loan.getLoanTermMonths()));
        response.setRepaymentCycle(loan.getRepaymentFrequency());
        response.setRepaymentCycleLabel(toDisplayLabel(loan.getRepaymentFrequency()));
        response.setNumberOfRepayments(scheduledRepayments > 0 ? scheduledRepayments : calculateNumberOfRepayments(loan.getLoanTermMonths(), loan.getRepaymentFrequency()));
        response.setDecimalPlaces("Round Off to 2 Decimal Places");
        response.setInterestStartDate(loan.getFirstRepaymentDate() == null ? resolveLoanReleaseDate(loan, latestDisbursement) : loan.getFirstRepaymentDate());

        response.setDescription(hasText(loan.getNotes()) ? loan.getNotes() : "None");
        response.setSourceOfPrincipalAmount(resolveSourceOfPrincipalAmount(latestDisbursement));
        response.setOpenedAt(loan.getCreatedAt());
        response.setLoanStatusHistory(buildLoanStatusHistory(loan));
        return response;
    }

    @Override
    @Transactional
    public LoanResponse updateLoan(Long id, UpdateLoanRequest request) {
        Loan loan = findLoanById(id);
        validateUpdateRequest(request);
        validateEditableLoan(loan);

        if (request.getBranchId() != null) {
            loan.setBranch(findBranchById(request.getBranchId()));
        }
        if (request.getBorrowerId() != null) {
            loan.setBorrower(findBorrowerById(request.getBorrowerId()));
        }
        if (request.getLoanProductId() != null) {
            loan.setLoanProduct(findLoanProductById(request.getLoanProductId()));
        }
        if (request.getLoanPurpose() != null) {
            loan.setLoanPurpose(request.getLoanPurpose());
        }
        if (request.getEconomicSector() != null) {
            loan.setEconomicSector(request.getEconomicSector());
        }
        if (request.getAppliedAmount() != null) {
            loan.setAppliedAmount(request.getAppliedAmount());
        }
        if (request.getApprovedAmount() != null) {
            loan.setApprovedAmount(request.getApprovedAmount());
        }
        if (request.getDisbursedAmount() != null) {
            loan.setDisbursedAmount(request.getDisbursedAmount());
        }
        if (request.getInterestRate() != null) {
            loan.setInterestRate(request.getInterestRate());
        }
        if (request.getInterestRateMethod() != null) {
            loan.setInterestRateMethod(request.getInterestRateMethod());
        }
        if (request.getCurrency() != null) {
            loan.setCurrency(request.getCurrency());
        }
        if (request.getLoanTermMonths() != null) {
            loan.setLoanTermMonths(request.getLoanTermMonths());
        }
        if (request.getRepaymentFrequency() != null) {
            loan.setRepaymentFrequency(request.getRepaymentFrequency());
        }
        if (request.getStatus() != null) {
            throw new BadRequestException("Use workflow endpoints to change loan status");
        }
        if (request.getLoanOfficerId() != null) {
            loan.setLoanOfficer(findLoanOfficerById(request.getLoanOfficerId()));
        }
        if (request.getApprovedById() != null) {
            loan.setApprovedBy(findUserById(request.getApprovedById()));
        }
        if (request.getDisbursedById() != null) {
            loan.setDisbursedBy(findDisburserById(request.getDisbursedById()));
        }
        if (request.getFirstRepaymentDate() != null) {
            loan.setFirstRepaymentDate(request.getFirstRepaymentDate());
        }
        if (request.getLastPaymentDate() != null) {
            loan.setLastPaymentDate(request.getLastPaymentDate());
        }
        if (request.getNotes() != null) {
            loan.setNotes(request.getNotes());
        }

        validateDraftLoanProductRules(loan.getLoanProduct(), loan.getAppliedAmount(), loan.getLoanTermMonths());
        validateLoanDateOrder(loan.getFirstRepaymentDate(), loan.getMaturityDate());
        return loanMapper.toResponse(loanRepository.save(loan));
    }

    @Override
    @Transactional
    public void deleteLoan(Long id) {
        Loan loan = findLoanById(id);
        validateLoanCanBeDeleted(loan);
        deleteLoanDependents(loan.getId());
        loanRepository.delete(loan);
    }

    @Override
    @Transactional
    public LoanResponse submitLoanForReview(Long id, LoanStatusActionRequest request) {
        Loan loan = findLoanById(id);
        User performer = validateActionRequest(request);
        if (loan.getStatus() != LoanStatus.DRAFT && loan.getStatus() != LoanStatus.RETURNED && loan.getStatus() != LoanStatus.PENDING) {
            throw new BadRequestException("This loan has already been submitted");
        }
        validateSubmissionReady(loan);
        loan.setStatus(LoanStatus.PENDING_APPROVAL);
        loan.setSubmittedBy(performer);
        loan.setSubmittedAt(LocalDateTime.now());
        loan.setReturnedBy(null);
        loan.setReturnedAt(null);
        loan.setReturnReason(null);
        Loan savedLoan = loanRepository.save(loan);
        createHistory(savedLoan, LoanApprovalAction.SUBMITTED, request.getRemarks(), performer);
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional
    public LoanResponse approveLoan(Long id, LoanStatusActionRequest request) {
        Loan loan = findLoanById(id);
        User performer = validateActionRequest(request);
        if (!isApprovalQueueStatus(loan.getStatus())) {
            throw new BadRequestException("Only loans pending approval can be approved");
        }

        BigDecimal approvedAmount = request.getApprovedAmount() == null
                ? loan.getAppliedAmount()
                : request.getApprovedAmount();
        validatePositive(approvedAmount, "Approved amount must be greater than 0");

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedAmount(approvedAmount);
        loan.setApprovedBy(performer);
        loan.setApprovalDate(LocalDateTime.now());
        if (request.getFirstRepaymentDate() != null) {
            loan.setFirstRepaymentDate(request.getFirstRepaymentDate());
        }
        validateLoanReadyDateRules(loan);

        Loan savedLoan = loanRepository.save(loan);
        loanPenaltySettingsService.ensureProductSnapshotForLoan(savedLoan.getId(), performer.getId());
        createHistory(savedLoan, LoanApprovalAction.APPROVED, request.getRemarks(), performer);
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional
    public LoanResponse returnLoanForCorrection(Long id, LoanStatusActionRequest request) {
        Loan loan = findLoanById(id);
        User performer = validateActionRequest(request);
        if (!isApprovalQueueStatus(loan.getStatus())) {
            throw new BadRequestException("Only loans pending approval can be returned for correction");
        }
        if (!hasText(request.getRemarks())) {
            throw new BadRequestException("Return reason is required");
        }
        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnedBy(performer);
        loan.setReturnedAt(LocalDateTime.now());
        loan.setReturnReason(request.getRemarks());
        Loan savedLoan = loanRepository.save(loan);
        createHistory(savedLoan, LoanApprovalAction.RETURNED, request.getRemarks(), performer);
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional
    public LoanResponse rejectLoan(Long id, LoanStatusActionRequest request) {
        Loan loan = findLoanById(id);
        User performer = validateActionRequest(request);
        if (!isApprovalQueueStatus(loan.getStatus())) {
            throw new BadRequestException("Only loans pending approval can be rejected");
        }
        loan.setStatus(LoanStatus.REJECTED);
        Loan savedLoan = loanRepository.save(loan);
        createHistory(savedLoan, LoanApprovalAction.REJECTED, request.getRemarks(), performer);
        return loanMapper.toResponse(savedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanRepaymentScheduleResponse> getRepaymentSchedules(Long loanId) {
        Loan loan = findLoanById(loanId);
        if (!hasFinalRepaymentSchedule(loan)) {
            return List.of();
        }
        return loanRepaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId).stream()
                .map(loanMapper::toRepaymentScheduleResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoanApprovalHistoryResponse> getApprovalHistory(Long loanId, int page, int size) {
        findLoanById(loanId);
        Page<LoanApprovalHistory> history = loanApprovalHistoryRepository.findByLoanId(
                loanId,
                PaginationUtils.createPageRequest(page, size)
        );
        List<LoanApprovalHistoryResponse> content = history.stream()
                .map(loanMapper::toHistoryResponse)
                .toList();
        return PageResponse.from(history, content);
    }

    private Loan findLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
    }

    private Branch findBranchById(Long branchId) {
        if (branchId == null) {
            throw new BadRequestException("Branch is required");
        }
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
    }

    private Borrower findBorrowerById(Long borrowerId) {
        if (borrowerId == null) {
            throw new BadRequestException("Borrower is required");
        }
        return borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));
    }

    private LoanProduct findLoanProductById(Long loanProductId) {
        if (loanProductId == null) {
            throw new BadRequestException("Loan product is required");
        }
        return loanProductRepository.findById(loanProductId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan product not found"));
    }

    private User findUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Disburser findDisburserById(Long disburserId) {
        if (disburserId == null) {
            return null;
        }
        return disburserRepository.findById(disburserId)
                .orElseThrow(() -> new ResourceNotFoundException("Disburser not found"));
    }

    private LoanOfficer findLoanOfficerById(Long loanOfficerId) {
        if (loanOfficerId == null) {
            return null;
        }
        return loanOfficerRepository.findById(loanOfficerId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan officer not found"));
    }

    private User validateActionRequest(LoanStatusActionRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan action request is required");
        }
        if (request.getPerformedById() == null) {
            throw new BadRequestException("Performed by user is required");
        }
        return findUserById(request.getPerformedById());
    }

    private void createHistory(Loan loan, LoanApprovalAction action, String remarks, User performer) {
        LoanApprovalHistory history = new LoanApprovalHistory();
        history.setLoan(loan);
        history.setAction(action);
        history.setRemarks(remarks);
        history.setPerformedBy(performer);
        loanApprovalHistoryRepository.save(history);
    }

    private List<LoanTermsResponse.StatusHistoryItem> buildLoanStatusHistory(Loan loan) {
        List<LoanTermsResponse.StatusHistoryItem> items = new java.util.ArrayList<>();
        LoanTermsResponse.StatusHistoryItem opened = new LoanTermsResponse.StatusHistoryItem();
        opened.setStatus("OPEN");
        opened.setStatusLabel("Open");
        opened.setDateTime(loan.getApplicationDate());
        opened.setRemarks("Loan added");
        items.add(opened);

        loanApprovalHistoryRepository.findByLoanIdOrderByCreatedAtAsc(loan.getId()).forEach(history -> {
            LoanTermsResponse.StatusHistoryItem item = new LoanTermsResponse.StatusHistoryItem();
            item.setStatus(history.getAction() == null ? null : history.getAction().name());
            item.setStatusLabel(toDisplayLabel(history.getAction()));
            item.setDateTime(history.getCreatedAt());
            item.setRemarks(history.getRemarks());
            item.setPerformedById(history.getPerformedBy().getId());
            item.setPerformedByName(history.getPerformedBy().getName());
            items.add(item);
        });

        if (loan.getStatus() != null && loan.getStatus() != LoanStatus.DRAFT && loan.getStatus() != LoanStatus.PENDING) {
            LoanTermsResponse.StatusHistoryItem current = new LoanTermsResponse.StatusHistoryItem();
            current.setStatus(loan.getStatus().name());
            current.setStatusLabel(toDisplayLabel(loan.getStatus()));
            current.setDateTime(loan.getUpdatedAt());
            current.setRemarks("Current loan status");
            items.add(current);
        }
        return items;
    }

    private LocalDate resolveLoanReleaseDate(Loan loan, LoanDisbursement latestDisbursement) {
        if (latestDisbursement != null && latestDisbursement.getDisbursementDate() != null) {
            return latestDisbursement.getDisbursementDate().toLocalDate();
        }
        if (loan.getDisbursementDate() != null) {
            return loan.getDisbursementDate().toLocalDate();
        }
        return loan.getApplicationDate() == null ? null : loan.getApplicationDate().toLocalDate();
    }

    private String resolveDisbursedBy(Loan loan, LoanDisbursement latestDisbursement) {
        if (latestDisbursement != null && latestDisbursement.getPaymentMethod() != null) {
            return toDisplayLabel(latestDisbursement.getPaymentMethod());
        }
        if (latestDisbursement != null && latestDisbursement.getDisbursedBy() != null) {
            return latestDisbursement.getDisbursedBy().getName();
        }
        return loan.getDisbursedBy() == null ? null : loan.getDisbursedBy().getName();
    }

    private String resolveSourceOfPrincipalAmount(LoanDisbursement latestDisbursement) {
        if (latestDisbursement == null) return null;
        if (latestDisbursement.getSourceAccount() != null) {
            return latestDisbursement.getSourceAccount().getName();
        }
        return toDisplayLabel(latestDisbursement.getPaymentMethod());
    }

    private String formatInterest(Loan loan) {
        if (loan.getInterestRate() == null) return null;
        BigDecimal annualRate = loan.getInterestRate().multiply(BigDecimal.valueOf(12));
        return stripTrailingZeros(loan.getInterestRate()) + "%/Month(Nominal APR: " + stripTrailingZeros(annualRate) + "%)";
    }

    private String formatDuration(Integer termMonths) {
        if (termMonths == null) return null;
        if (termMonths % 12 == 0) {
            int years = termMonths / 12;
            return years + (years == 1 ? " Year" : " Years");
        }
        return termMonths + (termMonths == 1 ? " Month" : " Months");
    }

    private Integer calculateNumberOfRepayments(Integer termMonths, RepaymentFrequency frequency) {
        if (termMonths == null || termMonths <= 0 || frequency == null) return null;
        return switch (frequency) {
            case DAILY -> termMonths * 30;
            case WEEKLY -> termMonths * 4;
            case BI_WEEKLY -> termMonths * 2;
            case MONTHLY -> termMonths;
            case QUARTERLY -> Math.max(1, termMonths / 3);
            case LUMP_SUM -> 1;
        };
    }

    private String toDisplayLabel(Enum<?> value) {
        if (value == null) return null;
        String[] words = value.name().toLowerCase().split("_");
        StringBuilder builder = new StringBuilder();
        for (String word : words) {
            if (builder.length() > 0) builder.append(' ');
            builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return builder.toString()
                .replace("Bi Weekly", "Bi-Weekly")
                .replace("Reducing Balance Equal Installments", "Reducing Balance - Equal Installments")
                .replace("Reducing Balance Equal Principal", "Reducing Balance - Equal Principal");
    }

    private BigDecimal firstNonNull(BigDecimal first, BigDecimal second, BigDecimal third) {
        if (first != null) return first;
        if (second != null) return second;
        return third;
    }

    private String stripTrailingZeros(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private void validateCreateDraftRequest(CreateLoanRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan request is required");
        }
        validateOptionalPositive(request.getAppliedAmount(), "Applied amount must be greater than 0");
        validateOptionalPositive(request.getApprovedAmount(), "Approved amount must be greater than 0");
        validateOptionalPositive(request.getInterestRate(), "Interest rate must be greater than 0");
        validateOptionalPositive(request.getLoanTermMonths(), "Loan term must be greater than 0");
    }

    private void validateUpdateRequest(UpdateLoanRequest request) {
        if (request == null) {
            throw new BadRequestException("Loan request is required");
        }
        validateOptionalPositive(request.getAppliedAmount(), "Applied amount must be greater than 0");
        validateOptionalPositive(request.getApprovedAmount(), "Approved amount must be greater than 0");
        validateOptionalPositive(request.getDisbursedAmount(), "Disbursed amount must be greater than 0");
        validateOptionalPositive(request.getInterestRate(), "Interest rate must be greater than 0");
        validateOptionalPositive(request.getLoanTermMonths(), "Loan term must be greater than 0");
    }

    private void validateDraftLoanProductRules(LoanProduct loanProduct, BigDecimal amount, Integer term) {
        if (loanProduct == null) {
            return;
        }
        if (loanProduct.getIsActive() == null || !loanProduct.getIsActive()) {
            throw new BadRequestException("Loan product is inactive");
        }
        if (amount != null && (amount.compareTo(loanProduct.getMinAmount()) < 0 || amount.compareTo(loanProduct.getMaxAmount()) > 0)) {
            throw new BadRequestException("Applied amount is outside loan product limits");
        }
        if (term != null && (term < loanProduct.getMinTerm() || term > loanProduct.getMaxTerm())) {
            throw new BadRequestException("Loan term is outside loan product limits");
        }
    }

    private void validateSubmissionReady(Loan loan) {
        if (loan.getBranch() == null) {
            throw new BadRequestException("Branch is required before submitting a loan");
        }
        if (loan.getBorrower() == null) {
            throw new BadRequestException("Borrower is required before submitting a loan");
        }
        if (loan.getLoanProduct() == null) {
            throw new BadRequestException("Active loan product is required before submitting a loan");
        }
        if (loan.getLoanOfficer() == null) {
            throw new BadRequestException("Loan officer is required before submitting a loan");
        }
        if (!hasText(loan.getLoanPurpose())) {
            throw new BadRequestException("Loan purpose is required before submitting a loan");
        }
        validatePositive(loan.getAppliedAmount(), "Applied amount is required before submitting a loan");
        validatePositive(loan.getInterestRate(), "Interest rate is required before submitting a loan");
        validatePositive(loan.getLoanTermMonths(), "Loan term is required before submitting a loan");
        if (loan.getInterestRateMethod() == null) {
            throw new BadRequestException("Interest method is required before submitting a loan");
        }
        if (loan.getRepaymentFrequency() == null) {
            throw new BadRequestException("Repayment frequency is required before submitting a loan");
        }
        validateDraftLoanProductRules(loan.getLoanProduct(), loan.getAppliedAmount(), loan.getLoanTermMonths());
        validateLoanReadyDateRules(loan);
    }

    private void validateLoanDateOrder(LocalDate firstRepaymentDate, LocalDate maturityDate) {
        if (firstRepaymentDate != null && maturityDate != null && maturityDate.isBefore(firstRepaymentDate)) {
            throw new BadRequestException("Loan maturity date cannot be before the first repayment date");
        }
    }

    private void validateLoanReadyDateRules(Loan loan) {
        validateLoanDateOrder(loan.getFirstRepaymentDate(), loan.getMaturityDate());
    }

    private void validateEditableLoan(Loan loan) {
        if (loan.getStatus() != LoanStatus.DRAFT && loan.getStatus() != LoanStatus.RETURNED) {
            throw new BadRequestException("Only draft or returned loans can be edited");
        }
    }

    private boolean hasFinalRepaymentSchedule(Loan loan) {
        return loan.getStatus() == LoanStatus.DISBURSED
                || loan.getStatus() == LoanStatus.ACTIVE
                || loan.getStatus() == LoanStatus.COMPLETED
                || loan.getStatus() == LoanStatus.DEFAULTED
                || loan.getStatus() == LoanStatus.WRITTEN_OFF;
    }

    private void validateLoanCanBeDeleted(Loan loan) {
        if (loan.getStatus() != LoanStatus.DRAFT
                && loan.getStatus() != LoanStatus.RETURNED
                && loan.getStatus() != LoanStatus.REJECTED) {
            throw new BadRequestException("Only draft, returned, or rejected loans can be deleted");
        }
        if (countLoanRows("loan_disbursements", loan.getId()) > 0) {
            throw new BadRequestException("Loan cannot be deleted because it has disbursement records");
        }
        if (countLoanRows("loan_repayments", loan.getId()) > 0) {
            throw new BadRequestException("Loan cannot be deleted because it has repayment records");
        }
    }

    private void deleteLoanDependents(Long loanId) {
        executeNativeUpdate("UPDATE expenses SET loan_id = NULL WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("UPDATE calendar_events SET loan_id = NULL WHERE loan_id = :loanId", loanId);

        executeNativeUpdate("DELETE FROM generated_loan_penalties WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("DELETE FROM loan_repayment_schedules WHERE loan_id = :loanId", loanId);

        executeNativeUpdate("DELETE FROM collection_actions WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("DELETE FROM collection_notes WHERE loan_id = :loanId", loanId);

        executeNativeUpdate("DELETE FROM collateral_images WHERE collateral_id IN (SELECT id FROM collaterals WHERE loan_id = :loanId)", loanId);
        executeNativeUpdate("DELETE FROM collateral_documents WHERE collateral_id IN (SELECT id FROM collaterals WHERE loan_id = :loanId)", loanId);
        executeNativeUpdate("DELETE FROM collaterals WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("DELETE FROM loan_collateral_leases WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("DELETE FROM loan_collaterals WHERE loan_id = :loanId", loanId);

        executeNativeUpdate("DELETE FROM loan_fees WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("DELETE FROM loan_guarantors WHERE loan_id = :loanId", loanId);

        executeNativeUpdate("DELETE FROM loan_file_audit_logs WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("DELETE FROM loan_files WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("UPDATE loan_file_folders SET parent_folder_id = NULL WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("DELETE FROM loan_file_folders WHERE loan_id = :loanId", loanId);

        executeNativeUpdate("DELETE FROM loan_penalty_settings WHERE loan_id = :loanId", loanId);
        executeNativeUpdate("DELETE FROM loan_approval_history WHERE loan_id = :loanId", loanId);
    }

    private long countLoanRows(String tableName, Long loanId) {
        Number count = (Number) entityManager
                .createNativeQuery("SELECT COUNT(*) FROM " + tableName + " WHERE loan_id = :loanId")
                .setParameter("loanId", loanId)
                .getSingleResult();
        return count.longValue();
    }

    private void executeNativeUpdate(String sql, Long loanId) {
        entityManager.createNativeQuery(sql)
                .setParameter("loanId", loanId)
                .executeUpdate();
    }

    private boolean isApprovalQueueStatus(LoanStatus status) {
        return status == LoanStatus.PENDING_APPROVAL || status == LoanStatus.UNDER_REVIEW;
    }

    private void validatePositive(BigDecimal value, String requiredMessage) {
        if (value == null) {
            throw new BadRequestException(requiredMessage);
        }
        validateOptionalPositive(value, requiredMessage.replace("is required", "must be greater than 0"));
    }

    private void validatePositive(Integer value, String requiredMessage) {
        if (value == null) {
            throw new BadRequestException(requiredMessage);
        }
        validateOptionalPositive(value, requiredMessage.replace("is required", "must be greater than 0"));
    }

    private void validateOptionalPositive(BigDecimal value, String message) {
        if (value != null && value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(message);
        }
    }

    private void validateOptionalPositive(Integer value, String message) {
        if (value != null && value <= 0) {
            throw new BadRequestException(message);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String generateLoanAccount(String loanNumber) {
        String normalizedLoanNumber = loanNumber.trim();
        String loanAccount = normalizedLoanNumber.startsWith("LN-")
                ? "LA-" + normalizedLoanNumber.substring(3)
                : "LA-" + normalizedLoanNumber;
        if (loanAccount.length() > 30) {
            throw new BadRequestException("Generated loan account must be 30 characters or fewer");
        }
        return loanAccount;
    }

    private String generateUniqueLoanNumber(Branch branch, Borrower borrower, LoanOfficer loanOfficer) {
        for (int attempt = 0; attempt < 5; attempt++) {
            String loanNumber = numberSequenceService.generate(
                    NumberSequenceService.LOAN_SEQUENCE,
                    branch.getId(),
                    buildNumberSequenceContext(borrower, loanOfficer)
            );
            if (!loanRepository.existsByLoanNumber(loanNumber)) {
                return loanNumber;
            }
        }
        throw new BadRequestException("Unable to generate a unique loan number");
    }

    private NumberSequenceContext buildNumberSequenceContext(Borrower borrower, LoanOfficer loanOfficer) {
        String borrowerUniqueNumber = borrower == null ? null : borrower.getClientNumber();
        String staffId = loanOfficer == null ? null : String.valueOf(loanOfficer.getId());
        return new NumberSequenceContext(borrowerUniqueNumber, staffId);
    }
}
